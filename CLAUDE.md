# senalflow-ui

Public Compose Multiplatform design system for Edgar's apps (Showtrip first). Apache-2.0. Package com.senalflow.ui, components prefixed Sf.

## Essentials (dev-practices)
- Don't block on Edgar: decide, then record each call as `Ruling: <what> — <why> — <cost if wrong>` in docs/rulings/<plan>.md. Only hands-on or irreversible steps (devices plugged or unplugged, sign-ins, Play uploads, production, deleting data) wait for his typed yes.
- An approved plan covers its commits, push, PR and merge to main once CI is green.
- Fix every bug you find while building, now: failing test first, fix in the same branch.
- Test first; never skip, ignore or weaken a test to go green.
- Stop emulators and other heavy processes you started as soon as you're done; never stop ones you didn't start.
- Plain English in docs and messages.
- Full rules: the dev-practices plugin (enabled in .claude/settings.json; core plus the pack skills) and .claude/dev-profile.md for this repo's own rules. If the plugin isn't loaded, read https://github.com/encomp/claude-plugins/tree/main/plugins/dev-practices.

## Design system promises
Apps rely on these. Details and token names: .claude/dev-profile.md.
- Motion: one central object per screen. Three states: waiting stays alive; success morphs to teal and bumps once; a problem turns amber with the reason and one way out, and never shakes (the shake is only for a wrong entry).
- Only the central object may loop (one loop per screen).
- All durations come from SfMotion tokens, never raw numbers.
- Reduced motion keeps every state change and drops the movement.
- Accessibility: 48 dp touch targets; 4.5:1 contrast in light and dark; 200% font with nothing cut off; colour is never the only signal; a state change is announced once (polite live region).
- Components first: apps build screens only from Sf components. A new visual piece lands here first, with its showcase entry, Roborazzi light and dark screenshots of each state, and a semantics test.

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

## Working agreement
- Smallest complete change. A known limit gets a comment: // shortcut: <limit>, <when to upgrade>.
- Plain English in docs and messages.
