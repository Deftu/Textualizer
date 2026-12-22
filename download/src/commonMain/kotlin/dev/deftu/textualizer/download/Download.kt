package dev.deftu.textualizer.download

/** [language] is Crowdin's code. [timestamp] is that of the manifest it was last compared with. */
internal class Download(val language: String, val timestamp: Long, val tag: String?)
