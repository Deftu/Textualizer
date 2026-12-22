package dev.deftu.textualizer.download

/** The browser's local storage. Every name starts with [prefix], because the whole site shares it. */
public class BrowserStorage(private val prefix: String) : DownloadStorage {
    override fun read(name: String): String? {
        return localStorage.getItem(prefix + name)
    }

    override fun write(name: String, text: String) {
        localStorage.setItem(prefix + name, text)
    }

    override fun delete(name: String) {
        localStorage.removeItem(prefix + name)
    }
}
