plugins {
    id("textualizer-library")
    id("org.jetbrains.kotlinx.binary-compatibility-validator") version "0.18.1"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api("dev.deftu:textile:${property("textile.version")}")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
        }
    }
}
