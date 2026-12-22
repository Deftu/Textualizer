package dev.deftu.textualizer.download

/** Fails with a [DownloadException] if there is no useful answer. */
internal expect class TranslationServer() {
    /** [tag] is what the server gave for the file that we have. */
    suspend fun get(url: String, tag: String?): Response
}
