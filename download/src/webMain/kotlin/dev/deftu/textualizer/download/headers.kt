package dev.deftu.textualizer.download

import io.ktor.client.request.HttpRequestBuilder

/** Browsers compare tags on their own. Doing it here would make them ask the server for permission first. */
internal actual fun HttpRequestBuilder.addHeaders(tag: String?) {
}
