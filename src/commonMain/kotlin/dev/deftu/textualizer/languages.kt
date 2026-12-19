package dev.deftu.textualizer

import dev.deftu.textile.Text

/** This text with every localized part in [language]. */
public fun Text.inLanguage(language: Language): Text {
    return TextLanguages.translate(this, language, 0)
}

public fun Text.inLanguage(language: String): Text {
    return inLanguage(Language(language))
}
