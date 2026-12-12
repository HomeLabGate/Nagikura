# Task 001: Gradle skeleton and app shell

**Milestone:** M1 Foundation  
**Depends on:** none  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Create the Android project so an empty Nagikura app builds and starts on the A54.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Root `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, version catalog `gradle/libs.versions.toml`, and the Gradle wrapper, using Nagisumi's versions (AGP 9.5.1, Kotlin 2.4.21, Gradle 9.9.1, Compose BOM 2026.09.00). Copy the wrapper files from Nagisumi (GPL-3.0-or-later).
- Module `:app`: namespace and application id `app.nagikura`, minSdk 33, compileSdk 37, targetSdk 37, Java 17, Compose enabled, debug suffix `.debug`.
- `MainActivity` showing the app name on a black background; `AndroidManifest.xml` with `android:allowBackup="false"` and no INTERNET permission.
- Add Android/Gradle entries to `.gitignore` (`local.properties`, `.kotlin/`, `*.apk`, `*.aab`, keystores) and SPDX headers.
- Add a placeholder `THIRD_PARTY_NOTICES.md`.

## Acceptance criteria

- [ ] `./gradlew :app:assembleDebug` succeeds.
- [ ] The debug APK installs and opens on the A54 (owner or reviewer check).
- [ ] The merged manifest has no INTERNET permission.
- [ ] Every new source file has the SPDX header.

## Tests

- One trivial JVM unit test so `./gradlew testDebugUnitTest` runs.
- `./gradlew lintDebug` passes.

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

## Notes

- Do not add libraries that later tasks will add (Room, SQLCipher) unless needed to build.

## Owner check

- Install the debug APK on the A54 and open it (the owner or reviewer does this; agents may do it
  only if the phone is connected, and must not change the HOME app).
