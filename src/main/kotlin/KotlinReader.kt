import org.jetbrains.kotlin.cli.jvm.compiler.EnvironmentConfigFiles
import org.jetbrains.kotlin.cli.jvm.compiler.KotlinCoreEnvironment
import org.jetbrains.kotlin.com.intellij.openapi.util.Disposer
import org.jetbrains.kotlin.com.intellij.psi.PsiElement
import org.jetbrains.kotlin.com.intellij.psi.PsiErrorElement
import org.jetbrains.kotlin.com.intellij.psi.util.PsiTreeUtil
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.psi.*

private inline fun <reified T : PsiElement> PsiElement.nodes() =
    PsiTreeUtil.findChildrenOfType(this, T::class.java)

private fun PsiElement.line() = containingFile.text.take(textOffset).count { it == '\n' } + 1

// PSI constrói a árvore sintática sem executar scripts ou resolver dependências do app.
internal class KotlinReader : AutoCloseable {
    private val disposable = Disposer.newDisposable()
    private val factory = KtPsiFactory(KotlinCoreEnvironment.createForProduction(
        disposable, CompilerConfiguration(), EnvironmentConfigFiles.JVM_CONFIG_FILES
    ).project, false)

    override fun close() = Disposer.dispose(disposable)

    fun parse(name: String, code: String): KtFile {
        val file = factory.createFile(name, code)
        val invalid = PsiTreeUtil.findChildOfType(file, PsiErrorElement::class.java)
        require(invalid == null) { "$name:${invalid?.line()} sintaxe inválida: ${invalid?.errorDescription}" }
        return file
    }

    fun namespace(script: String): String {
        val file = parse("build.gradle.kts", script)
        val appPlugin = file.nodes<KtCallExpression>().any {
            it.calleeExpression?.text == "id" && it.valueArguments.singleOrNull()
                ?.getArgumentExpression()?.text == "\"com.android.application\""
        }
        val assignments = file.nodes<KtBinaryExpression>().filter { it.operationReference.text == "=" }
        require(appPlugin && assignments.any { it.left?.text == "compose" && it.right?.text == "true" }) {
            "Esperado um módulo Android com Compose habilitado."
        }
        val literal = assignments.singleOrNull { it.left?.text == "namespace" }?.right as? KtStringTemplateExpression
        val pkg = literal?.entries?.singleOrNull()?.text.orEmpty()
        require(pkg.matches(Regex("""[a-z][a-z0-9]*(?:\.[a-z][a-z0-9]*)+"""))) { "Namespace inválido." }
        return pkg
    }

    fun entry(activity: KtFile): String {
        val main = activity.declarations.filterIsInstance<KtClass>().singleOrNull { it.name == "MainActivity" }
        val create = main?.declarations?.filterIsInstance<KtNamedFunction>()?.singleOrNull { it.name == "onCreate" }
        val call = create?.bodyBlockExpression?.statements?.filterIsInstance<KtCallExpression>()
            ?.singleOrNull { it.calleeExpression?.text == "setContent" }
        val statement = call?.lambdaArguments?.singleOrNull()?.getLambdaExpression()
            ?.bodyExpression?.statements?.singleOrNull() as? KtCallExpression
        val name = statement?.calleeExpression?.text.orEmpty()
        require(statement != null && statement.valueArguments.isEmpty() && name.matches(Regex("[A-Za-z][A-Za-z0-9_]*"))) {
            "MainActivity.kt: esperado setContent com uma tela sem argumentos em onCreate."
        }
        return name
    }

    fun inspect(files: Map<String, KtFile>, screen: String, pkg: String): List<Finding> {
        val issues = mutableListOf<Finding>()
        val screens = files.values.flatMap { it.declarations }.filterIsInstance<KtNamedFunction>()
            .filter { it.name == screen && it.valueParameters.isEmpty() &&
                it.annotationEntries.any { annotation -> annotation.shortName?.asString() == "Composable" } }
        if (screens.size != 1) issues += Finding("MainActivity.kt", null, "Tela Compose $screen ausente ou ambígua.")
        for ((name, file) in files) {
            for (directive in file.importDirectives) {
                val path = directive.importedFqName?.asString().orEmpty()
                if (listOf("androidx.compose.", "kotlin.", "$pkg.").none { path.startsWith(it) } ||
                    path.startsWith("kotlin.jvm.")) {
                    issues += Finding(name, directive.line(), "Dependência incompatível: $path")
                }
            }
            for (ref in file.nodes<KtNameReferenceExpression>()) {
                if (PsiTreeUtil.getParentOfType(ref, KtImportDirective::class.java) != null ||
                    PsiTreeUtil.getParentOfType(ref, KtPackageDirective::class.java) != null) continue
                val symbol = ref.getReferencedName()
                val parent = ref.parent as? KtDotQualifiedExpression
                val full = generateSequence<PsiElement>(ref) { node ->
                    (node.parent as? KtDotQualifiedExpression)?.takeIf { it.receiverExpression == node }
                }.last().text.substringBefore('(').take(100)
                if (symbol in setOf("LocalContext", "AndroidView") ||
                    (parent?.receiverExpression == ref && (symbol in setOf("android", "java", "javax", "R") ||
                        full.startsWith("kotlin.jvm.") || symbol == "androidx" && !full.startsWith("androidx.compose.")))) {
                    issues += Finding(name, ref.line(), "Chamada incompatível: $full")
                }
            }
        }
        return issues.distinct()
    }
}
