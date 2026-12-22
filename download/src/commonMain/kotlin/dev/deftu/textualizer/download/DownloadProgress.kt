package dev.deftu.textualizer.download

/** [completed] of [total] files. [total] is 0 until the server has said what there is. */
public class DownloadProgress internal constructor(public val completed: Int, public val total: Int) {
    override fun equals(other: Any?): Boolean {
        return other is DownloadProgress && completed == other.completed && total == other.total
    }

    override fun hashCode(): Int {
        return 31 * completed + total
    }

    override fun toString(): String {
        return "$completed of $total"
    }
}
