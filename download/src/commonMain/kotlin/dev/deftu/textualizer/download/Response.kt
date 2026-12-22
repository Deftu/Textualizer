package dev.deftu.textualizer.download

/** [text] is `null` if the file has not changed. [tag] is the `ETag`, which tells the server which one we have. */
internal class Response(val text: String?, val tag: String?)
