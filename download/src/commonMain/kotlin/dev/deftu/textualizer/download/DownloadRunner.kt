package dev.deftu.textualizer.download

internal expect object DownloadRunner {
    val isDisabled: Boolean

    /** The result cancels [task] if it has not started. */
    fun schedule(delayMillis: Long, task: suspend () -> Unit): AutoCloseable

    suspend fun <T> run(task: suspend () -> T): T
}
