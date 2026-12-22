pluginManagement {
    includeBuild("build-logic")

    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "textualizer"

// Kotlin names the artifact of every target after the project.
for (module in listOf("compose", "download", "format")) {
    include(":textualizer-$module")
    project(":textualizer-$module").projectDir = file(module)
}
