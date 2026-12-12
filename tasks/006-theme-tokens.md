# Task 006: Theme tokens: Kakehashi base and Liquid Glass palettes

**Milestone:** M1 Foundation  
**Depends on:** [001](001-gradle-skeleton.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Define the design tokens: Kakehashi's shapes, spacing and type, and all 20 Liquid Glass palettes with light and OLED dark values.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`
- `docs/design/design-system.md` and `docs/design/liquid_glass_color_palette_guide.pdf`

## Scope

- `:core:design` module (or a design package in `:app` if simpler; say which).
- Kakehashi base tokens from `docs/design/design-system.md`: radii, spacing, 48 dp targets, type scale, and its dark colors as the reference.
- A `NkThemeTokens` schema: background, surface, surface-secondary, glass-fill, glass-fill-strong, glass-border, primary, secondary, accent, highlight, text-primary, text-secondary, text-muted, divider, success, warning, danger, information, disabled, focus-ring.
- All 20 palettes from `docs/design/liquid_glass_color_palette_guide.pdf`, light and dark, copied from the PDF.
- Semantic colors from the guide, identical across themes. Typography with a Persian-capable OFL font (record the choice; include its license).

## Acceptance criteria

- [ ] Every palette has complete light and dark tokens; dark background is `#000000`.
- [ ] Token values match the PDF.

## Tests

- Unit test: 20 palettes, no missing tokens, dark backgrounds are black, semantic colors identical across themes.
- Contrast test: text-primary on background at least 4.5:1 for each palette and mode; list any failures in the PR.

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
