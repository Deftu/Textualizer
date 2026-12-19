# Custom sources and hosts

## Sources

A `TranslationSource` returns every translation it has, grouped by language. Use one if your translations are in a
database or come from a web service:

```kotlin
class DatabaseSource(private val database: Database) : TranslationSource {
    override fun load(): Map<Language, Map<String, String>> {
        return database.languageCodes().associate { code ->
            Language(code) to database.translations(code)
        }
    }
}

val localization = Localization("en_us") {
    classpath("lang")
    source(DatabaseSource(database))
}
```

`load` runs once when you build the localization and again on every `reload`. If it is slow, do both on a background
thread. Other threads can keep translating during a reload.

To leave out what does not fit the sources before yours, override `load(earlier)`. `earlier.accepts(key, value)` tells you
whether the default language has the key and the placeholders.

For JSON text in Textualizer's format, `LanguageFile.parse(name, text)` gives you the translations. `name` is only used in
error messages.

## Hosts

Use a `LocalizationHost` to plug into a program that has its own language setting and translations. The Minecraft mod is
built on one.

```kotlin
class AppHost(private val app: App) : LocalizationHost {
    override val language: Language
        get() = Language(app.languageCode)

    override fun find(key: String): String? {
        return app.translations[key]
    }

    override fun onChange(listener: () -> Unit) {
        app.onLanguageChanged(listener)
    }
}

val localization = Localization("en_us") {
    classpath("lang")
    host(AppHost(app))
}
```

- The host picks the language, so setting `localization.language` throws an exception.
- A translation from the host wins over your sources. A value that one of your sources has too does not count as the
  host's: the host may have loaded that file itself, so your last source wins.
- Call the listener after the language or any translation changes.
- Override `wrap` to replace the content of translated text with your own type.
