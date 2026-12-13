# Design system

Nagikura's design has two layers, both chosen by the owner on 2026-12-12
(see [../DECISIONS.md](../DECISIONS.md)):

1. **Base: Kakehashi's design** for layout, typography, shapes, icons and components.
2. **Color: switchable Liquid Glass themes** from the owner's
   [Liquid Glass Color Palette Guide](liquid_glass_color_palette_guide.pdf) (22 pages, copied here;
   it has no personal or private information).

Nagisumi's ink-and-paper style is **not** used.

## 1. Base design: Kakehashi

Kakehashi (PouryaFA81/kakehashi) is an Android app written with **platform views** (Java/Kotlin
`View`s), not Compose. Its design lives in code, mainly `app/src/main/java/cloud/codex/gateway/ui/Ui.kt`
(tokens and component helpers) and `MainActivity.kt` (layout), plus `res/values/styles.xml` and
the vector icons in `res/drawable/`. Its `docs/CHAT_REDESIGN.md` describes the look in short:
a true-black canvas, charcoal surfaces, quiet chrome, and a pill-shaped bottom dock.

Kakehashi is read-only for Nagikura agents. Don't copy its code into this repo; port the values
and patterns into Compose tokens and components.

### Color tokens (Kakehashi `Ui.kt`)

| Token | Value | Use in Kakehashi |
| --- | --- | --- |
| background | `#000000` | Window and canvas (true black) |
| surface | `#0B0B0C` | Cards, icon buttons, tab track |
| surfaceHigh | `#1D1C1D` | Inputs, chips, composer, reply bubbles |
| outgoing | `#3A251F` | Warm dark bubble (user messages) |
| ink | `#F2F0EB` | Primary text and icons |
| muted | `#9A9A9E` | Secondary text, unselected tabs |
| faint | `#89898E` | Hints |
| accent | `#E8E1D4` | Primary button fill (warm off-white) |
| onAccent | `#000000` | Text on the accent |
| teal | `#2DD4BF` | Semantic only: active / live state |
| danger | `#FF453A` | Errors |
| line | `#26262A` | 1 dp hairline borders |

With themes (section 2), these Kakehashi values become the **default dark appearance**, and theme
tokens replace the color roles. Shapes, spacing, type and component structure stay Kakehashi's.

### Typography

- Body and controls: system **sans-serif**. Titles and headings: system **serif**
  (`Typeface.create("serif", NORMAL)`), for example the app title at 23 sp and a screen title at 28 sp.
- Sizes seen in Kakehashi: 28 sp screen title, 23 sp app title, 21 sp glyph buttons, 16 sp body and
  inputs, 14 sp secondary and buttons, 12 sp captions and chips, 11 sp bold bubble labels.
- Line spacing 1.2x. Buttons are not all caps.
- **Persian:** the system serif has no good Persian face. Use a bundled OFL font with Persian
  support for both languages (Nagisumi bundles **Vazirmatn**, OFL; Inter or another OFL sans is an
  option for Latin). Keep the serif-for-titles idea only where the font supports Persian, or use
  one Persian-capable family for both. Record the choice in the theme-tokens task.

### Shapes, spacing and touch

- Corner radii: tool cards 14 dp, inputs 14 dp, buttons 16 dp, cards 20 dp, bubbles 21 dp,
  composer and icon buttons 24 dp, selected tabs 27 dp, switcher track 32 dp, chips pill (999).
- 1 dp hairline borders in `line`; ripples at low alpha (black 14% on accent, white 15% otherwise).
- Touch targets at least **48 x 48 dp**.
- Screen padding 18 dp horizontal, 10 dp vertical; content insets for system bars, cutouts and the
  keyboard.
- Components: rounded cards, pill chips (active chip: teal text and teal border, bold), pill
  inputs, primary (accent) and secondary (surfaceHigh with line border) buttons, round icon
  buttons, a pill bottom switcher/dock, a full-height side drawer (about 87% width, max 350 dp),
  bubbles/cards with small bold labels.

### Porting Kakehashi to Compose

| Kakehashi (views) | Compose |
| --- | --- |
| `Ui.background`, `Ui.surface`, ... color constants | `NkColors` data class / `CompositionLocal`, fed by the active theme |
| `Ui.dp(context, n)` | `n.dp` |
| `GradientDrawable` rounded rect + 1 dp stroke | `RoundedCornerShape(n.dp)` + `Modifier.border(1.dp, line, shape)` |
| `RippleDrawable` | Material 3 `ripple()` indication with matching alpha |
| `LinearLayout` column / row | `Column` / `Row` |
| `TextView` with size, color, bold | `Text` with `NkType` styles |
| `Button`, `ImageButton` | `NkButton`, `NkIconButton` (48 dp minimum) |
| `EditText` with rounded background | `NkTextField` |
| `Ui.card` | `NkCard` |
| `Ui.chip` | `NkChip` |
| `Ui.applyInsets` | `Modifier.systemBarsPadding()` / `imePadding()` / `safeDrawingPadding()` |
| Vector drawables, 24 dp, 1.7 stroke, round caps | Same vectors, tinted with the theme ink |

Use `start`/`end` instead of `left`/`right` everywhere so RTL works.

## 2. Switchable themes: Liquid Glass palettes

The guide defines 20 palettes. Each has six core tokens in **light** and **true-black OLED dark**:

| # | Palette | Category |
| --- | --- | --- |
| 01 | Scholar Blue | Education |
| 02 | Botanical Classroom | Education |
| 03 | **Emerald Capital** | Finance (guide's first choice for finance) |
| 04 | **Obsidian Wealth** | Finance (guide's alternative for finance) |
| 05 | Sage Therapy | Health |
| 06 | Arctic Wellness | Health |
| 07 | Focus Lavender | Productivity |
| 08 | Midnight Productivity | Productivity |
| 09 | Neural Spectrum | AI |
| 10 | Cyber Aurora | Developer tools |
| 11 | Electric Bloom | Creative |
| 12 | Modern Atelier | Shopping |
| 13 | Coastal Escape | Travel |
| 14 | Social Orchid | Social |
| 15 | Neon Cinema | Entertainment |
| 16 | Kinetic Lime | Fitness |
| 17 | Forest Canopy | Sustainability |
| 18 | Saffron Kitchen | Food |
| 19 | Champagne Noir | Luxury |
| 20 | Candy Universe | Children |

The guide suggests a shared engine with all palettes and a curated subset per app. For Nagikura,
offer all 20 unless the owner picks a subset. Proposed default: Emerald Capital, OLED Dark.

### Palette values

Per palette: Background, Surface, Primary, Secondary, Accent, Highlight (light and dark).
Dark Background is always `#000000`; dark Surface is `#0A0A0A`, `#090909` or `#080808`.
Example, Emerald Capital: light Background `#F0F7F3`, Surface `#FFFFFF`, Primary `#087F5B`,
Secondary `#0F766E`, Accent `#D6A84F`, Highlight `#D8F1E3`; dark Background `#000000`,
Surface `#0A0A0A`, Primary `#48D6A0`, Secondary `#5CE1D1`, Accent `#F4C76A`, Highlight `#102B20`.
Copy every value from the PDF; don't retype from memory.

### Shared material tokens (guide section 1; alpha is the last two hex digits)

| Token | Light | Dark OLED |
| --- | --- | --- |
| Background | `#F7F8FC` (palette Background wins) | `#000000` |
| Secondary background | `#EFF1F7` | `#000000` |
| Glass fill | `#FFFFFF99` | `#FFFFFF0D` |
| Glass fill strong | `#FFFFFFD9` | `#FFFFFF17` |
| Glass border | `#FFFFFFCC` | `#FFFFFF24` |
| Main text | `#191C27` | `#F5F5F7` |
| Secondary text | `#656B78` | `#A1A1AA` |
| Muted text | `#858B99` | `#71717A` |
| Divider | `#E4E7EF` | `#252525` |

The guide's CSS example adds `surface-secondary` (`#E9EDFA` light, `#101010` dark for Scholar
Blue) and uses glass fills of white 60% / 85% / 80% border in light and 5% / 9% / 14% in dark.

### Semantic colors (same in every theme)

| Meaning | Light | Dark OLED |
| --- | --- | --- |
| Success | `#15803D` | `#4ADE80` |
| Warning | `#B45309` | `#FBBF24` |
| Error / danger | `#BE123C` | `#FB7185` |
| Information | `#1D4ED8` | `#60A5FA` |
| Disabled | `#A1A1AA` | `#52525B` |
| Focus ring | `#6366F1` | `#A5B4FC` |

For money, income/positive and expense/negative use green and red consistently, **always with a
sign, label or icon**, never color alone. Theme accents never override status meaning.

### Token schema

Every theme x appearance provides: background, surface, surface-secondary, glass-fill,
glass-fill-strong, glass-border, primary, secondary, accent, highlight, text-primary,
text-secondary, text-muted, divider, success, warning, danger, information, disabled, focus-ring.
Component styling stays separate from theme values.

### Appearance modes

**Light**, **OLED Dark** and **System** (follows the device). Dark mode is true black `#000000`
on every screen, including scroll areas, navigation and full-screen views.

### Theme picker (guide section 7)

Settings shows preview cards, not just color dots: a small app surface with a sample button, text
hierarchy and accent swatches, in the selected appearance. Show the theme name and a short
description, mark the selection clearly, and apply changes immediately as a live preview.

### Accessibility checklist (guide)

- Normal text contrast at least 4.5:1, large text at least 3:1 (WCAG 2.2 SC 1.4.3).
- Measure contrast on the rendered glass surface, not only the nominal background.
- Offer a reduced-transparency / opaque-surface option.
- Never rely on color alone.
- Check focus, disabled, selected and destructive states.

## 3. Liquid Glass in Compose

Materials from the guide: **Soft Glass** (default; navigation, toolbars, floating panels; white
60-75% light, white 6-9% dark; blur 20-30 px), **Frosted Glass** (dialogs, menus, sheets; stronger
milky light, restrained black-tinted dark; blur 30-45 px). Iridescent and OLED Neon glass are not
planned for Nagikura. Use glass only for navigation, floating controls, menus and overlays, not
for every content card.

Android limits (minSdk 33):

- `Modifier.blur()` and `RenderEffect` exist from API 31, so they work on every supported device,
  but `Modifier.blur()` blurs the composable's **own** content, not what is behind it.
- **Backdrop blur** (blurring what is behind a surface) needs the content behind to be drawn into
  a layer and blurred. Options: the **Haze** library (Apache-2.0, used by Nagisumi v2), or a
  manual `graphicsLayer` capture. Pick one in the glass task and record it; list it in
  `THIRD_PARTY_NOTICES.md`.
- Fallbacks: when the user turns on reduced transparency, when battery saver is on, or if blur
  misbehaves on a device, draw the opaque palette Surface (or a stronger, non-blurred glass fill)
  with the same border and shape. Glass must never be required for readability.
- Saturation boost (`saturate(180%)` in the guide's CSS) can be done with a `ColorMatrix`
  color filter on the blurred layer; optional.
- Keep blur radii modest on the A54 and check scrolling stays smooth.

### Everyday navigation

- **Home** puts balances and the next action first. A new user can go straight to
  Accounts, and users with an active account can add a transaction immediately.
- **Activity** is the dated journal. Search stays visible and optional filters
  fold away without clearing the selection. The list composes visible rows only.
- **Plan** switches among budgets, recurring bills, and savings goals.
- **Reports** is a first-level tab. The currency menu does not mix currencies.
- **More** groups accounts, debts, splits, bank SMS, and settings. Settings are
  split into preferences, appearance, privacy/data, and about.
- Keep actions inside Android's safe drawing area. System notification banners
  and their visibility are still controlled by Android.
- On a cold start the original README calligraphy writes itself, then stamps the seal.
  Tap to skip, or replay from About. With system animations off, the ink is already drawn.

The dock keeps touch targets fixed while the fully rounded active pill slides and the selected icon
briefly tips and settles. It follows Android's animation scale. Popups match the width
of their controls. More is one scrolling list: tap a row to unfold or collapse its
controls. Appearance and Themes have separate rows, with palette previews in the same list.

The default Emerald Capital light mode uses a warm cream canvas and milk-toned cards.
Dark-mode financial gains and losses use pure green and red; light mode uses deeper
shades of those same hues for amount and chart contrast. Signs and labels remain visible.

## Everyday money

Quiet by default. Character where it counts. Use the existing Nagikura glass,
OLED and warm light tokens. Start loans with action labels people use in
conversation. Keep installment settings optional and show outstanding amounts
with words as well as color. Show one currency at a time in reports; never
merge rial with toman or present a cash review as a tax calculation.
