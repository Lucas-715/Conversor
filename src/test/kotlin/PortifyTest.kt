import java.nio.file.Path
import kotlin.io.path.*
import kotlin.test.*

class PortifyTest {
    private val dir = createTempDirectory("portify")
    private val app = dir.resolve("app")
    private val source = app.resolve("app/src/main/java/dev/placar")
    private val out = dir.resolve("out")

    @BeforeTest fun copyExample() {
        val original = Path("exemplos/placar")
        for (name in listOf("settings.gradle.kts", "gradle.properties", "app/build.gradle.kts", "app/src")) {
            app.resolve(name).parent.createDirectories()
            original.resolve(name).toFile().copyRecursively(app.resolve(name).toFile())
        }
    }
    @AfterTest fun cleanup() { dir.toFile().deleteRecursively() }

    @Test fun migrate() {
        val original = source.resolve("Tela.kt").readText()
        convert(app, out)
        assertEquals(original.replace("\r\n", "\n"), out.resolve("app/src/commonMain/kotlin/Tela.kt").readText())
        assertEquals(original, source.resolve("Tela.kt").readText())
        assertTrue(out.resolve("app/src/androidMain/kotlin/MainActivity.kt").exists())
        assertTrue(out.resolve("app/src/iosMain/kotlin/Bridge.kt").readText().contains("Placar()"))
        val project = out.resolve("iosApp/project.yml").readText()
        assertContains(project, "    info:\n      path: Info.plist\n      properties:\n        CADisableMinimumFrameDurationOnPhone: true")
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

    @Test fun noExecutionOrSecrets() {
        app.resolve("local.properties").writeText("token=exemplo")
        app.resolve("app/build.gradle.kts").appendText("\nerror(\"Não executar\")")
        convert(app, out)
        assertFalse(out.resolve("local.properties").exists())
        assertFalse(out.resolve("app/build.gradle.kts").readText().contains("Não executar"))
    }

    @Test fun differentScreenName() {
        for (name in listOf("MainActivity.kt", "Tela.kt")) {
            val file = source.resolve(name)
            file.writeText(file.readText().replace("Placar()", "Contador()"))
        }
        convert(app, out)
        assertContains(out.resolve("app/src/iosMain/kotlin/Bridge.kt").readText(), "Contador()")
    }

    @Test fun remoteSampleMatchesLocalOutput() {
        convert(app, out)
        val reference = Path("exemplos/gerado")
        val files = out.toFile().walkTopDown().filter { it.isFile }.toList()
        assertEquals(10, files.size)
        for (file in files) {
            val relative = out.relativize(file.toPath())
            val expected = if (relative.fileName.toString() == "Tela.kt") source.resolve("Tela.kt")
                else reference.resolve(relative)
            assertEquals(expected.readText().replace("\r\n", "\n"),
                file.readText().replace("\r\n", "\n"), relative.toString())
        }
    }

    @Test fun ignoreCommentAndString() {
        source.resolve("Tela.kt").appendText("\n// android.widget.Toast\nval info = \"android.widget.Toast\"")
        assertEquals("Placar", analyze(app).screen)
    }

    @Test fun ignoreOldEntry() {
        val f = source.resolve("MainActivity.kt")
        f.writeText(f.readText().replace(
            "setContent {", "// setContent { Antiga() }\n        setContent {"))
        assertEquals("Placar", analyze(app).screen)
    }

    @Test fun equivalentXml() {
        val f = app.resolve("app/src/main/AndroidManifest.xml")
        f.writeText(f.readText().replace("<application ", "<application   "))
        assertEquals("Placar", analyze(app).label)
    }

    @Test fun reportCollectsAllBlockers() {
        source.resolve("Regra.kt").appendText("\nfun data() = java.util.Date()")
        source.resolve("Tela.kt").appendText("\nfun toast() = android.widget.Toast.LENGTH_SHORT")
        val diagnosis = report(app)
        assertEquals("bloqueado", diagnosis.status)
        assertEquals(setOf("Regra.kt", "Tela.kt"), diagnosis.findings.map { it.file }.toSet())
        assertTrue(diagnosis.findings.all { (it.line ?: 0) > 0 })
        assertTrue(diagnosis.candidates.isEmpty())
        assertFailsWith<IllegalArgumentException> { convert(app, out) }
        assertFalse(out.exists())
    }

    @Test fun rejectsDoctype() {
        val manifest = app.resolve("app/src/main/AndroidManifest.xml")
        manifest.writeText("<!DOCTYPE manifest>\n" + manifest.readText())
        assertEquals("bloqueado", report(app).status)
    }

    @Test fun rejectExtraPermissions() {
        val f = app.resolve("app/src/main/AndroidManifest.xml")
        f.writeText(f.readText().replace("<application", "<uses-permission android:name=\"android.permission.CAMERA\"/><application"))
        assertEquals("bloqueado", report(app).status)
    }

    @Test fun calculationExample() {
        val calc = Path("amostras/calculadora")
        convert(calc, out)
        val expected = calc.resolve("app/src/main/java/dev/calculadora/Regra.kt").readText().replace("\r\n", "\n")
        assertEquals(expected, out.resolve("app/src/commonMain/kotlin/Regra.kt").readText())
        assertContains(out.resolve("app/src/iosMain/kotlin/Bridge.kt").readText(), "Calculadora()")
        assertContains(out.resolve("iosApp/project.yml").readText(), "dev.calculadora")
        val result = com.google.gson.JsonParser.parseString(report(calc).json()).asJsonObject
        assertEquals("candidato", result["status"].asString)
        assertEquals(2, result["candidates"].asJsonArray.size())
        assertEquals("pendente", result["compilation"].asString)
    }

    @Test fun preservesEveryInputByteAcrossBothRounds() {
        fun snapshot() = app.toFile().walkTopDown().filter { it.isFile }
            .associate { it.relativeTo(app.toFile()).path to it.readBytes().toList() }
        for (increment in 1..2) {
            val rule = source.resolve("Regra.kt")
            rule.writeText(rule.readText().replace("pontos + 1", "pontos + $increment"))
            val original = snapshot()
            val target = dir.resolve("round-$increment")
            convert(app, target)
            assertEquals(original, snapshot())
            assertEquals(rule.readText().replace("\r\n", "\n"),
                target.resolve("app/src/commonMain/kotlin/Regra.kt").readText())
        }
    }

    @Test fun existingOutputKeepsUserData() {
        out.createDirectory()
        out.resolve("keep.txt").writeText("preservar")
        assertFailsWith<IllegalArgumentException> { convert(app, out) }
        assertEquals("preservar", out.resolve("keep.txt").readText())
    }

    @Test fun rejectsExternalLink() {
        val foreign = dir.resolve("private.kt").apply { writeText("package dev.placar\nval senha = 123") }
        val link = source.resolve("Externo.kt")
        try {
            java.nio.file.Files.createSymbolicLink(link, foreign)
        } catch (e: java.nio.file.FileSystemException) {
            org.junit.Assume.assumeNoException("Windows sem permissão de link", e)
        }
        assertFailsWith<IllegalArgumentException> { convert(app, out) }
        assertFalse(out.exists())
    }
}
