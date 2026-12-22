package dev.deftu.textualizer.download

internal expect class DownloadLock() {
    suspend fun <T> withLock(task: suspend () -> T): T
}
