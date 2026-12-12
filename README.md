<p align="center"><img src="docs/brand/header.jpg" alt="Nagikura 凪蔵, brush calligraphy" width="720"></p>

# Nagikura

> **Name.** Nagikura (凪蔵, read *nagikura*) joins the Japanese *nagi* (凪, a calm, windless sea)
> and *kura* (蔵, the old storehouse where families kept their rice and wealth): a calm storehouse
> for your money. It is a sibling of Nagisumi (凪墨, "calm sea + black ink"), the owner's Android
> launcher, and shares its 凪.

**Nagikura is a personal finance app for Android: money that doesn't stress you out.**

It is local-first: your data stays on your phone, in an encrypted database. It supports any
currency, with each currency kept separate, and speaks Persian and English equally, with both the
Jalali and Gregorian calendars.

## Status

**Planning done, ready to build.** The owner's decisions are in [docs/DECISIONS.md](docs/DECISIONS.md)
and the milestones M1 to M8 are in [docs/ROADMAP.md](docs/ROADMAP.md), with one task file per task
in [tasks/](tasks/README.md). No code yet; M1 starts with the Gradle skeleton.

## Documents

| File | What it covers |
| --- | --- |
| [AGENTS.md](AGENTS.md) | Rulebook for coding agents and contributors |
| [docs/VISION.md](docs/VISION.md) | What Nagikura is, its features and principles |
| [docs/ROADMAP.md](docs/ROADMAP.md) | Milestones M1 to M8 and their tasks |
| [docs/DECISIONS.md](docs/DECISIONS.md) | Decision log |
| [docs/brand/brand.md](docs/brand/brand.md) | Logo, app icon and calligraphy, with Android resources |
| [docs/design/design-system.md](docs/design/design-system.md) | Kakehashi base design, Liquid Glass themes, Compose porting notes |
| [docs/design/liquid_glass_color_palette_guide.pdf](docs/design/liquid_glass_color_palette_guide.pdf) | The owner's Liquid Glass color palette guide (theme source) |
| [tasks/README.md](tasks/README.md) | How task files work |
| [tasks/PROGRESS.md](tasks/PROGRESS.md) | Task checklist (the coding agent's state) |
| [docs/KICKOFF_PROMPT.md](docs/KICKOFF_PROMPT.md) | Setup and prompt for Kimi in fcc-claude |

## Build

No code yet. After task 001, build with `./gradlew :app:assembleDebug` (JDK 17, Android SDK
platform 37). See [AGENTS.md](AGENTS.md) section 3.

## License

GPL-3.0-or-later ([LICENSE](LICENSE)). Copyright (C) 2026 Pourya FA.

- **The name is not.** "Nagikura" (凪蔵), its logo, app icon and calligraphy belong to the owner. A fork
  must use its own name and branding, must not look official, and must credit this project with a link.
  See [docs/brand/brand.md](docs/brand/brand.md).
