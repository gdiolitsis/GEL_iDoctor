# Signed candidate UI audit #34 (25 December 2026)

Source candidate 8d07d61cb67d807be19e07f93b574cdd77e38ed5; run 51794882634.
Build job passed 816 Android JVM and 49 backend tests, release lint, APK/AAB signature and 16 KB / bundle checks. This is not a main release.

## Actual independent failures

- API 30 Greek, artifact 17854890921: screenshot and XML at 320×640 confirm the initial widget offer has a visible Add Widget action but its Later action is entirely off-screen. The original 152dp button heights are retained as minimums by GelButton; the combined dialog is not scrollable. Repeated Diagnostics-entry failures are not evidence of 29 defective lab implementations.
- API 30 English, artifact 17854202834: Apple-specific flow stops at enter-apple-mode. Actual XML and PNG show a Welcome modal with its title scrolled out and visible mute, hide and OK actions.
- API 36 English, artifact 17853613098: Apple audit requests eight numbered labs. Actual PNG/XML and production code show six. Main's existing Apple Labs source is identical. Official model-specific troubleshooting is intentionally available from the selected-iPhone screen. The audit now checks six labs and actual navigation to the relocated manual / symptom input instead of removing that coverage.

The three artifact ZIPs were independently retrieved and their SHA256 digests verified against GitHub metadata. The XML fixtures are restricted extracts from the disposable emulator captures. They do not prove the revised app working.

## Change and validation

The widget offer now uses a weighted scrollable body and independent wrap-content 56dp-minimum action footer, with bounded dialog height; Add, Later, hide and pin callbacks retain their original semantics. Shared audit recognition is scoped to the identified introductory dialogs; Back cancellation of an old clipped widget is never a successful explicit action. Apple audit checks exact six numbered labs and opens the relocated selected-model official documentation menu and symptom input without visiting external links or sending a report.

Local: 17 Python selector/fixture tests, Lab29 contract, 17 targeted Java JUnit source/behavior contracts, Java 17 syntax check for 334 sources, Bash syntax and git diff check passed. The added widget source test uses Java 8-compatible file APIs (rechecked with javac --release 8 and JUnit), and the new fixtures run in CI. The cloud workspace lacks adb and /dev/kvm; actual signed UI revalidation requires the hosted matrix. No hardware diagnosis, iPhone measurement, Play Console change, production claim or main merge follows merely from these local checks.

## Run #35 follow-up

The new production widget layout is verified: all four emulator legs explicitly clicked Later and dismissed the widget. All four traversed all 29 Android labs, verified Welcome and accessible Settings, and reported no app crash; these are UI observations, not physical hardware measurement. Both API36 localized Apple checks passed all 18 items, including six labs and the relocated official guidance.

Both API30 localized Apple runs stopped at enter-apple-mode. The actual screenshots and XML (artifact IDs 17855938688 and 17856997595, SHA256 4457aa8a43b2b20d60954892c288070112d43a6760ce7e4a3a1ed2c67208f4ad and d8be6178e45e1aed9154dc21faae2df9609589dd956530c64d11ed054f45d08a) show Apple mode already selected, with Return to Android and the bottom Apple information panel visible. The model declaration is higher in the same ScrollView; the old audit searched down only. Bounded bidirectional navigation, top reset after platform recreation, and explicit localized platform recognition are harness-only changes. Both XML extracts are preserved as fixtures. 20 Python selector/fixture tests passed; the actual small-screen Apple flow is still subject to emulator verification against the already signed #35 APK. No production application or dependency files changed.
