package dev.deftu.textualizer.download

import kotlin.concurrent.Volatile

/** Forgets everything when the program ends. */
public class MemoryStorage : DownloadStorage {
    @Volatile
    private var texts: Map<String, String> = emptyMap()

    override fun read(name: String): String? {
        return texts[name]
    }

    override fun write(name: String, text: String) {
        texts += name to text
    }

    override fun delete(name: String) {
        texts -= name
    }
}
