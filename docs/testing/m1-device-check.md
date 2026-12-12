# M1 verification handoff

Source tested: `2ffd89c` (milestone draft PR #32).

| Check | Result |
| --- | --- |
| Debug APK and instrumentation APK | Gradle assembly checks passed. |
| JVM tests | Last recorded result: 9 passed, 0 failures; the local rerun reused those results. |
| Android lint | Passed: 0 errors, 18 warnings. |
| Repository privacy check | Passed. |
| Device tests | Not run. The wireless-debugging service was discoverable, but the connection timed out on both attempts. No APK was installed and no device result was collected. |

Tasks 003 and 004 remain unverified on a device. Task 005 depends on 004.
The RTL test `languageOptionsMirrorInPersian` calls Compose `setContent`
twice; it should toggle language state in one composition or use separate
tests. This was found by source inspection, not by a device test.

Once an authorized test device is connected, run
`./gradlew :app:connectedDebugAndroidTest`. Check the RTL chip order,
Persian-digit preview, and encrypted database persistence and rejection
by plain SQLite. Also switch English and Persian in the app and verify
that both the text and layout update. Do not mark either task verified
until the relevant checks pass.
