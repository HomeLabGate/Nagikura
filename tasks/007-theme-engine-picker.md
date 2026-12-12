# Task 007: Theme engine and settings picker

**Milestone:** M1 Foundation  
**Depends on:** [006](006-theme-tokens.md), [004](004-i18n-rtl.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Apply the chosen theme and appearance across the app, and let the user pick them in settings.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`
- `docs/design/design-system.md` and `docs/design/liquid_glass_color_palette_guide.pdf`

## Scope

- `NkTheme(theme, appearance)` providing tokens through a CompositionLocal and a matching Material 3 color scheme.
- Appearance: Light, OLED Dark, System. Theme and appearance stored in DataStore.
- Default (proposed): Emerald Capital, OLED Dark, until the owner confirms.
- Settings screen with appearance choice and preview cards: sample surface, button, text hierarchy, accent swatches, theme name and short description; live preview on selection; clear selected state. Strings in English and Persian, RTL-safe.

## Acceptance criteria

- [ ] Changing theme or appearance updates the whole app immediately and survives restart.
- [ ] System appearance follows the device setting.
- [ ] Dark mode is true black on every screen.

## Tests

- Unit test for resolving System appearance and persisted settings.
- Compose UI test: selecting a theme marks it selected and changes the preview.

## Verify

```bash
./gradlew :app:assembleDebug :app:lintDebug testDebugUnitTest
scripts/check-private.sh
```

## Do not touch

- Other tasks' scope; do not start the next task
- Decisions in `docs/DECISIONS.md` (propose changes in the PR)
- `LICENSE`
- Nagisumi and Kakehashi checkouts (read-only references)

## Owner check

- On the A54, switch theme and appearance in settings and confirm the whole app changes at once
  and survives a restart.
