# Styled text

`string` gives you a `String`. `text` gives you a Textile `Text`, which keeps the styles of its arguments. This example
uses `textile-discord`:

```kotlin
val greeting = localization.text("greeting", "name" to DiscordText { bold("Alex") })

DiscordText.render(greeting) // Hello, **Alex**!
greeting.string              // Hello, Alex!
```

The translation decides where the name goes, and the name stays bold in every language. See
[Textile's documentation](https://github.com/Deftu/Textile#documentation) for styles and other targets.

## Text follows the language

You can keep a `Text` for as long as you like. If the active language changes, it shows the new one:

```kotlin
val title = localization.text("settings.title")

title.string // Settings
localization.language = Language("de_de")
title.string // Einstellungen
```

Text from `forLanguage` stays in that language. To get one message in another language, use `inLanguage`:

```kotlin
greeting.inLanguage("de_de").string // Hallo, Alex!
```

It also works on text that contains translations somewhere inside.

## Text you draw every frame

Create the text once and read `string` from it. It is put together the first time, and again after the language changes.
In between, reading it allocates nothing.

`string(key)` and `text(key)` without arguments don't allocate either.

To cache something else that depends on translations, store `localization.revision` with it. It is a different object
after every change, so compare it with `===`.
