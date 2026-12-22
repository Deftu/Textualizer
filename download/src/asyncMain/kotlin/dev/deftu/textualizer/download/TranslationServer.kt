package dev.deftu.textualizer.download

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.utils.io.readRemaining
import kotlinx.coroutines.CancellationException
import kotlinx.io.readByteArray

internal actual class TranslationServer actual constructor() {
    private companion object {
        const val TIMEOUT_MILLIS = 30_000L

        val CLIENT by lazy {
            HttpClient {
                expectSuccess = false
                install(HttpTimeout) { requestTimeoutMillis = TIMEOUT_MILLIS }
            }
        }
    }

    // Every engine has exceptions of its own, and in JavaScript they are not even an `Exception`.
    @Suppress("TooGenericExceptionCaught")
    actual suspend fun get(url: String, tag: String?): Response {
        try {
            return CLIENT.prepareGet(url) { addHeaders(tag) }.execute { response -> read(url, tag, response) }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: DownloadException) {
            throw exception
        } catch (exception: Throwable) {
            throw DownloadException("Could not download $url", exception)
        }
    }

    private suspend fun read(url: String, tag: String?, response: HttpResponse): Response {
        return when (response.status) {
            HttpStatusCode.OK -> {
                val body = response.bodyAsChannel().readRemaining(MAX_BYTES + 1L).readByteArray()
                if (body.size > MAX_BYTES) {
                    throw DownloadException("The server sent more than $MAX_BYTES bytes")
                }

                Response(body.decodeToString(), response.headers[HttpHeaders.ETag])
            }

            HttpStatusCode.NotModified -> Response(null, tag)
            else -> throw DownloadException("The server answered with status ${response.status.value} for $url")
        }
    }
}
