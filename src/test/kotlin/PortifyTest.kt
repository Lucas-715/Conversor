import java.nio.file.Path
import kotlin.io.path.*
import kotlin.test.*

class PortifyTest {
    private val dir = createTempDirectory("portify")
    private val app = dir.resolve("app")
    private val source = app.resolve("app/src/main/java/dev/placar")
    private val out = dir.resolve("out")

    @BeforeTest fun copyExample() {
        Path("exemplos/placar").toFile().copyRecursively(app.toFile())
    }
    @AfterTest fun cleanup() { dir.toFile().deleteRecursively() }

    @Test fun migrate() {
        val original = source.resolve("Tela.kt").readText()
        convert(app, out)
        assertEquals(original.replace("\r\n", "\n"), out.resolve("app/src/commonMain/kotlin/Tela.kt").readText())
        assertEquals(original, source.resolve("Tela.kt").readText())
        assertTrue(out.resolve("app/src/androidMain/kotlin/MainActivity.kt").exists())
        assertTrue(out.resolve("app/src/iosMain/kotlin/Bridge.kt").readText().contains("Placar()"))
        assertTrue(out.resolve("iosApp/project.yml").exists())
        assertFalse(out.resolve("local.properties").exists())
    }

    @Test fun changedRule() {
        val rule = source.resolve("Regra.kt")
        rule.writeText(rule.readText().replace("pontos + 1", "pontos + 2"))
        convert(app, out)
        assertContains(out.resolve("app/src/commonMain/kotlin/Regra.kt").readText(), "pontos + 2")
    }

    @Test fun rejectToast() {
        source.resolve("Tela.kt").appendText("\nfun toast() = android.widget.Toast.LENGTH_SHORT")
        val error = assertFailsWith<IllegalArgumentException> { convert(app, out) }
        assertContains(error.message!!, "Tela.kt")
        assertContains(error.message!!, "android.widget.Toast")
        assertFalse(out.exists())
    }
    @Test fun protectOutput() {
        out.createDirectory()
        assertFailsWith<IllegalArgumentException> { convert(app, out) }
        assertFailsWith<IllegalArgumentException> { convert(app, app.resolve("out")) }
    }
}
