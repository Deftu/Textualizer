package dev.deftu.textualizer.download

import kotlin.time.Instant

public class DownloadStatus internal constructor(
    /** When the server was last asked for changes, also before the program was started. */
    public val lastChecked: Instant?,
    public val lastChanged: Instant?,
    /** `null` while nothing is being downloaded. */
    public val progress: DownloadProgress?,
    /** Why the last check did not succeed, or `null` if it did. */
    public val failure: DownloadException?
) {
    internal fun copy(
        lastChecked: Instant? = this.lastChecked,
        lastChanged: Instant? = this.lastChanged,
        progress: DownloadProgress? = this.progress,
        failure: DownloadException? = this.failure
    ): DownloadStatus {
        return DownloadStatus(lastChecked, lastChanged, progress, failure)
    }

    override fun toString(): String {
        return "DownloadStatus(lastChecked=$lastChecked, lastChanged=$lastChanged, progress=$progress, failure=$failure)"
    }
}
