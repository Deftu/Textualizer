package dev.deftu.textualizer

import java.util.Locale

/** For dates and numbers in this language. Drops what is not valid in a language tag, down to [Locale.ROOT]. */
public fun Language.toLocale(): Locale {
    return Locale.forLanguageTag(code.replace('_', '-'))
}
