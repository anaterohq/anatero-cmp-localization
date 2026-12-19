# anatero-cmp-localization

[![Maven Central](https://img.shields.io/maven-central/v/com.anatero.cmp/localization?label=Maven%20Central)](https://central.sonatype.com/artifact/com.anatero.cmp/localization)
[![CI](https://github.com/anaterohq/anatero-cmp-localization/actions/workflows/ci.yml/badge.svg)](https://github.com/anaterohq/anatero-cmp-localization/actions/workflows/ci.yml)
[![Kotlin](https://img.shields.io/badge/dynamic/toml?url=https://raw.githubusercontent.com/anaterohq/anatero-gradle-plugins/main/gradle/libs.versions.toml&query=%24.versions.kotlin&label=Kotlin&logo=kotlin&color=7F52FF)](https://kotlinlang.org)
[![Platforms](https://img.shields.io/badge/platforms-android%2024%2B%20%7C%20iOS%20%7C%20JVM%20%7C%20wasm-lightgrey)](#install)
[![API reference](https://javadoc.io/badge2/com.anatero.cmp/localization/API%20reference.svg)](https://javadoc.io/doc/com.anatero.cmp/localization)
[![License](https://img.shields.io/badge/license-Apache%202.0%2C%20fonts%20OFL%201.1-blue)](#license)

In-app language switch, right-to-left, flags, and web fonts for non-Latin scripts, on Android, iOS, desktop and web.

Artifact: `com.anatero.cmp:localization`. Package: `com.anatero.cmp.localization`.

## Why it exists

Compose resources follow the device language. Letting people pick another language inside the app means overriding the locale differently on each platform: Android's configuration, iOS's `AppleLanguages`, the JVM default locale, and `navigator.languages` in the browser. Right-to-left layout has to follow the same choice, and on web there is no system font for Hebrew, Arabic, Devanagari, Chinese or Japanese, so those scripts draw as empty boxes until the app loads one.

Every project needs the same work, and without a shared library each agent rediscovers the four platform tricks, the Hebrew `iw`/`he` mismatch and the missing web fonts, one bug report at a time. With this library, an agent wraps the app in `ProvideLanguage(language)` and passes `rememberScriptFamily(language)` to the theme, and the rest is done.

It ships eleven languages: English, Spanish, French, German, Dutch, Portuguese, Chinese, Japanese, Hindi, Arabic and Hebrew, each with a flag. Your app still owns its strings: put them in `values-<code>` folders in your own composeResources. It can add languages of its own, too (see below).

## Install

```kotlin
kotlin.sourceSets.commonMain.dependencies {
    implementation("com.anatero.cmp:localization:1.0.0")
    // or, once the Anatero catalog lists 1.0.0: implementation(anatero.localization)
}
```

Targets: `android · iosArm64 · iosSimulatorArm64 · jvm · wasmJs`.

The web fonts, and the language-name fonts cut from them, are Noto Sans, under the SIL Open Font License, not Apache-2.0: see [License](#license).

## Use

Resolve the language once, from the saved choice and the device, and wrap the app. `resolve` takes whole tags such as `pt-BR` or `zh-Hans` and matches them by language, and it reads the device's own language, never the one picked in the app:

```kotlin
var language by remember { mutableStateOf(AppLanguage.resolve(settings.language)) }

ProvideLanguage(language) {
    AppTheme(fontFamily = rememberScriptFamily(language)) {
        LanguagePicker(
            languages = AppLanguage.entries,
            onPick = { language = it; settings.language = it.code },
        )
    }
}
```

Each `AppLanguage` has a `code`, a `nativeName` to show in the picker, a `flag` to draw with `painterResource(language.flag)`, and `rtl`. The flags are also public as `com.anatero.cmp.localization.resources.Res.drawable.flag_*`.

`AppLanguage.entries` is the eleven this library ships. An app that ships another language makes its own, with a flag from its own resources, and passes its list wherever languages are listed or resolved:

```kotlin
val italian = AppLanguage("it", "Italiano", Res.drawable.flag_it)
val languages = AppLanguage.entries + italian

var language by remember { mutableStateOf(AppLanguage.resolve(settings.language, languages = languages)) }
```

`resolve` only ever returns one of `languages`, else `fallback` (English unless you pass another). A language you add has no native-name font and no web script font from this library: a Latin, Greek or Cyrillic one needs none, and for another script give the theme your own font on web.

People notice their own flag. `language.flagIn(deviceRegion)` shows the British flag for English in the UK and Portugal's for Portuguese in Portugal, and `flag` everywhere else. `deviceRegion` is the country the device is set to, never the language picked in the app.

Draw each name in its own script with `rememberNativeNameFonts()`. On web the full script fonts aren't there until the language is picked, so without it 中文, 日本語, हिन्दी, العربية and עברית show as boxes. These fonts hold only those words, a few KB each:

```kotlin
val nameFonts = rememberNativeNameFonts()
AppLanguage.entries.forEach { language ->
    DropdownMenuItem(text = { Text(language.nativeName, fontFamily = nameFonts[language]) }, onClick = { ... })
}
```

`scripts/make-language-name-fonts.py` cuts them from the Noto fonts (fontTools); run it again when a `nativeName` changes or a language joins.

On web, Compose resources read `navigator.languages`. Add this script to your `index.html`, before the app's script, or the switch does nothing there:

```html
<script>
    var languages = Object.getOwnPropertyDescriptor(Navigator.prototype, "languages");
    Object.defineProperty(Navigator.prototype, "languages", Object.assign({}, languages, {
        get: function () { return window.__customLocale ? [window.__customLocale] : languages.get.apply(this); }
    }));
</script>
```

## License

The code is Apache-2.0 ([LICENSE](LICENSE)). The fonts it ships are Noto Sans, under the [SIL Open Font License 1.1](https://openfontlicense.org): Noto Sans Arabic, Devanagari and Hebrew (The Noto Project Authors), and Noto Sans JP and SC (Adobe), plus the language-name fonts cut from them. Each font's copyright notice and licence travel with it in the artifact, as Compose resources at `files/fonts/<Font>-OFL.txt` (`Res.readBytes("files/fonts/NotoSansJP-OFL.txt")`, for an about screen). [NOTICE](NOTICE) lists every font, its authors and its licence. An app that bundles this library ships those fonts, so keep the notices with it.

## Contribute

```bash
./gradlew check
```

See [CONTRIBUTING.md](CONTRIBUTING.md).
