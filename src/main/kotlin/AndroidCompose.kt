import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.Path
import java.nio.file.StandardOpenOption.CREATE_NEW
import kotlin.io.path.*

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

object AndroidCompose : Converter {
    override fun inspect(input: Path): Project = KotlinReader().use { reader ->
        val root = input.toRealPath()
        require(root.isDirectory()) { "Selecione a pasta do projeto Android." }
        val app = root.resolve("app")
        val build = readInput(root, app.resolve("build.gradle.kts"))
        val pkg = reader.namespace(build)
        val main = app.resolve("src/main")
        val manifest = readInput(root, main.resolve("AndroidManifest.xml"))
        val label = manifestLabel(manifest, template("manifest"))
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
                    require(files.keys.none { it.equals(path.name, true) }) { "Arquivo duplicado: $path" }
                    files[path.name] = text
                }
            }
        }
        val parsed = files.mapValues { (name, code) -> reader.parse(name, code) }.toMutableMap()
        parsed.forEach { (name, file) ->
            require(file.packageFqName.asString() == pkg) { "Pacote incompatível em $name" }
        }
        val mainFile = requireNotNull(parsed.remove("MainActivity.kt")) { "MainActivity.kt ausente" }
        val screen = reader.entry(mainFile)
        val activity = files.remove("MainActivity.kt")!!
        val issues = reader.inspect(parsed.toSortedMap(), screen, pkg)
        Project(pkg, label, screen, activity, files.toSortedMap(), issues)
    }

    override fun generate(input: Path, output: Path, p: Project) {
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
}
