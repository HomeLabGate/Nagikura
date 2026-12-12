# Vision

## The name

Nagikura (凪蔵, read *nagikura*) joins *nagi* (凪, a calm, windless sea) and *kura* (蔵, the old
storehouse where families kept their rice and wealth): a calm storehouse for your money.
It is a sibling of Nagisumi (凪墨, "calm sea + black ink") and shares its 凪.

## The idea

Nagikura is a personal finance app for Android that helps you manage money calmly, without stress.
It keeps your data on your phone, speaks your language and calendar, and handles any currency
without mixing them up.

## Features (owner decisions, 2026-12-12)

- **Accounts** of three kinds: cash, bank card and wallet, each in any currency.
- **Categories** with default sets in Persian and English, editable by the user.
- **Transactions**: income, expense and transfer, with a list, search and filters.
- **Budgets**: monthly limits per category, per currency, with progress and warnings.
- **Recurring bills and subscriptions** with reminders, and **savings goals**.
- **Debts, loans and installments**, and **splitting costs with friends** (local contacts only,
  showing who owes whom).
- **Reports and charts** by month, category and account, per currency.
- **Bank SMS**: new bank SMS are read automatically and old ones can be imported once, parsed for
  Iranian banks into a review queue, where the user confirms each entry before it is saved.
- **Backup and privacy**: encrypted backup and restore, CSV export, and an app lock
  (biometric or PIN).

The milestones are in [ROADMAP.md](ROADMAP.md).

## Principles

- **Local only.** Data stays on the device in an encrypted database (Room + SQLCipher), and
  backups are encrypted files. No server, no account of ours, and no network for the core features.
- **Any currency, kept separate.** No conversion between currencies; every total is per currency.
- **Persian and English, equally, from day one**, with full RTL support. Dates in the Jalali
  (Solar Hijri) or Gregorian calendar, chosen by the user.
- **Confirm before saving.** Anything read from bank SMS waits in a review queue.
- **Clear permissions.** The app explains each SMS or contacts permission before asking, and works
  without it. It is sideloaded, not published on Google Play.
- **Calm design.** Kakehashi's design is the base (layout, typography, components), with
  switchable Liquid Glass color themes from the owner's palette guide. See
  [design/design-system.md](design/design-system.md).

## Platform

Android first: Kotlin, Jetpack Compose, Gradle Kotlin DSL, matching Nagisumi's stack and SDK
levels. Test device: Samsung Galaxy A54.
