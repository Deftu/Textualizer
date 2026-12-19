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

include(":textualizer-compose")
// Kotlin names the artifact of every target after the project.
project(":textualizer-compose").projectDir = file("compose")
