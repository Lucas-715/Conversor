import com.google.gson.GsonBuilder
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.system.exitProcess

data class Finding(val file: String, val line: Int?, val message: String) {
    override fun toString() = file + (line?.let { ":$it" } ?: "") + " — " + message
}

data class Project(
    val namespace: String, val label: String, val screen: String,
    val activity: String, val shared: Map<String, String>, val findings: List<Finding>
)

// O relatório exporta apenas metadados e diagnósticos, sem o conteúdo dos arquivos.
data class Report(
    val status: String, val app: String?, val screen: String?,
    val candidates: List<String>, val findings: List<Finding>,
    val compilation: String = "pendente"
) {
    fun json(): String = GsonBuilder().setPrettyPrinting().create().toJson(this)

    fun display(): String = buildString {
        appendLine("Portify · Android → iOS · $status")
        if (app != null) appendLine("$app · tela $screen")
        for (file in candidates) appendLine("  $file → commonMain")
        findings.forEach { appendLine("  $it") }
        append("Compilação: $compilation")
    }
}

interface Converter {
    fun inspect(input: Path): Project
    fun generate(input: Path, output: Path, p: Project)
}

fun report(input: Path, converter: Converter = AndroidCompose): Report = try {
    val p = converter.inspect(input)
    val candidates = p.shared.keys.filter { name -> p.findings.none { it.file == name } }
    Report(if (p.findings.isEmpty()) "candidato" else "bloqueado", p.label, p.screen, candidates, p.findings)
} catch (e: IllegalArgumentException) {
    Report("bloqueado", null, null, emptyList(), listOf(Finding("projeto", null, e.message.orEmpty())))
} catch (e: java.io.IOException) {
    Report("bloqueado", null, null, emptyList(), listOf(Finding("projeto", null, "Falha de leitura: ${e.message}")))
}

fun analyze(input: Path, converter: Converter = AndroidCompose): Project =
    converter.inspect(input).also { require(it.findings.isEmpty()) { it.findings.joinToString("\n") } }

fun convert(input: Path, output: Path, converter: Converter = AndroidCompose) =
    converter.generate(input, output, analyze(input, converter))

fun main(args: Array<String>) {
    try {
        when {
            args.firstOrNull() == "analisar" && (args.size == 2 || args.size == 3 && args[2] == "--json") -> {
                val result = report(Path(args[1]))
                println(if (args.size == 3) result.json() else result.display())
                if (result.findings.isNotEmpty()) exitProcess(1)
            }
            args.size == 3 && args[0] == "converter" -> {
                convert(Path(args[1]), Path(args[2]))
                println("Projeto gerado em ${args[2]}. Compilação e execução pendentes.")
            }
            else -> error("Uso: portify analisar <entrada> [--json] | portify converter <entrada> <saída>")
        }
    } catch (e: Exception) {
        System.err.println("Portify: ${e.message}")
        exitProcess(1)
    }
}
