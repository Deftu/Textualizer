package dev.deftu.textualizer.download

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream

internal actual class TranslationServer actual constructor() {
    private companion object {
        const val TIMEOUT_MILLIS = 10_000
    }

    actual suspend fun get(url: String, tag: String?): Response {
        try {
            return request(url, tag)
        } catch (exception: IOException) {
            throw DownloadException("Could not download $url", exception)
        }
    }

    private fun request(url: String, tag: String?): Response {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MILLIS
            connection.readTimeout = TIMEOUT_MILLIS
            connection.setRequestProperty("User-Agent", USER_AGENT)
            connection.setRequestProperty("Accept-Encoding", "gzip")
            tag?.let { connection.setRequestProperty("If-None-Match", it) }

            return when (val status = connection.responseCode) {
                HttpURLConnection.HTTP_OK -> Response(readText(connection), connection.getHeaderField("ETag"))
                HttpURLConnection.HTTP_NOT_MODIFIED -> Response(null, tag)
                else -> throw DownloadException("The server answered with status $status for $url")
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun readText(connection: HttpURLConnection): String {
        val isCompressed = connection.contentEncoding.equals("gzip", ignoreCase = true)
        return connection.inputStream.use { stream ->
            readLimited(if (isCompressed) GZIPInputStream(stream) else stream).toString("UTF-8")
        }
    }

    private fun readLimited(stream: InputStream): ByteArrayOutputStream {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        while (true) {
            val count = stream.read(buffer)
            if (count < 0) {
                return output
            }

            output.write(buffer, 0, count)
            if (output.size() > MAX_BYTES) {
                throw DownloadException("The server sent more than $MAX_BYTES bytes")
            }
        }
    }
}
