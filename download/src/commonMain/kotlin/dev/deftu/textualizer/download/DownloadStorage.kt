package dev.deftu.textualizer.download

public interface DownloadStorage {
    /** `null` if there is nothing called [name]. */
    public fun read(name: String): String?

    /** Replaces what is there in one step, so that a crash never leaves half of [text] behind. */
    public fun write(name: String, text: String)

    public fun delete(name: String)
}
