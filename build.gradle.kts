plugins {
    kotlin("jvm") version "2.2.21"
    application
}
version = "0.2.2"
repositories { mavenCentral() }
application { mainClass.set("PortifyKt") }
dependencies {
    implementation("org.jetbrains.kotlin:kotlin-compiler-embeddable:2.2.21")
    implementation("com.google.code.gson:gson:2.13.2")
    testImplementation(kotlin("test-junit"))
}
tasks.test { testLogging { events("passed", "failed") } }
dependencyLocking { lockAllConfigurations() }
kotlin.sourceSets.named("test") {
    kotlin.srcDir("amostras/calculadora/app/src/main/java")
    kotlin.exclude("dev/calculadora/MainActivity.kt", "dev/calculadora/Tela.kt")
}
