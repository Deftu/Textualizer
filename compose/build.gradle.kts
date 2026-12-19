plugins {
    id("textualizer-compose-library")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":"))
            api("dev.deftu:textile-compose:${property("textile.version")}")
        }
    }
}
