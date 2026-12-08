# GEL iDoctor — Lab14A Exynos 850 evidence and handoff (2026-12-08)

## Ground truth
- User has prior **APK 6**, which no longer exhibits the previous crash on the Samsung Galaxy A21s, but pressing Start after the two preparation prompts returns to the application's home screen. Do not equate this with Lab14A passing.
- The historic APK 6 was previously shared with the user; its exact binary/download URL was **not located** in the currently inspected GitHub Actions artifacts. Do not silently substitute the diagnostic build for APK 6.
- Diagnostic branch: `fix/lab14a-startup-diagnostics-20261208`; draft PR #219. Do **not** merge into main or publish to Google Play without real device verification.

## Verified CI build
- GitHub Actions run 48033075044: completed **success**.
- Artifact ID 16155086399, name `lab14a-device-probe-debug-apks`, contains debug app APK and debug androidTest APK. Expiry 2026-12-15 09:49 UTC.
- Compile success is **not** proof of functioning Lab14A on Exynos 850.
- Artifact is a new diagnostic build, **not APK 6**.

## Source-code finding / working hypothesis (not a device diagnosis)
- `ManualTestsActivity.java` Lab14A Start calls `iDoctorEngine.readBatterySnapshotLab()`.
- Startup returns early if `start == null` or `start.chargeNowMah <= 0`.
- `iDoctorEngine.readBatterySnapshot()` tries BatteryManager BATTERY_PROPERTY_CHARGE_COUNTER and subsequently `/sys/class/power_supply/battery/charge_now`; both can be restricted/absent on OEM firmware.
- PR #219 makes these returns user-visible, and logs thrown startup exceptions under `GEL_LAB14A`.
- The androidTest probe logs OEM device identity and raw BatteryManager properties against engine values under `GEL_LAB14A_PROBE`. **This probe does not execute full battery stress Lab14A and must not be reported as a successful Lab14A test.**
- Missing charge counter is a plausible explanation; current evidence cannot establish it as the actual cause on the reported A21s.

## Safe next steps
1. Run instrumented probe on a *verified physical* Exynos 850 handset, ideally user's Galaxy A21s, or confirm actual chipset/model of Galaxy A12/A13 offered by Test Lab. A model name alone is insufficient proof of SoC.
2. Collect `GEL_LAB14A_PROBE`, `GEL_LAB14A`, and instrumentation result + device identifiers.
3. Separately reproduce the full Start flow with APK 6 and with the new diagnostic APK, noting whether UI returns home or shows missing-counter / internal-error alert.
4. Only then choose a guarded compatibility fix. Never substitute percentage or voltage for a true `chargeNowMah` reading, or fake mAh discharge/SoH.
5. Check on actual Android 10, 11, 12 after Exynos verification; Robolectric API 29/30/31 is simulated Android framework, not physical hardware.
6. No cloud device test was launched and no cloud credentials have been established. User has Android phone only; GitHub builds in cloud and optional Cloud Shell require no personal PC. Verify Test Lab authorization and likely charges before launching.

## Release invariant
- Keep `main` unchanged, preserve current Play Closed Testing build, and require actual logs + validation before any release decision.
