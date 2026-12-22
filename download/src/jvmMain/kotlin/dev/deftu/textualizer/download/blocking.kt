package dev.deftu.textualizer.download

import dev.deftu.textualizer.Localization
import kotlin.time.Duration

/**
 * Like [TranslationDownloads.refresh], but the current thread waits until it is done.
 *
 * Does nothing if the system property `textualizer.download` is `false`.
 */
@Throws(DownloadException::class)
public fun TranslationDownloads.refreshBlocking(localization: Localization): Boolean {
    return DownloadRunner.runBlocking { refresh(localization, Duration.ZERO) }
}
