# Task 030: Branded intro screen with the calligraphy

**Milestone:** M1 Foundation  
**Depends on:** [006](006-theme-tokens.md)  
**Size:** one PR, well under the ~600 changed-line budget

## Goal

Show the owner's 凪蔵 brush calligraphy on a short branded intro screen, and keep the Android system
splash simple (icon on true black).

## Read first

- `docs/brand/brand.md` and `docs/brand/android-res/drawable/ic_nagikura_calligraphy.xml`
- `docs/design/design-system.md`

## Scope

- The Android 12+ system splash (native `windowSplashScreenBackground` and
  `windowSplashScreenAnimatedIcon` attributes) is set up in task 001; this task does not change it.
  It cannot show the calligraphy: the system splash shows only an icon.
- A composable `IntroScreen` showing `ic_nagikura_calligraphy` centred on the theme background, with
  a short fade-in (about 600 ms, skipped when the system "remove animations" setting is on) and the
  app name and tagline under it (strings in English and Persian).
- Show it on the first launch only, then go on to the app; also reachable from Settings, About.
  Store the "seen" flag with the other settings (a plain preference is fine, it holds no financial data).
- Tap anywhere to skip. Never block the user for more than about 1.5 s.
- Contrast: the calligraphy is ivory with a vermilion seal; on light Liquid Glass themes put it on a
  dark scrim or tint it from the theme's text colour. Check every theme.

## Acceptance criteria

- [ ] First launch shows the intro once; later launches go straight to the app.
- [ ] It looks right in every theme, in RTL and LTR, and with animations off.
- [ ] No new library; no network.
- [ ] Every new source file has the SPDX header.

## Tests

- A unit test for the "seen" flag logic.

## Verify

```bash
./gradlew :app:assembleDebug :app:lintDebug testDebugUnitTest
scripts/check-private.sh
```

## Do not touch

- The launcher icon and the `docs/brand/` files (copy resources, do not edit the artwork)
- Other tasks' scope; do not start the next task
- Decisions in `docs/DECISIONS.md`

## Owner check

- Look at the intro on the A54 in two themes.
