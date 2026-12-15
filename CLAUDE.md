# senalflow-ui

Public Compose Multiplatform design system for Edgar's apps (Showtrip first). Apache-2.0. Package com.senalflow.ui, components prefixed Sf.

## Rules
- Material 3 under the hood; apps use only Sf* components, never Material directly.
- :car is Android-only (Car App Library 1.7.0 exactly, no iOS targets); it takes colours from :tokens and has host tests, no screenshots.
- Tokens (:tokens) are the only source of color, type, shape, spacing and motion. No literal colors or sizes in components.
- Kotlin explicit API mode is on in :tokens, :components and :car: every public declaration states its visibility.
- Binary compatibility: the Kotlin Gradle plugin's ABI validation. checkKotlinAbi runs in ./gradlew check; whenever the public API changes, run ./gradlew updateKotlinAbi and commit the updated .api files (tokens/api, components/api, car/api) with the change. Version 0.x.
- Every component is in the showcase, light and dark, and has a Roborazzi screenshot (light and dark).
- Never product code, keys, or third-party brand names or logos.
- iOS targets are compile-only; never put Android-only code in commonMain. -Psenalflow.ios=false skips them.

## Build
- JDK 17 at ~/.local/share/java/jdk-17, ANDROID_HOME=~/Android/Sdk (local.properties, not committed).
- ./gradlew build must pass before any commit.

## Tests
- Test first. Screenshot tests fail before the component exists; record with recordRoborazziAndroidHostTest and look at every PNG.

## Rules from Edgar
- An approved plan covers its local commits on a branch. Ask Edgar, in his own typed words, before: code edits outside an approved plan, pushes, PRs, creating repos, anything destructive.
- Smallest complete change. A known limit gets a comment: // shortcut: <limit>, <when to upgrade>.
- Plain English in docs and messages.
