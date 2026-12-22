package dev.deftu.textualizer.download

import dev.deftu.textualizer.Language
import dev.deftu.textualizer.Localization
import kotlin.concurrent.Volatile
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalAtomicApi::class)
internal class DownloadSchedule(
    private val localization: Localization,
    private val onError: (DownloadException) -> Unit,
    private val refresh: suspend (maxAge: Duration) -> Unit
) : AutoCloseable {
    private companion object {
        val INTERVAL = 6.hours
        val RETRY_DELAY = 10.minutes
    }

    // The run that may start the next one. A change of language replaces it.
    private val current = AtomicReference<Run?>(null)
    private val language = AtomicReference<Language>(localization.selectedLanguage)
    private val registration = localization.onChange(::onChange)

    @Volatile
    private var isClosed = false

    init {
        restart()
    }

    /** A download changes the localization too, but not its language. */
    private fun onChange() {
        val selected = localization.selectedLanguage
        if (language.exchange(selected) != selected && !isClosed) {
            restart()
        }
    }

    private fun restart() {
        val run = Run(RETRY_DELAY)
        current.exchange(run)?.cancel()
        run.start(Duration.ZERO)
    }

    override fun close() {
        isClosed = true
        registration.close()
        current.exchange(null)?.cancel()
    }

    private inner class Run(private val retryDelay: Duration) {
        @Volatile
        private var isCancelled = false

        @Volatile
        private var task: AutoCloseable? = null

        fun start(delay: Duration) {
            task = DownloadRunner.schedule(delay.inWholeMilliseconds, ::execute)
        }

        fun cancel() {
            isCancelled = true
            task?.close()
        }

        private suspend fun execute() {
            if (isCancelled) {
                return
            }

            var delay = INTERVAL
            var nextRetryDelay = RETRY_DELAY
            try {
                refresh(INTERVAL)
            } catch (exception: DownloadException) {
                onError(exception)
                delay = retryDelay
                nextRetryDelay = minOf(retryDelay * 2, INTERVAL)
            }

            val next = Run(nextRetryDelay)
            if (current.compareAndSet(this, next)) {
                next.start(delay)
            }
        }
    }
}
