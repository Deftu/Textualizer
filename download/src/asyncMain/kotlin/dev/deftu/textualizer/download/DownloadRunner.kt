package dev.deftu.textualizer.download

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal actual object DownloadRunner {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    actual val isDisabled: Boolean
        get() = false

    actual fun schedule(delayMillis: Long, task: suspend () -> Unit): AutoCloseable {
        val waiting = scope.launch { delay(delayMillis) }
        waiting.invokeOnCompletion { cause -> if (cause == null) scope.launch { task() } }
        return AutoCloseable { waiting.cancel() }
    }

    actual suspend fun <T> run(task: suspend () -> T): T {
        return withContext(Dispatchers.Default) { task() }
    }
}
