package dev.deftu.textualizer

import java.nio.file.Path

/** Adds the `<language>.json` files in [folder] on the classpath. */
public fun LocalizationBuilder.classpath(
    folder: String,
    classLoader: ClassLoader = Thread.currentThread().contextClassLoader
): LocalizationBuilder {
    return source(ClasspathTranslationSource(folder, defaultLanguage, classLoader))
}

/** Adds the `<language>.json` files in [directory]. */
public fun LocalizationBuilder.directory(directory: Path): LocalizationBuilder {
    return source(DirectoryTranslationSource(directory))
}
