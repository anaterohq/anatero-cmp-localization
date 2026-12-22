# anatero-cmp-localization

[![Maven Central](https://img.shields.io/maven-central/v/com.anatero.cmp/localization?label=Maven%20Central)](https://central.sonatype.com/artifact/com.anatero.cmp/localization)
[![CI](https://github.com/anaterohq/anatero-cmp-localization/actions/workflows/ci.yml/badge.svg)](https://github.com/anaterohq/anatero-cmp-localization/actions/workflows/ci.yml)
[![Kotlin](https://img.shields.io/badge/dynamic/toml?url=https://raw.githubusercontent.com/anaterohq/anatero-gradle-plugins/main/gradle/libs.versions.toml&query=%24.versions.kotlin&label=Kotlin&logo=kotlin&color=7F52FF)](https://kotlinlang.org)
[![Platforms](https://img.shields.io/badge/platforms-android%2024%2B%20%7C%20iOS%20%7C%20JVM%20%7C%20wasm-lightgrey)](#install)
[![API reference](https://javadoc.io/badge2/com.anatero.cmp/localization/API%20reference.svg)](https://javadoc.io/doc/com.anatero.cmp/localization)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue)](LICENSE)

In-app language switch and right-to-left layout for Compose Multiplatform, on Android, iOS, desktop and web, with a loader for the web fonts your app ships for non-Latin scripts.

Artifact: `com.anatero.cmp:localization`. Package: `com.anatero.cmp.localization`.

## Why it exists

Compose resources follow the device language. Letting people pick another language inside the app means overriding the locale differently on each platform: Android's configuration, iOS's `AppleLanguages`, the JVM default locale, and `navigator.languages` in the browser. Right-to-left layout has to follow the same choice, and on web there is no system font for Hebrew, Arabic, Devanagari, Chinese or Japanese, so those scripts draw as empty boxes until the app loads one.

Every project needs the same work, and without a shared library each agent rediscovers the four platform tricks, the Hebrew `iw`/`he` mismatch and the thin variable fonts on web, one bug report at a time. With this library, an agent wraps the app in `ProvideLanguage(language)` and the rest is done.

It ships no content: no languages, no strings, no flags, no fonts. Your app decides which languages it offers, and brings their strings (`values-<code>` folders in its own composeResources), flags and fonts.

## Install

```kotlin
kotlin.sourceSets.commonMain.dependencies {
    implementation("com.anatero.cmp:localization:1.0.1")
    // or, once the Anatero catalog lists 1.0.1: implementation(anatero.localization)
}
```

Targets: `android · iosArm64 · iosSimulatorArm64 · jvm · wasmJs`.

## Use

Make your languages, resolve one from the saved choice and the device, and wrap the app. `resolve` takes whole tags such as `pt-BR` or `zh-Hans` and matches them by language, reads the device's own language (never the one picked in the app), and only ever returns one of `languages`, else `fallback`:

```kotlin
val english = AppLanguage("en", "English")
val french = AppLanguage("fr", "Français")
val hebrew = AppLanguage("he", "עברית", rtl = true)
val languages = listOf(english, french, hebrew)

var language by remember { mutableStateOf(AppLanguage.resolve(settings.language, languages = languages, fallback = english)) }

ProvideLanguage(language) {
    AppTheme {
        LanguagePicker(languages, onPick = { language = it; settings.language = it.code })
    }
}
```

`ProvideLanguage` makes Compose resources read the language's strings and lays everything out right to left when `rtl` is true. `appLocale()` is the locale they read now.

### Bring your own flags and fonts

Anything else your app shows with a language lives in your own type, next to the `AppLanguage`:

```kotlin
enum class Language(val app: AppLanguage, val flag: DrawableResource, val webFont: String? = null) {
    English(AppLanguage("en", "English"), Res.drawable.flag_us),
    Hebrew(AppLanguage("he", "עברית", rtl = true), Res.drawable.flag_il, webFont = "font/noto_sans_hebrew.ttf"),
    ;

    /** People notice their own flag: the British one for English in the UK. */
    fun flagIn(region: String?): DrawableResource = when {
        this == English && region == "GB" -> Res.drawable.flag_gb
        else -> flag
    }
}

Image(painterResource(language.flagIn(deviceRegion)), contentDescription = null)
```

`deviceRegion` is the country the device is set to (an ISO 3166 code such as `GB`), never the language picked in the app.

On web, give the theme a font for a script the browser can't draw. Put the font in your own composeResources (under `wasmJsMain` keeps it out of the other platforms) and hand `rememberScriptFamily` its path and how to read it:

```kotlin
val scriptFamily = rememberScriptFamily(language.webFont) { Res.readBytes(it) }
AppTheme(fontFamily = scriptFamily) { ... }
```

It is null for a null path, until the font is loaded, and always on Android, iOS and desktop, whose system fonts cover every script. Characters the font lacks, like Latin in Hebrew text, fall back to the default font. A variable font gets real Normal to Bold weights from its weight axis instead of its thinnest. Each font is read once per session. To show every language's name in its own script before its font has loaded, give the menu a font that holds those names, from your own resources too.

Fonts you ship carry their own licence (Noto is under the SIL Open Font License): keep their notices with your app.

### Web

On web, Compose resources read `navigator.languages`, and read it again on the window's `languagechange` event, which the library fires when the language changes. Add this script to your `index.html`, before the app's script, or the switch does nothing there:

```html
<script>
    var languages = Object.getOwnPropertyDescriptor(Navigator.prototype, "languages");
    Object.defineProperty(Navigator.prototype, "languages", Object.assign({}, languages, {
        get: function () { return window.__customLocale ? [window.__customLocale] : languages.get.apply(this); }
    }));
</script>
```

## License

Apache-2.0 ([LICENSE](LICENSE)).

## Contribute

```bash
./gradlew check
```

See [CONTRIBUTING.md](CONTRIBUTING.md).
