# Task 008: Glass surface components

**Milestone:** M1 Foundation  
**Depends on:** [007](007-theme-engine-picker.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Add Kakehashi-shaped glass components for navigation, floating controls, menus and overlays, with fallbacks.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`
- `docs/design/design-system.md` and `docs/design/liquid_glass_color_palette_guide.pdf`

## Scope

- Components: glass top bar, bottom dock/switcher, floating panel, dialog/sheet surface, using Soft Glass and Frosted Glass values from the guide.
- Backdrop blur using one approach (Haze or a manual layer capture); record the choice and license.
- Fallback to opaque palette surface when reduced transparency is on, in battery saver, or when blur is unavailable; a reduced-transparency setting.
- A design gallery screen showing base components (buttons, cards, chips, inputs, icon buttons) and glass components in the current theme.

## Acceptance criteria

- [ ] Glass is used only on navigation, floating controls, menus and overlays.
- [ ] With reduced transparency, surfaces are opaque and text stays readable.
- [ ] Gallery works in light and dark for any theme, in English and Persian.

## Tests

- Unit test for choosing glass vs fallback from settings.
- Compose UI test that the gallery renders in both appearances.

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
