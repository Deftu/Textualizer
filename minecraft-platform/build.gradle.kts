import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType
import org.polyfrost.gradle.features.loader.GenerateModsToml

plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
}

polyfrost {
    fabricApi = false
    tests { mixinTest = false }

    modJson {
        property("textile_version", prop("deps.textile"))
    }

    publishing {
        maven = true
        mavenDependencies = true
        mavenArtifactId = "textualizer-minecraft-platform-{mc}-{loaderId}"
        mavenRepositories("releases", "snapshots")
        modrinth { requires("textile-library") }
        curseforge { requires("textile") }
    }
}

kotlin.explicitApi()

// The Polyfrost plugin asks for the loader the mod is compiled with, which would lock out everyone on an older one.
tasks.withType<GenerateModsToml>().configureEach { loaderVersion = polyfrost.prop("mod.min_loader") }

dependencies {
    val bundle = if (configurations.findByName("jarJar") != null) "jarJar" else "include"
    for (module in listOf("textualizer", "textualizer-format", "textualizer-download")) {
        val library = "dev.deftu:$module:${polyfrost.prop("mod.version")}"
        api(library)
        bundle(library) {
            isTransitive = false
            attributes { attribute(KotlinPlatformType.attribute, KotlinPlatformType.jvm) }
            capabilities { requireCapability("dev.deftu:$module-jvm") }
        }
    }

    val mod = if (configurations.findByName("modApi") != null) "modApi" else "api"
    mod("dev.deftu:textile-minecraft-platform-${project.name}:${polyfrost.prop("deps.textile")}")
}

// ModDevGradle publishes the Forge jar through these, and leaves the dependencies out.
configurations.matching { it.name == "reobfApiElements" || it.name == "reobfRuntimeElements" }.configureEach {
    extendsFrom(configurations.api.get())
}
