package dev.deftu.textualizer.download

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.put

internal class DownloadCache(private val storage: DownloadStorage) {
    private companion object {
        const val INDEX = "index.json"
        const val MANIFEST = "manifest.json"
        const val MAX_NAME_LENGTH = 40

        // FNV-1a
        const val HASH_START = 0xcbf29ce484222325u
        const val HASH_FACTOR = 0x100000001b3u
    }

    fun readIndex(): DownloadIndex {
        val text = readText(INDEX) ?: return DownloadIndex()
        return try {
            parseIndex(Json.parseToJsonElement(text).jsonObject)
        } catch (_: IllegalArgumentException) {
            DownloadIndex()
        } catch (_: NoSuchElementException) {
            DownloadIndex()
        }
    }

    fun writeIndex(index: DownloadIndex) {
        val json = buildJsonObject {
            put("checkedAt", index.checkedAt)
            put("changedAt", index.changedAt)
            put("manifestTag", index.manifestTag)
            put("files", JsonObject(index.files.mapValues { (_, download) -> toJson(download) }))
        }
        writeText(INDEX, json.toString())
    }

    fun readManifest(): String? {
        return readText(MANIFEST)
    }

    fun writeManifest(text: String) {
        writeText(MANIFEST, text)
    }

    fun read(path: String): String? {
        return readText(nameOf(path))
    }

    fun write(path: String, text: String) {
        writeText(nameOf(path), text)
    }

    fun delete(path: String) {
        deleteText(nameOf(path))
    }

    // Storages are free in what they throw, and in JavaScript it may not be an `Exception`.
    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    private fun readText(name: String): String? {
        return try {
            storage.read(name)
        } catch (_: Throwable) {
            // As if it was never downloaded.
            null
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private fun writeText(name: String, text: String) {
        try {
            storage.write(name, text)
        } catch (exception: Throwable) {
            throw DownloadException("Could not store $name", exception)
        }
    }

    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    private fun deleteText(name: String) {
        try {
            storage.delete(name)
        } catch (_: Throwable) {
            // It is no longer in the index, so nothing reads it.
        }
    }

    private fun parseIndex(json: JsonObject): DownloadIndex {
        val files = json.getValue("files").jsonObject.mapValuesTo(LinkedHashMap()) { (_, value) ->
            val download = value.jsonObject
            Download(
                language = download.getValue("language").jsonPrimitive.content,
                timestamp = download.getValue("timestamp").jsonPrimitive.long,
                tag = download["tag"]?.jsonPrimitive?.contentOrNull
            )
        }
        return DownloadIndex(
            checkedAt = json.getValue("checkedAt").jsonPrimitive.long,
            changedAt = json.getValue("changedAt").jsonPrimitive.long,
            manifestTag = json["manifestTag"]?.jsonPrimitive?.contentOrNull,
            files = files
        )
    }

    private fun toJson(download: Download): JsonObject {
        return buildJsonObject {
            put("language", download.language)
            put("timestamp", download.timestamp)
            put("tag", download.tag)
        }
    }

    /** Only has safe characters, because the server chooses the path and it could lead out of a folder. */
    private fun nameOf(path: String): String {
        val hash = path.encodeToByteArray().fold(HASH_START) { hash, byte ->
            (hash xor byte.toUByte().toULong()) * HASH_FACTOR
        }
        val readable = path.removeSuffix(".json").takeLast(MAX_NAME_LENGTH).lowercase().map { character ->
            if (character in 'a'..'z' || character in '0'..'9') character else '_'
        }
        return "${readable.joinToString("").trim('_')}-${hash.toString(radix = 16)}.json"
    }
}
