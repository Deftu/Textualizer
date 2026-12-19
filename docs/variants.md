# Variants

Some texts change with who or what they are about. Give each version its own key, with an ending you choose:

```json
{
    "joined.female": "{name} joined with her pet",
    "joined.male": "{name} joined with his pet",
    "joined.other": "{name} joined with their pet"
}
```

```kotlin
localization.variant("joined", "female", "name" to "Alex").string // Alex joined with her pet
localization.variant("joined", "male", "name" to "Alex").string   // Alex joined with his pet
localization.variant("joined", "none", "name" to "Alex").string   // Alex joined with their pet
```

- Always add `other`. It is used for everything that has no version of its own.
- The endings are up to you. `formal` and `casual` work just as well.
- `variant` returns [text](text.md), so add `.string` if you need a string.

## Every language has its own versions

A language only writes the versions it needs. If a sentence is the same for everyone, `joined.other` is enough:

```json
{
    "joined.other": "{name} ist mit einem Haustier beigetreten"
}
```

It also works the other way around. A language can have a `female` version even if the default language only has `other`,
so pass the variant whenever you know it.

## Together with a count

Pass a count as well, and add the [plural form](plurals.md) at the end of the key:

```json
{
    "pets.female.one": "her pet",
    "pets.female.other": "her {count} pets",
    "pets.other.one": "their pet",
    "pets.other.other": "their {count} pets"
}
```

```kotlin
localization.variant("pets", "female", 1).string // her pet
localization.variant("pets", "female", 3).string // her 3 pets
```
