package dev.deftu.textualizer

/** `en-US`, `en_US` and `en_us` are the same language. */
public class Language(code: String) {
    /** Lowercase, with underscores, as in Minecraft's file names. */
    public val code: String = code.replace('-', '_').lowercase()

    /** The code without a region: `en` for `en_us`. */
    public val base: String = this.code.substringBefore('_')

    init {
        require(this.code.isNotBlank()) { "A language code must not be blank" }
    }

    override fun equals(other: Any?): Boolean {
        return this === other || other is Language && code == other.code
    }

    override fun hashCode(): Int {
        return code.hashCode()
    }

    override fun toString(): String {
        return code
    }
}
