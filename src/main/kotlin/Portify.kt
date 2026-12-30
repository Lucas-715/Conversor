import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.Path
import java.nio.file.StandardOpenOption.CREATE_NEW
import kotlin.io.path.*
import kotlin.system.exitProcess

data class Project(
    val namespace: String, val label: String, val screen: String,
    val activity: String, val shared: Map<String, String>
)

private fun String.capture(pattern: String, message: String) =
    requireNotNull(Regex(pattern).find(this)?.groupValues?.get(1)) { message }

private fun readInput(root: Path, file: Path): String {
    require(file.isRegularFile(NOFOLLOW_LINKS) && file.toRealPath().startsWith(root)) {
        "Arquivo ausente ou externo: $file"
    }
    require(file.fileSize() <= 512_000) { "Arquivo muito grande: $file" }
    return file.readText().replace("\r\n", "\n")
}

private fun template(name: String) =
    checkNotNull(Project::class.java.getResourceAsStream("/$name.txt"))
        .bufferedReader().use { it.readText() }.replace("\r\n", "\n")

// O protótipo aceita um perfil restrito. Nunca carrega o Gradle do aplicativo.
fun analyze(input: Path): Project {
    val root = input.toRealPath()
    require(root.isDirectory()) { "Selecione a pasta do projeto Android." }
    val app = root.resolve("app")
    val build = readInput(root, app.resolve("build.gradle.kts"))
    require("com.android.application" in build && "compose = true" in build) {
        "Esperado um módulo Android com Compose habilitado."
    }
    val pkg = build.capture("""namespace\s*=\s*"([a-z][a-z0-9]*(?:\.[a-z][a-z0-9]*)+)"""", "Namespace inválido.")
    val main = app.resolve("src/main")
    val manifest = readInput(root, main.resolve("AndroidManifest.xml"))
    val label = manifest.capture("""android:label="([\p{L}0-9 _-]+)"""", "Use um nome de app literal.")
    fun compact(xml: String) = xml.trim().replace(Regex(""">\s+<"""), "><")
    require(compact(manifest) == compact(template("manifest").replace("@LABEL@", label))) {
        "Manifesto fora do perfil suportado. Confira permissões e componentes adicionais."
    }
    val java = main.resolve("java")
    require(java.toRealPath().startsWith(root) && !main.resolve("kotlin").exists()) {
        "Use apenas app/src/main/java dentro do projeto."
    }
    val files = mutableMapOf<String, String>()
    Files.walk(java, 32).use { paths ->
        paths.forEach { path ->
            require(!path.isSymbolicLink() && path.toRealPath().startsWith(root)) { "Link inválido: $path" }
            if (!path.isDirectory(NOFOLLOW_LINKS)) {
                require(path.name.matches(Regex("[A-Za-z][A-Za-z0-9_]*\\.kt")) && files.size < 100) {
                    "Fonte fora do perfil: $path"
                }
                val text = readInput(root, path)
                require(text.trimStart().startsWith("package $pkg\n")) { "Pacote incompatível em $path" }
                require(files.keys.none { it.equals(path.name, true) }) { "Arquivo duplicado: $path" }
                files[path.name] = text
            }
        }
    }
    val activity = requireNotNull(files.remove("MainActivity.kt")) { "MainActivity.kt ausente" }
    val screen = activity.capture("""setContent\s*\{\s*([A-Za-z]\w*)\(\s*\)\s*}""",
        "Esperado setContent com uma tela sem argumentos.")
    require(files.values.any { Regex("""@Composable\s+fun\s+$screen\(\s*\)""").containsMatchIn(it) }) {
        "Tela Compose $screen ausente."
    }
    val incompatible = Regex("""\b(?:(?:android|java|javax|kotlin\.jvm)\.[\w.]+|androidx\.(?!compose\.)[\w.]+|R\.\w+\.\w+|LocalContext|AndroidView)\b""")
    for ((name, text) in files) {
        val match = incompatible.find(text)
        require(match == null) { "$name: chamada incompatível ${match?.value}" }
        for (line in text.lines().map { it.trim() }.filter { it.startsWith("import ") }) {
            require(listOf("androidx.compose.", "kotlin.", "$pkg.").any { line.startsWith("import $it") }) {
                "$name: dependência desconhecida $line"
            }
        }
    }
    return Project(pkg, label, screen, activity, files.toSortedMap())
}

fun convert(input: Path, output: Path) {
    val p = analyze(input)
    val target = output.toAbsolutePath().normalize()
    require(!target.exists(NOFOLLOW_LINKS)) { "A saída já existe. Escolha uma pasta nova." }
    val parent = target.parent.toRealPath()
    require(!parent.startsWith(input.toRealPath())) { "Escolha uma saída fora do projeto original." }
    val work = Files.createTempDirectory(parent, ".portify-")
    try {
        fun write(name: String, text: String) {
            val file = work.resolve(name)
            file.parent.createDirectories()
            file.writeText(text, Charsets.UTF_8, CREATE_NEW)
        }
        write("settings.gradle.kts", template("settings"))
        write("gradle.properties", "android.useAndroidX=true\norg.gradle.jvmargs=-Xmx3g\n")
        write("app/build.gradle.kts", template("app").replace("@PACKAGE@", p.namespace))
        write("app/src/androidMain/AndroidManifest.xml", template("manifest").replace("@LABEL@", p.label))
        write("app/src/androidMain/kotlin/MainActivity.kt", p.activity)
        p.shared.forEach { (name, code) -> write("app/src/commonMain/kotlin/$name", code) }
        write("app/src/iosMain/kotlin/Bridge.kt", """
            package ${p.namespace}

            import androidx.compose.ui.window.ComposeUIViewController

            fun rootController() = ComposeUIViewController { ${p.screen}() }
        """.trimIndent() + "\n")
        write("iosApp/App.swift", template("swift"))
        write("iosApp/project.yml", template("project").replace("@PACKAGE@", p.namespace))
        Files.move(work, target)
    } finally {
        if (work.exists()) work.toFile().deleteRecursively()
    }
}

fun main(args: Array<String>) {
    try {
        when {
            args.size == 2 && args[0] == "analisar" -> {
                val p = analyze(Path(args[1]))
                println("Android · ${p.label} (${p.namespace}) · tela ${p.screen}")
                println("Candidatos ao compartilhamento: ${p.shared.keys.joinToString()}")
                println("Análise textual concluída. Compilação pendente.")
            }
            args.size == 3 && args[0] == "converter" -> {
                convert(Path(args[1]), Path(args[2]))
                println("Projeto gerado em ${args[2]}. Compilação e execução pendentes.")
            }
            else -> error("Uso: portify analisar <entrada> | portify converter <entrada> <saída>")
        }
    } catch (e: Exception) {
        System.err.println("Portify: ${e.message}")
        exitProcess(1)
    }
}
