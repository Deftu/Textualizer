package dev.deftu.textualizer

import java.nio.file.Files
import java.nio.file.Path

/** Reads `<language>.json` from [directory]. It may be missing, so that it can hold optional overrides. */
public class DirectoryTranslationSource(private val directory: Path) : TranslationSource {
    override fun load(): Map<Language, Map<String, String>> {
        if (!Files.isDirectory(directory)) {
            return emptyMap()
        }

        val files = Files.newDirectoryStream(directory, "*.json").use { files -> files.sorted() }
        return files.associate { file ->
            val language = Language(file.fileName.toString().removeSuffix(".json"))
            language to LanguageFile.parse(file.toString(), String(Files.readAllBytes(file), Charsets.UTF_8))
        }
    }
}
