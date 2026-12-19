package dev.deftu.textualizer

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.jvm.JvmStatic

public object LanguageFile {
    /** @throws LanguageFileException if [text] is not a flat JSON object. [name] is for the message. */
    @JvmStatic
    public fun parse(name: String, text: String): Map<String, String> {
        val root = try {
            Json.parseToJsonElement(text.removePrefix("\uFEFF"))
        } catch (exception: SerializationException) {
            throw LanguageFileException("$name is not valid JSON", exception)
        }

        if (root !is JsonObject) {
            throw LanguageFileException("$name must be a JSON object")
        }

        return root.mapValues { (key, value) ->
            if (value !is JsonPrimitive || value is JsonNull) {
                throw LanguageFileException("$name: \"$key\" must be a string. Write nested keys as \"a.b\".")
            }

            value.content
        }
    }
}
