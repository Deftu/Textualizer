package dev.deftu.textualizer.download

import java.util.concurrent.locks.ReentrantLock

internal actual class DownloadLock actual constructor() {
    private val lock = ReentrantLock()

    actual suspend fun <T> withLock(task: suspend () -> T): T {
        lock.lock()
        try {
            return DownloadRunner.runBlocking(task)
        } finally {
            lock.unlock()
        }
    }
}
