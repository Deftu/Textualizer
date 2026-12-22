plugins {
    id("textualizer-library")
}

kotlin {
    applyDefaultHierarchyTemplate {
        common {
            // Everything but the JVM, which has an HTTP client of its own and can block.
            group("async") {
                group("web")
                group("native")
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":"))
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
        }

        named("asyncMain").dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
            implementation("io.ktor:ktor-client-core:3.3.3")
            implementation("org.jetbrains.kotlinx:kotlinx-io-core:0.8.0")
        }

        named("webMain").dependencies {
            implementation("io.ktor:ktor-client-js:3.3.3")
        }

        appleMain.dependencies {
            implementation("io.ktor:ktor-client-darwin:3.3.3")
        }

        linuxMain.dependencies {
            implementation("io.ktor:ktor-client-curl:3.3.3")
        }

        mingwMain.dependencies {
            implementation("io.ktor:ktor-client-winhttp:3.3.3")
        }
    }
}
