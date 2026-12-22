plugins {
    id("textualizer-library")
}

val embedWords = tasks.register<EmbedLanguageFiles>("embedWords") {
    files.from(fileTree("lang") { include("*.json") })
    packageName = "dev.deftu.textualizer.format"
    objectName = "Words"
    output = layout.buildDirectory.dir("generated/words")
}

kotlin {
    sourceSets {
        commonMain {
            kotlin.srcDir(embedWords)
        }

        commonMain.dependencies {
            api(project(":"))
        }
    }
}
