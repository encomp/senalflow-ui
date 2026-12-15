# senalflow-ui

A Compose Multiplatform design system (Android and iOS) for Edgar Martinez Rico's apps. Package `com.senalflow.ui`; every component is prefixed `Sf`. Material 3 underneath.

## Modules

- `:tokens`: colors (Coastal palette, light and dark), type (Manrope, JetBrains Mono for codes), shapes, spacing and motion as Kotlin values.
- `:components`: `SfTheme` and the `Sf*` components, each with Roborazzi screenshots in `components/screenshots/`.
- `:car`: Android-only pieces for a Car App Library app (androidx.car.app 1.7.0): `SfCarColors` from the tokens, `SfCarIcon`, three-state `sfCarTile`, `SfPhoneHandoffScreen` and the refresh-throttled `SfCarScreen` base.
- `:showcase`: Android gallery app (`com.senalflow.ui.showcase`) with every component in light and dark.

## Use

```kotlin
SfTheme { SfButton("Play", onClick = { }) }
```

`SfTheme(darkTheme = isSystemInDarkTheme(), motionScheme = MotionScheme.standard())`. Dark follows the system; dynamic (wallpaper) color is never used.

## Build

JDK 17, Android SDK in `local.properties`.

- `./gradlew build`: compile, tests, screenshot comparison in unit tests, ABI check.
- `./gradlew :components:verifyRoborazziAndroidHostTest` checks screenshots; `recordRoborazziAndroidHostTest` re-records them.
- `./gradlew :showcase:assembleDebug` builds the gallery.
- `-Psenalflow.ios=false` skips the Apple targets.

## Fonts

Bundled as Compose resources in `tokens/src/commonMain/composeResources/font/`, each with its SIL Open Font License 1.1 text next to it:

- Manrope 4.504, weights 400 to 800, static TTFs from [googlefonts/manrope](https://github.com/googlefonts/manrope) at commit `6f81ebecdf65e4463b798cc07b16a4f8d5216917` (the upstream google/fonts `ofl/manrope` names), license in `manrope_ofl.txt`.
- JetBrains Mono 2.304, Medium and SemiBold, from the [JetBrains/JetBrainsMono v2.304 release](https://github.com/JetBrains/JetBrainsMono/releases/tag/v2.304), license in `jetbrains_mono_ofl.txt`.

## License

Apache-2.0, see `LICENSE`. Fonts: SIL OFL 1.1, see above.
