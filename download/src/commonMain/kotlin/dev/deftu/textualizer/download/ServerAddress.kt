package dev.deftu.textualizer.download

internal class ServerAddress(url: String) {
    private companion object {
        val ALLOWED = "https://.+|http://(localhost|127\\.0\\.0\\.1)([:/].*)?".toRegex()
        const val UNRESERVED = "/-._~"
        const val HEX = 16
    }

    private val base = url.trimEnd('/')

    init {
        require(ALLOWED.matches(base)) { "Translations can only be downloaded over HTTPS: $url" }
    }

    /** Escapes what file names may have, such as spaces. */
    fun of(path: String): String {
        return base + path.encodeToByteArray().joinToString("") { byte ->
            val character = byte.toInt().toChar()
            if (character in 'a'..'z' || character in 'A'..'Z' || character in '0'..'9' || character in UNRESERVED) {
                character.toString()
            } else {
                "%" + byte.toUByte().toString(HEX).uppercase().padStart(2, '0')
            }
        }
    }
}
