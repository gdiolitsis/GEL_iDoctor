# LAB 14A — Physical Samsung Test Lab evidence, 2026-12-08

Source: user-provided Firebase Test Lab instrumentation test log excerpts from matrix `matrix-h3adajzjqazoa` (8 Dec 2026). These are actual physical-device logs. Do not equate passing this probe with stress test success.

## Physical Galaxy A12 — Android 12

- Test outcome: Passed; 1/1 test case, runtime 6s.
- `MANUFACTURER=samsung MODEL=SM-A125F DEVICE=a12 API=31 HARDWARE=mt6765`.
- `level=100/100 temp_tenths_C=187 plugged=2`.
- `counter_uAh=5000000 current_uA=-7 capacity_pct=100`.
- Engine: `chargeNowMah=5000 source=BATTERY_MANAGER telemetryStatus=AVAILABLE mode=FULL_ACCESS currentMa=-0.007`.
- Second engine snapshot: 5000mAh.
- **Not Exynos 850**; physical MediaTek variant.

## Physical Galaxy A13 — Android 14

- Test outcome: Passed; 1/1 test case, runtime 7s.
- `MANUFACTURER=samsung MODEL=SM-A135U DEVICE=a13 API=34 HARDWARE=exynos850`.
- `level=100/100 temp_tenths_C=256 plugged=2`.
- `counter_uAh=4577000 current_uA=-10 capacity_pct=100`.
- Engine: `chargeNowMah=4577 source=BATTERY_MANAGER telemetryStatus=AVAILABLE mode=FULL_ACCESS currentMa=-0.01`.
- Second engine snapshot: 4577mAh.
- Physical Exynos 850 confirmed. Counter reads succeed **on this model/OS**, which does not establish support on A21s/older Samsung firmware.

## Why these runs are not full LAB 14A acceptance

- Both had `level=100` and `plugged=2` (AC power). `showLab14ConditionCheck` permits continuation only with 30%-90% battery and not charging.
- Physical lab stress would require a properly conditioned device; bypassing these guards merely to force a test would invalidate acceptance.
- Probe reads BatteryManager and engine snapshot; it does not navigate two warning dialogs or start CPU/GPU/memory stress.
- Existing issue as reported by user's Galaxy A21s: tapping Start after both dialogs returns to app home. Still unverified root cause.

## Independently identified source bug fixed in same branch

- In `showLab14PreTestAdvisory` (second warning dialog), `float cpu = readCpuTempSafe()` auto-unboxed nullable `Float`.
- Null would throw NPE on clicking Continue if CPU thermal sensor is inaccessible. Fixed to explicit nullable handling (null -> NaN) while preserving temperature gate for real readings.
- Regression source contract added to `Lab14AStartupFailureContractTest`.
- This plausible failure is **not confirmed as the actual A21s failure**, and the existing diagnostic stress-free test did not invoke this popup.
- Candidate debug APK build GitHub Actions `48042688237` passed (artifact ID `16159581779`). Separate startup regression job `48042688314` was running at last check.

## Acceptance prerequisites

1. Confirm regression compilation and unit contract green.
2. On appropriately conditioned *physical* handset, run full LAB 14A UI start and verify actual stress measurements/results.
3. Prefer affected Galaxy A21s; compare with physical Exynos 850 model already identified.
4. Capture stack traces or on-device UI outcome; do not infer fix from passing probe.
5. Keep main and Google Play release untouched until verified.

## Second-stage physical UI check (added later 2026-12-08)

- New instrumentation class: `com.gel.cleaner.Lab14AAdvisoryPhysicalGateTest`.
- Starts actual `ManualTestsActivity`, invokes its real second advisory popup, and uses UI Automator to click the real **Continue anyway** button.
- On devices whose physical battery is outside 30-90% or charging, asserts that the continuation callback is *not* invoked and the Activity remains open. Logs `GEL_LAB14A_ADVISORY_QA`.
- On devices already within 30-90% and unplugged, intentionally skips this rejection-path test rather than triggering stress unexpectedly. Such a skip is **not proof** of full Lab14A.
- This test does not bypass safeguards, start full stress, or solve the original A21s issue; it independently validates the safe rejection behavior of the second popup.
- AndroidX UI Automator dependency was added to `app/build.gradle`. Verify instrumentation compilation and then run *only this test class* on the physical Galaxy A13 before making any claim.
- The standalone device probe class and this new UI class must be run separately using `--test-targets='class com.gel.cleaner.Lab14AAdvisoryPhysicalGateTest'` to avoid false assumptions that the previous passed 1/1 test includes the popup.

## Physical second-popup UI test — CONFIRMED PASSED

Source: user-provided Firebase Test Lab UI logs, matrix `matrix-2w7qgbwqb31vj`, 2026-12-08 13:21 local (console label), physical Galaxy A13 API 34.

- Test class: `com.gel.cleaner.Lab14AAdvisoryPhysicalGateTest`.
- Firebase result: **Passed**, runtime 14 seconds.
- Exact log: `GEL_LAB14A_ADVISORY_QA: DEVICE=SM-A135U HARDWARE=exynos850 API=34 percent=100 plugged=2`.
- Exact log: `GEL_LAB14A_ADVISORY_QA: INVALID_CONDITIONS_REJECTED=true`.
- Interpretation: the **actual advisory Continue-button rejection path** completed, did not invoke stress callback in these invalid conditions, and test activity did not report finishing.
- These results establish a working safety-gate path on physical Exynos 850 with AC-powered, fully charged battery. They do **not** show valid-condition passage, full stress start, any stress measurements, or fix confirmation on the user's A21s.
- No need to repeat the previously passed hardware probe or advisory safety test for this finding.

## Stage 3 — Requested startup-only stress smoke test (2026-12-08)

Goal explicitly narrowed by owner: determine whether the real Lab14A stress **starts and displays its progress UI** or returns to the application home screen. Do not collect a battery health verdict.

- New test: `com.gel.cleaner.Lab14AStartupOnlyPhysicalTest` invokes the actual `lab14BatteryHealthStressTest_REAL` method on an actual physical device, observes `lab14Running` and visible `lab14Dialog` after ~1.2 seconds, then stops the stress workers and cleans up in `finally`.
- Test-only opt-in `gel.qa.lab14a.startup_only` allows bypass of the *charging check only* if `BuildConfig.DEBUG` is true. Release builds cannot activate it. The test deliberately invokes the true stress startup directly rather than pretending that a 100%/AC-powered Test Lab phone can pass the two production preparatory dialogs.
- This test does **not** validate the two dialogs (the previous stage already covered the second dialog's rejection path), the 30-90%/unplugged production entry, full-length discharge, or SoH outcomes.
- The observed real charge-counter guard remains in effect. If a hardware counter is unavailable, the test should fail, not synthesize measurements.
- Expected specific success signal: `GEL_LAB14A_START_QA: STARTUP_SMOKE_PASS=true (NO battery verdict)`. Errors and the `GEL_LAB14A` trace must be analyzed if it fails.
- No Google test executed at the time this note was authored. Run only after Android compile and both APK outputs succeed, using `--test-targets='class com.gel.cleaner.Lab14AStartupOnlyPhysicalTest'` on physical `model=a13,version=34`.
- The full user-reported A21s defect remains an independent acceptance gate.

## Stage 3 — actual startup physical test (failed due to TEST BUG, not diagnosed production startup)
- User-supplied Firebase Test Lab result `matrix-3q3gbu0996xi2` (Galaxy A13, API34), 2026-12-08 14:50 local: **Failed**, test `actualStressStartupShowsRunningDialogAndDoesNotReturnHome`.
- Exact failure: `ClassCastException: androidx.appcompat.app.AlertDialog cannot be cast to android.app.AlertDialog`, line 77 of `Lab14AStartupOnlyPhysicalTest.java`. Instrumentation test incorrectly imported `android.app.AlertDialog` while the actual `ManualTestsActivity.lab14Dialog` is declared `androidx.appcompat.app.AlertDialog`.
- Conclusion: the test failed while *observing* startup, so verdict on actual stress progress UI / home navigation is **inconclusive**. Do not label production Lab14A as failing or passing based on this test.
- Fixed in QA branch, commit `d3f48df51af55de5f7653e8bcec04defcbd349fa`, by using the correct AppCompat type in the instrumentation test. The actual Lab14A code was not changed in this fix.
- Must rebuild the latest debug + androidTest APK pair and rerun **only** the startup-only class on the physical a13. Never reuse artifact `16164822617` / run `48055709392` for the retest because that pair contains the old broken test.

## Stage 4 — physical startup-only stress smoke test PASSED (2026-12-08)

**Confirmed by user's actual Firebase Test Lab UI logs** (not inferred from a compile or mocked test):
- Matrix: `matrix-19yi9wyh75lq8`; instrumentation on Galaxy A13 `SM-A135U`, `HARDWARE=exynos850`, API 34; displayed test time 8 Dec 2026 15:23 local; Firebase **Passed**; runtime 19s.
- `GEL_LAB14A_START_QA: START_TEST model=SM-A135U hardware=exynos850 androidApi=34`
- `GEL_LAB14A_START_QA: STARTUP_OBSERVATION running=true progressDialogVisible=true activityFinishing=false`
- `GEL_LAB14A_START_QA: STARTUP_SMOKE_PASS=true (NO battery verdict)`
- `GEL_LAB14A_START_QA: CLEANUP_COMPLETE`

**Narrow, evidence-supported conclusion:** The real Lab14A stress startup entry method launched on this physical Exynos 850 Galaxy A13, its running state was true, progress dialog visible, Activity not finishing at the observation point, and cleanup succeeded. The instrumentation deliberately bypasses the entry dialogs by invoking `lab14BatteryHealthStressTest_REAL()` and temporarily bypasses the charging guard for a **debug-only** Test Lab device. It is not proof of full-duration stress, battery discharge/SoH accuracy, a complete user-tapped dialog workflow, or any result on the Galaxy A21s. In particular, do not claim the A21s return-to-home issue is fixed. Keep main, Play and APK6 unchanged.

**Prior failed matrix** `matrix-3q3gbu0996xi2` was an instrumentation test bug (wrong AlertDialog class) corrected before the successful rerun. The passing run used corrected debug/APK pair from GitHub Actions `48067252117` artifact `16169742934`.
