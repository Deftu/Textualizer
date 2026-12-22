package dev.deftu.textualizer.download

import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readString
import kotlinx.io.writeString

/** Files in the folder at [directory], which is created if it is missing. */
public class DirectoryStorage(directory: String) : DownloadStorage {
    private val directory = Path(directory)

    override fun read(name: String): String? {
        val file = Path(directory, name)
        return if (SystemFileSystem.exists(file)) {
            SystemFileSystem.source(file).buffered().use { source -> source.readString() }
        } else {
            null
        }
    }

    override fun write(name: String, text: String) {
        SystemFileSystem.createDirectories(directory)
        val temporary = Path(directory, "$name.tmp")
        SystemFileSystem.sink(temporary).buffered().use { sink -> sink.writeString(text) }
        SystemFileSystem.atomicMove(temporary, Path(directory, name))
    }

    override fun delete(name: String) {
        SystemFileSystem.delete(Path(directory, name), mustExist = false)
    }
}
