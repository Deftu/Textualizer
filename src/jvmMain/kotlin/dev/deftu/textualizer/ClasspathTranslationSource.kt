package dev.deftu.textualizer

import java.io.InputStream
import java.net.JarURLConnection
import java.net.URL
import java.nio.file.FileSystemNotFoundException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.util.jar.JarFile

/**
 * Reads `<language>.json` from [folder] in every jar that has a file for [knownLanguage] there.
 *
 * A class loader cannot list a folder, so it needs one file to start from.
 */
public class ClasspathTranslationSource(
    folder: String,
    private val knownLanguage: Language,
    private val classLoader: ClassLoader
) : TranslationSource {
    private companion object {
        private const val EXTENSION = ".json"
    }

    private val folder = folder.trim('/')

    override fun load(): Map<Language, Map<String, String>> {
        val loaded = LinkedHashMap<Language, MutableMap<String, String>>()
        for (known in classLoader.getResources("$folder/${knownLanguage.code}$EXTENSION")) {
            for ((name, translations) in readFolderOf(known)) {
                loaded.getOrPut(Language(name.removeSuffix(EXTENSION)), ::HashMap).putAll(translations)
            }
        }

        return loaded
    }

    private fun readFolderOf(known: URL): Map<String, Map<String, String>> {
        // A cached connection would keep the old content of a jar after a reload.
        val connection = known.openConnection().apply { useCaches = false }
        if (connection is JarURLConnection) {
            return connection.jarFile.use(::readJar)
        }

        val directory = directoryOf(known)
            ?: return mapOf(known.path.substringAfterLast('/') to parse(known.toString(), connection.getInputStream()))
        // NeoForge's file system does not support glob patterns.
        return Files.newDirectoryStream(directory).use { files ->
            files
                .filter { file -> file.fileName.toString().endsWith(EXTENSION) }
                .associate { file -> file.fileName.toString() to parse(file.toString(), Files.newInputStream(file)) }
        }
    }

    private fun readJar(jar: JarFile): Map<String, Map<String, String>> {
        return jar.entries().asSequence()
            .filter { entry -> entry.name.substringBeforeLast('/', "") == folder && entry.name.endsWith(EXTENSION) }
            .associate { entry ->
                entry.name.substringAfterLast('/') to parse("${jar.name}!/${entry.name}", jar.getInputStream(entry))
            }
    }

    private fun directoryOf(known: URL): Path? {
        return try {
            Paths.get(known.toURI()).parent
        } catch (_: FileSystemNotFoundException) {
            null
        }
    }

    private fun parse(name: String, stream: InputStream): Map<String, String> {
        return LanguageFile.parse(name, stream.use { it.readBytes().toString(Charsets.UTF_8) })
    }
}
