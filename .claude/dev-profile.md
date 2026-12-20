# senalflow-ui profile

This repo is a design system that apps build on (Compose Multiplatform, package com.senalflow.ui, components prefixed Sf). Apps get their screens from Sf components and nothing else, so anything an app needs to look or move the same everywhere is decided here first.

## Tokens are the only source
- Colour, type, shape, spacing and motion come from :tokens. No literal colours, sizes or raw durations in components.
- Durations come from SfMotion constants (for example PRESS_MILLIS, STATE_CHANGE_MILLIS, MORPH_MILLIS, HALO_MILLIS, POP_MILLIS, SHEET_MILLIS, SUCCESS_MILLIS) and its shared specs (easing, spring, breathe). A new motion gets a new token first.

## Motion contract (what apps can count on)
- One central object per screen carries the state.
- Three states. Waiting stays alive (a slow loop such as the halo or breathe). Success morphs to teal (MORPH_MILLIS) and bumps once (POP_MILLIS). A problem turns amber, says the reason and offers one way out; a problem state never shakes (SHAKE_MILLIS is only for a wrong entry).
- Only the central object may loop, so a screen has at most one loop. Steady loops (playing, linked) rest after SETTLE_MILLIS; waiting loops never do.
- Reduced motion keeps every state change (colour, shape, text) and drops the movement.

## Accessibility numbers
- Touch targets at least 48 dp.
- Contrast at least 4.5:1 in light and dark.
- 200% font scale with nothing cut off.
- Colour is never the only signal.
- A state change is announced once (polite live region).

## Every component
- A showcase entry, light and dark.
- Roborazzi screenshots, light and dark, of each state. Look at every PNG.
- A semantics test (role, label, state, announcement).
- Public API change: run updateKotlinAbi and commit the .api files.
- iOS targets are compile-only: no Android-only code in commonMain.
