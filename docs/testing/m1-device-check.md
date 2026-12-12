# M1 verification handoff

Source tested: `2ffd89c` (milestone draft PR #32).

- Laptop: debug app and instrumentation APK built; 9 JVM tests passed; lint
  passed with 0 errors and 18 warnings; privacy check passed.
- USB device check (Galaxy A54, Android API 37): both debug APKs installed
  successfully and the app's Language screen opened. Live language switching
  was not verified; the original selection could not be confirmed.
- Device instrumentation: **3 tests ran, 3 failed**.

| Task | Test | Observed failure |
| --- | --- | --- |
| 003 | `encryptedDatabasePersistsAndRejectsPlainSQLiteAccess` | `UnsatisfiedLinkError` for SQLCipher's `SQLiteConnection.nativeOpen`. The APK contains the arm64 library, but the source has no explicit SQLCipher native-library load. Verify initialization before the first database open. |
| 004 | `persianDigitPreviewIsRendered` and `languageOptionsMirrorInPersian` | Both stopped in Espresso's idle check with `NoSuchMethodException: InputManager.getInstance`, before their UI assertions. The test APK resolves `espresso-core:3.5.0`. Investigate compatibility with API 37. |

Separately, source inspection shows that `languageOptionsMirrorInPersian`
calls Compose `setContent` twice. Use one composition with mutable language
state, or separate tests. The Espresso failure preceded this check.

After fixing the blockers, rerun `./gradlew :app:connectedDebugAndroidTest`
on an authorized device and manually verify that switching between English
and Persian updates both the text and layout. Keep tasks 003 and 004
unverified until their checks pass. Task 005 depends on 004.
