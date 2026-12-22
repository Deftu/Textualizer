package dev.deftu.textualizer.download

import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders

internal actual fun HttpRequestBuilder.addHeaders(tag: String?) {
    header(HttpHeaders.UserAgent, USER_AGENT)
    tag?.let { header(HttpHeaders.IfNoneMatch, it) }
}
