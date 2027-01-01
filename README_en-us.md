<p align="center">
  <img src="docs/icon.png" width="160" alt="Meteor I18n Support">
</p>

<h1 align="center">Meteor I18n Support</h1>

<p align="center"><a href="./README.md">简体中文</a> · <a href="./README_zh-tw.md">繁體中文</a> · English</p>

<p align="center">
  <img src="https://img.shields.io/github/repo-size/xjjakm/Meteor-I18n-Support-plugin" alt="repo-size">
  <img src="https://img.shields.io/github/downloads/xjjakm/Meteor-I18n-Support-plugin/total" alt="Downloads">
  <img src="https://img.shields.io/github/languages/code-size/xjjakm/Meteor-I18n-Support-plugin" alt="GitHub code size in bytes">
  <img src="https://img.shields.io/github/license/xjjakm/Meteor-I18n-Support-plugin?logo=mdBook&color=FF8C00" alt="license">
</p>

> This repository now accepts bug reports and pull requests. Please submit any bugs and translation issues for mods downloaded from this repository to this repository, because this branch's code differs greatly from yalu's.

#### This addon adds lang language file support to the Meteor client, so most text can be changed without hardcoding it.
#### This fork adds Traditional Chinese (Taiwan) language support, and only supports the latest version.
### How to use?
1. Download the mod for the correct Minecraft version from **Actions** or **Releases**.
2. Download the matching version of the Meteor client itself (still need Fabric API, minecraft version >= 26.2-5).
3. Put this mod into the `mods` folder.

### Notes
- !!! This addon has fairly strict requirements on the game version.
- !!! This addon has not been thoroughly tested; when used together with other addons there is a small chance of conflicts. If the game crashes, try removing this addon, or submit a bug report.
- !!! This addon is now compatible with [Catppuccin addon](https://github.com/X-C-0/catppuccin-addon) and [Meteor+](https://github.com/MeteorClientPlus/MeteorPlus). If you encounter issues caused by running together with these two addons, please report them.
- !!! This addon can also support other Meteor addons: untranslated text encountered at runtime is recorded to `meteori18n/miss/xx_xx.json`; after translating it, put it into `meteori18n/lang/xx_xx.json`.
- !!! This addon does not adapt to already-localized Meteor clients by default.
- !!! [MeteorCN](https://github.com/dingzhen-vape/MeteorCN) will no longer be updated.

### Features
- Meteor's own language files are implemented via hardcoding — all text is written directly in the code.

- This branch now uses the original translation method again (the Mixins Direct-Edit System was removed in `26.2-8`; the Universal Text Replacement Table was removed in `26.2-9`).

Translation method: Translator language file system (standard key-value)
**Files:** [zh_cn.json](src/main/resources/assets/yalu/lang/zh_cn.json) / [zh_tw.json](src/main/resources/assets/yalu/lang/zh_tw.json) / [en_us.json](src/main/resources/assets/yalu/lang/en_us.json)

**Core classes:** [Translator.java](src/main/java/com/yalu/addon/Translator.java) + [TransEngine.java](src/main/java/com/yalu/addon/util/TransEngine.java) + [KeyBuilder.java](src/main/java/com/yalu/addon/util/KeyBuilder.java) + various Mixins (ModuleMixin, SettingMixin, CategoryMixin, TabMixin, etc.)

**How it works:** Standard JSON language files are loaded through Minecraft's `ResourceManager`, building a `key → translation` HashMap. Various Mixins call `TRANSLATOR.Translate(key, fallbackName)` when objects are initialized to replace fields (e.g. `title`, `description`, `name`).

**Coverage (5295 keys in total, identical across the three language files):**

| Prefix | Keys | Content |
| ---- | ---- | ------- |
| `Module` | 725 | Module names, descriptions, setting group names (incl. Meteor+ / Meteor-I18n-Support) |
| `Setting` | 3245 | Setting names and descriptions (incl. Meteor+, and HUD / Config / GUI theme settings) |
| `Gui` | 489 | Generic GUI text, labels, section titles, placeholders |
| `Dropdown` | 340 | Dropdown options (Meteor and Catppuccin themes) |
| `Particles` | 129 | Particle selection screen title and particle names |
| `font` | 108 | Font names, font types and the Select button in the font screen |
| `Command` | 86 | 43 commands × title/description (Meteor 39 + Meteor+ 4) |
| `Button` | 58 | Meteor GUI buttons |
| `Hud` | 30 | 15 HUD elements × name/description |
| `hud_preset` | 22 | HUD preset names |
| `meteori18n` | 32 | Addon's own command output and chat prefix |
| `about` | 9 | About page |
| `Category` | 8 | Module categories |
| `Tab` | 7 | Tabs |
| `mixinButton` | 6 | Vanilla-style injected buttons |
| `modmenu` | 1 | ModMenu integration |

**Key formats:**
- Module: `Module.{source}.{module}` / `.Description`; setting group: `Module.{source}.{module}.{group}.name`
- Setting: `Setting.{source}.{setting}` / `.Description`; standalone groups: `Setting.{hud|config|gui_theme}.{group}.name`
- Command: `Command.{source}.{command}.title` / `.description`
- HUD element: `Hud.{source}.{group}.{element}.name` / `.description`
- HUD preset: `hud_preset.{source}.{element}.{preset}.name`
- Category / Tab: `Category.Meteor.{category}`, `Tab.Meteor.{tab}`
- Font: `font.Meteor.{font}`, `font.Meteor.{regular|bold|italic|bold_italic|select}`
- Particle: `Particles.Meteor.{particle_id}`; the particle selection screen title is always `Particles.Meteor.Title`

`{source}` is derived from the addon's `addon.name` (`Meteor`, `Meteor+`, `Meteor-I18n-Support`, etc.); categories and tabs always use the `Meteor` prefix.

**Multi-addon prefix support:** `ModuleMixin`'s `@Inject onInit` dynamically picks up the addon prefix from `addon.name` (e.g. `Meteor`, `Meteor+`, `Meteor-I18n-Support`), so each addon's module/setting translations can use its own prefixed keys (`Module.Meteor+.*`, `Module.Meteor-I18n-Support.*`, etc.)

**GUI rendering-layer coverage (key namespaces by widget type):**
- Generic GUI text: labels / section titles / placeholders / screen-drawn text (`Gui.Meteor.*`, e.g. `(Microsoft)`)
- Meteor GUI buttons: `WButton` / `WConfirmedButton` translated at render time (`Button.Meteor.*`, e.g. Save)
- Dropdown options: both the Meteor theme and the Catppuccin theme implementations are covered (`Dropdown.Meteor.*`, e.g. LowestDistance)
- Font selection screen: the title, font names and render path all use `font.Meteor.*` (e.g. `font.Meteor.arial`, `font.Meteor.select`); the font value in the parent settings screen uses the same namespace, and the font-type dropdown uses `Dropdown.Meteor.regular` etc.
- Particle selection screen: the title and particle names use `Particles.Meteor.*` (title `Particles.Meteor.Title`, names `Particles.Meteor.{particle_id}`) instead of falling back to `Gui.Meteor.*`
- Vanilla-style injected buttons: Accounts/Proxies on the multiplayer screen, Reconnect/Auto Reconnect on the disconnect screen, Copy/Paste in books (`mixinButton.Meteor.*`)
- Addon's own messages: command output and chat prefix (`meteori18n.*`)
- Dynamic templates: numbered text is translated via templates without generating extra keys (e.g. `(N selected)`, `Reconnect (2.3)`)

**Filtering (never translated/recorded into language files):** third-party vanilla-style buttons (e.g. ViaFabricPlus), vanilla translatable text, real-time text box input, account usernames, keybind names (`RCONTROL`, etc.)

**Missing-key auto recording:** untranslated keys encountered at runtime are appended (deduplicated) to `meteori18n/miss/<current language>.json`; all dropdown candidate values are also statically enumerated and recorded at startup. `miss/xx_xx.json` holds keys present in the jar's `en_us` but missing from the target language (when the target language file does not exist, it is the full `en_us` content; new keys are not recorded until that copy is written), and recording restarts after switching language. Keys that the target language has but `en_us` lacks are written to `meteori18n/add/xx_xx.json`. Whether these two directories are cleared on startup is controlled by `autoClearMiss` / `autoClearAdd` in `meteori18n/config.json` (default `true`) or by `/meteori18n autoclear`. The `Translator` startup log prints per-group key counts (`total=N [Button=..., Dropdown=..., ...]`)

#### Real-time Language Switching (no game restart needed)
**Core classes:** [LanguageManagerMixin.java](src/main/java/com/yalu/addon/mixin/LanguageManagerMixin.java) + [LanguageRefresh.java](src/main/java/com/yalu/addon/util/LanguageRefresh.java) + [NameCache.java](src/main/java/com/yalu/addon/util/NameCache.java) + [SettingAccessor.java](src/main/java/com/yalu/addon/mixin/SettingAccessor.java)

**How it works:** `LanguageManagerMixin` injects at the TAIL of `LanguageManager.setSelected()`; after the player switches language it runs `LanguageRefresh.applyAll()` — iterating over all registered Module / SettingGroup / Setting / Category / Tab / Command / HUD elements / HUD presets, re-querying the TRANSLATOR using the original English names as keys, and updating the fields

In addition, `TranslateAddon.onInitialize()` also calls `LanguageRefresh.applyAll()`: because when `CATEGORY` is created in `TranslateAddon.<clinit>` the MC instance is still null, some modules/categories/tabs cannot be translated in their Mixin.onInit, so they need a unified re-translation once the MC instance is ready.

**Original-name recovery strategy:**
- Module.name — always kept in English and used directly as the translation key
- Category — caches the original English name via `NameCache.category()` (using `IdentityHashMap` to prevent `hashCode()` dependence on the mutable `name` from breaking the cache)
- Tab — caches the original English name via `NameCache.tab()`
- SettingGroup — caches the original English name via `NameCache.group()`
- Setting — reads the `name` field via the `SettingAccessor.getName()` Mixin Accessor (the untranslated original English)

#### Chat Commands (use Fabric API)
**Core class:** [MeteorI18nCommand.java](src/main/java/com/yalu/addon/commands/MeteorI18nCommand.java) (registered in [TranslateAddon.onInitialize](src/main/java/com/yalu/addon/TranslateAddon.java) through `ClientCommandRegistrationCallback`)

Provides the `/meteori18n` command. Entering it directly shows the help message; all output (including the `[Comet Translation]` prefix) is read from the standard language file keys `meteori18n.*`, localized to the current language, and does not go through the Meteor chat pipeline:

| Subcommand | Description |
| ------ | ---- |
| `/meteori18n` / `/meteori18n help` | Shows the help message |
| `/meteori18n reload` | Reloads and applies all three translation systems exactly as when switching languages in-game (forcibly reloads the standard language files, bypassing idempotent dedup, and can hot-reload a `zh_cn.json` modified outside the game), rebuilds the chat prefix, and refreshes open GUI/HUD editors |
| `/meteori18n info` | Shows the currently loaded language codes, translation source (jar / folder) and loaded key count |
| `/meteori18n load <jar\|folder> <auto\|xx_xx>` | Sets the translation source and language (`auto` follows the game language), saves to `meteori18n/config.json` and reloads immediately |
| `/meteori18n autoclear <miss\|add> [true\|false]` | Shows/sets whether `meteori18n/miss` or `meteori18n/add` is cleared on startup (shows the current value without arguments) |

**Notes:**
- Chat output uniformly uses the `meteori18n.*` standard language keys (e.g. `reload.success`), with no hardcoded Chinese
- The external translation directory is `<game dir>/meteori18n/lang/xx_xx.json`: it is seeded from the jar's language files on first launch, and later jar updates merge new keys into the external files (existing keys keep their external values)
- With `load folder`, only the language files in the external directory are read (jar files of the same name are not loaded); run `/meteori18n reload` after editing to hot-reload. With `load jar`, only built-in translations are used

### To-do
- Unknown

### Credits
[dingzhen-vape](https://github.com/dingzhen-vape)

AI

Meteor developers

Wurst client for the idea of I18n language file support

[KJH50's](https://github.com/KJH50) Chinese patch
