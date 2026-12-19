# Plurals

Give each form its own key, ending in `.one`, `.other` and so on:

```json
{
    "messages.zero": "No new messages",
    "messages.one": "{count} new message",
    "messages.other": "{count} new messages"
}
```

```kotlin
localization.plural("messages", 0).string // No new messages
localization.plural("messages", 1).string // 1 new message
localization.plural("messages", 5).string // 5 new messages
```

`plural` returns [text](text.md), so add `.string` if you need a string. The count fills `{count}`.
It can be an `Int` or a `Long`. You can pass more values after it. If `unread.other` is `"{count} unread in {room}"`:

```kotlin
localization.plural("unread", 5, "room" to "Lobby").string // 5 unread in Lobby
```

## Which forms a language needs

The forms are `zero`, `one`, `two`, `few`, `many` and `other`. The rules come from
[Unicode CLDR](https://www.unicode.org/cldr/charts/latest/supplemental/language_plural_rules.html), and each file only
needs the forms of its own language. English uses `one` and `other`. Polish also uses `few` and `many`:

```json
{
    "messages.one": "{count} nowa wiadomość",
    "messages.few": "{count} nowe wiadomości",
    "messages.many": "{count} nowych wiadomości",
    "messages.other": "{count} nowej wiadomości"
}
```

- Always add `other`. It also replaces any form that is missing.
- `zero` works in every language. If you add it, it is used for 0.
