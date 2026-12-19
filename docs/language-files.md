# Language files

Each file holds one language and is named after its code, such as `en_us.json` or `de_de.json`. It is a flat JSON object.
Nested objects are an error, so write `"menu.title"` as one key.

## Placeholders

Write a name in braces where a value goes:

```json
{
    "invite": "{sender} invited you to {room}"
}
```

```kotlin
localization.string("invite", "sender" to "Alex", "room" to "Lobby") // Alex invited you to Lobby
```

The translator sees what each value is and can move it around. If you leave a value out, its `{name}` stays in the text.
Everything else is plain text, so a percent sign needs no special care.

## Versions of a text

Some texts need more than one version, for example for one message and for many. Give each version its own key with an
ending:

```json
{
    "messages.one": "{count} new message",
    "messages.other": "{count} new messages",
    "joined.female": "{name} joined with her pet",
    "joined.male": "{name} joined with his pet",
    "joined.other": "{name} joined with their pet"
}
```

[Plurals](plurals.md) and [variants](variants.md) pick the right one.

## Where files come from

```kotlin
val localization = Localization("en_us") {
    classpath("lang")
    directory(Paths.get("config/lang"))
    json("fr_fr", frenchJson)
    translations("nl_nl", "farewell" to "Tot ziens!")
}
```

- `classpath` reads a resource folder, also from inside a jar.
- `directory` reads a folder on disk. It may be missing.
- `json` takes the content of a file you loaded yourself.
- `translations` takes them from code.

If two sources have the same key for the same language, the last one wins. With the order above, files in `config/lang`
replace the ones in the jar.

`classpath` and `directory` only exist on the JVM. On other targets, use `json`, or write a
[source of your own](custom-sources.md).

## Reloading

```kotlin
localization.reload()
```

This reads every source again. If a file is broken it throws a `LanguageFileException`, and the translations you had
stay in use.
