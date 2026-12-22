package dev.deftu.textualizer.download

import io.ktor.client.request.HttpRequestBuilder

internal expect fun HttpRequestBuilder.addHeaders(tag: String?)
