package dev.deftu.textualizer.download

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

/** Files in [directory], which is created if it is missing. */
public class DirectoryStorage(private val directory: Path) : DownloadStorage {
    override fun read(name: String): String? {
        val file = directory.resolve(name)
        return if (Files.isRegularFile(file)) String(Files.readAllBytes(file), Charsets.UTF_8) else null
    }

    override fun write(name: String, text: String) {
        Files.createDirectories(directory)
        val temporary = Files.createTempFile(directory, name, ".tmp")
        try {
            Files.write(temporary, text.toByteArray())
            Files.move(
                temporary,
                directory.resolve(name),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE
            )
        } finally {
            Files.deleteIfExists(temporary)
        }
    }

    override fun delete(name: String) {
        Files.deleteIfExists(directory.resolve(name))
    }
}
