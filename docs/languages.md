# Choosing a language

## The active language

```kotlin
localization.language = Language("de_de")
```

Everything you get from `localization` uses the active language. This fits an app with one user.

`de-DE`, `de_DE` and `de_de` all mean the same language. `localization.languages` lists the ones that were loaded, for
example to fill a settings menu.

## One language per user

A bot or server talks to many people at once. Ask for a translator in each user's language, and leave the active one
alone:

```kotlin
val translator = localization.forLanguage(user.locale)
translator.string("greeting", "name" to user.name)
```

A translator has the same `string`, `text`, `plural` and `variant` functions as `localization`. Getting one is cheap, so you don't
need to store it.

## Missing translations

If a language doesn't have a translation, Textualizer looks in this order:

1. The fallback you set for that language
2. The same language from another region, so `de_at` finds `de_de`
3. The default language

If none of them has it, you get the key back. `localization.has(key)` tells you whether there is a translation.

Set a fallback when you build the localization:

```kotlin
val localization = Localization("en_us") {
    classpath("lang")
    fallback("ca_es", "es_es")
}
```

## Every translation of one key

`allLanguages` returns the languages that have their own translation, which helps with APIs that want all of them at
once:

```kotlin
for ((language, text) in localization.allLanguages("command.help.description")) {
    println("$language: $text")
}
```

## Reacting to changes

```kotlin
val listener = localization.onChange { refreshWindowTitle() }

listener.close() // when you no longer need it
```

The listener runs after a new language or a reload, on the thread that caused it.
