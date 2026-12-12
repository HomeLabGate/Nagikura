# Decision log

Newest entries at the bottom. Record each owner decision with its date and reason.
Don't change a recorded decision without the owner's agreement.

## 2026-12-12: Name: Nagikura

The app is named **Nagikura** (凪蔵, read *nagikura*). *Nagi* (凪) is a calm, windless sea and
*kura* (蔵) is the old storehouse where families kept their rice and wealth: "calm storehouse",
money that doesn't stress you out. It was built the same way as Nagisumi (凪墨, "calm sea +
black ink") and shares its 凪, so the two feel like one family. The owner picked it from a
shortlist of names in that style.

## 2026-12-12: Platform and stack

Android first, Kotlin + Jetpack Compose, Gradle Kotlin DSL, with the same toolchain and SDK
levels as Nagisumi (AGP 9.5.1, Kotlin 2.4.21, Gradle 9.9.1, Compose BOM 2026.09.00, minSdk 33,
compileSdk and targetSdk 37, Java 17). Test device: Samsung Galaxy A54.

## 2026-12-12: Local-only, encrypted storage

All data stays on the device, in an encrypted database (Room + SQLCipher), and backups are
encrypted files. No server and no network for the core features.

## 2026-12-12: Currencies

Any currency. Each currency is kept separate, with no conversion; totals are always per currency.

## 2026-12-12: Languages and calendars

Persian and English equally from day one, with RTL support. Both the Jalali (Solar Hijri) and
Gregorian calendars, chosen by a user setting.

## 2026-12-12: Design: Kakehashi as the base

The base design system (layout, typography, components) is **Kakehashi's** design: true-black
canvas, charcoal surfaces, warm off-white ink and accent, rounded cards and pills, thin outline
icons, serif titles, 48 dp touch targets. This is the owner's choice and **replaces an earlier
default** (Nagisumi's ink-and-paper style), which is not used. Details:
[design/design-system.md](design/design-system.md).

## 2026-12-12: Switchable Liquid Glass themes

On top of the Kakehashi base, Nagikura has **switchable themes** built from the owner's
*Liquid Glass Color Palette Guide* (20 palettes, each with a light mode and a true-black OLED dark
mode). It needs a theme model and tokens, a settings picker with live preview, and light/dark
handling as the guide defines (Light, OLED Dark, System). Liquid Glass effects (blur and
translucency) are used selectively, with fallbacks. The guide is copied to
[design/liquid_glass_color_palette_guide.pdf](design/liquid_glass_color_palette_guide.pdf); it
contains no personal or private information.

Proposed, to confirm: the default theme is **Emerald Capital**, the guide's first choice for
finance apps, with OLED Dark as the default appearance, closest to Kakehashi's look.

## 2026-12-12: Bank SMS

The app reads new bank SMS automatically (`RECEIVE_SMS`) and can import old ones once
(`READ_SMS`). Messages are parsed for Iranian banks into a review queue, and the user confirms
each entry before it is saved. The app is sideloaded, not on Google Play. Permission prompts must
be clearly explained inside the app before Android's prompt is shown.

## 2026-12-12: License

GPL-3.0-or-later, with the full GPL text in `LICENSE` and an SPDX header on every source file, as
Nagisumi does.

## 2026-12-12: Features and milestones

The feature set above is planned as eight milestones, M1 Foundation to M8 Backup and privacy; see
[ROADMAP.md](ROADMAP.md).
