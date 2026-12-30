plugins {
    kotlin("jvm") version "2.2.21"
    application
}
repositories { mavenCentral() }
application { mainClass.set("PortifyKt") }
dependencies { testImplementation(kotlin("test-junit")) }
tasks.test { testLogging { events("passed", "failed") } }
