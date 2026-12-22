package dev.deftu.textualizer.download

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal actual class DownloadLock actual constructor() {
    private val mutex = Mutex()

    actual suspend fun <T> withLock(task: suspend () -> T): T {
        return mutex.withLock { task() }
    }
}
