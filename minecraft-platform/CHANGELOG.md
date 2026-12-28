# Changelog

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

### Added

- `MCLocalization.pattern`, which returns any mod's text as its language file has it, for mods that show texts of other mods.

### Fixed

- Players with English (US) no longer see the English (UK) texts of a mod that has both. The same went for any other default language with a close relative.
- Texts such as `%date%` no longer show up as `%sate%`.

## [1.0.0-rc.1] - 2026-12-23

### Added

- Support for Minecraft 1.21.11 and 26.1 to 26.4 on Fabric and NeoForge.
- Support for Minecraft 1.8.9 on Ornithe.
- Plurals, with the right forms for each language: `lang.plural("examplemod.tickets", 5)`.
- Relative times and durations in the player's language, such as "5 minutes ago", "yesterday" and "2h 5m".
- Translations can be updated from Crowdin or another server without a new release. Each mod decides whether it uses this.
- Lists of names in the player's language, such as "Alex, Sam, and Jo".
- `toLocale`, for dates and numbers in the player's language.
- Variants, for texts that change with gender and the like: `lang.variant("examplemod.joined", "female")`.
- Named values: `"Hello, {name}!"` and `"name" to "Alex"`.
- `forPlayer`, which translates to the language a player has selected.
- `text`, which keeps the styles of its arguments and follows the selected language.
- `forLanguage`, `allLanguages`, `fallback`, `reload` and `onChange`.
- Resource packs can replace a mod's translations.
- `I18n` and `Component.translatable` find a mod's translations without Fabric API, also on dedicated servers.
- `textualizer`, a library for bots, desktop apps and other programs outside of Minecraft. The mod includes it.
- `textualizer-compose`, a library for Compose Multiplatform.
- `textualizer-download`, a library that downloads translations. The mod includes it.
- `textualizer-format`, a library for times, durations and lists. The mod includes it.
- A new logo.

### Changed

- Textualizer is now licensed under AGPL-3.0-or-later instead of LGPL-3.0-or-later.
- Textualizer now needs [Textile](https://modrinth.com/mod/textile-library).
- The mod's artifacts are now named `textualizer-minecraft-platform-<version>-<loader>`, such as `textualizer-minecraft-platform-1.21.1-fabric`.
- Language files are read from `assets/<mod ID>/lang/en_us.json`, where Minecraft keeps them, instead of `languages/en_US.json`.
- Each mod creates its own `MCLocalization("examplemod")`, which replaces the shared `MCLocalization.current()`.
- `get(key, ...)` is now `string(key, ...)`.
- Language files use `{name}` for values instead of `%s`.

### Removed

- Builds for 1.12.2 to 1.20.6 (except 1.20.1) and 1.21.2 to 1.21.5. You can still download earlier releases for those versions.
- Fabric and Forge builds for 1.8.9. Use the Ornithe build.
