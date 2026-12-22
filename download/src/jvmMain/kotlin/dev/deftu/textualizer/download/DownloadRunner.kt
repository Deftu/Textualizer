package dev.deftu.textualizer.download

import java.util.concurrent.ScheduledThreadPoolExecutor
import java.util.concurrent.TimeUnit
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.coroutines.suspendCoroutine

internal actual object DownloadRunner {
    private const val PROPERTY = "textualizer.download"

    // One thread for every localization in the program.
    private val executor = ScheduledThreadPoolExecutor(1) { task ->
        Thread(task, "Textualizer downloads").apply { isDaemon = true }
    }.apply { removeOnCancelPolicy = true }

    actual val isDisabled: Boolean
        get() = System.getProperty(PROPERTY) == "false"

    actual fun schedule(delayMillis: Long, task: suspend () -> Unit): AutoCloseable {
        val future = executor.schedule({ runBlocking(task) }, delayMillis, TimeUnit.MILLISECONDS)
        return AutoCloseable { future.cancel(false) }
    }

    actual suspend fun <T> run(task: suspend () -> T): T {
        return suspendCoroutine { continuation ->
            executor.execute { continuation.resumeWith(runCatching { runBlocking(task) }) }
        }
    }

    /** On the JVM nothing in a download suspends, it blocks. So [task] is done when it returns. */
    fun <T> runBlocking(task: suspend () -> T): T {
        var result: Result<T>? = null
        task.startCoroutine(Continuation(EmptyCoroutineContext) { result = it })
        return checkNotNull(result) { "The task has suspended" }.getOrThrow()
    }
}
