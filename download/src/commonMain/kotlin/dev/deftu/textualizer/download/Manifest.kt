package dev.deftu.textualizer.download

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long

/** What is used of a Crowdin distribution's `manifest.json`. [content] has the paths of every language. */
internal class Manifest(val timestamp: Long, val content: Map<String, List<String>>) {
    companion object {
        fun parse(text: String): Manifest {
            try {
                val json = Json.parseToJsonElement(text).jsonObject
                val content = json.getValue("content").jsonObject.mapValues { (_, paths) ->
                    paths.jsonArray.map { path -> path.jsonPrimitive.content }
                }
                return Manifest(json.getValue("timestamp").jsonPrimitive.long, content.filterKeys(String::isNotBlank))
            } catch (exception: IllegalArgumentException) {
                throw DownloadException("The manifest is not a Crowdin manifest", exception)
            } catch (exception: NoSuchElementException) {
                throw DownloadException("The manifest is not a Crowdin manifest", exception)
            }
        }
    }
}
