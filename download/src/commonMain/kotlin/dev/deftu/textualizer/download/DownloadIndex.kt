package dev.deftu.textualizer.download

/** What is in the cache. The keys of [files] are the paths on the server. Times are in milliseconds. */
internal class DownloadIndex(
    var checkedAt: Long = 0,
    var changedAt: Long = 0,
    var manifestTag: String? = null,
    val files: MutableMap<String, Download> = LinkedHashMap()
)
