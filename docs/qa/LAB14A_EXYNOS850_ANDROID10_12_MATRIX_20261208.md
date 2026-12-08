# Lab 14A — Exynos 850 first, Android 10–12 second (8 Dec 2026)

Status: **test plan only; no physical/device-cloud executions claimed**. PR #219 is a diagnostic candidate. Do not merge or publish until real acceptance evidence.

## Phase 1 — Exynos 850 physical-device validation

| Priority | Model | Platform reference | Availability confirmed | Execution |
|---|---|---|---|---|
| 1 | Galaxy A13 4G (verify SM-A135 and Exynos 850 at runtime) | Google Developer Device Platform `a13-34` (API 34) | Catalog listing, not booked | Not run |
| 2 | Galaxy A04s (verify SM-A047 and Exynos 850 at runtime) | Google Developer Device Platform `a04s-34` (API 34) | Catalog listing, not booked | Not run |
| 3 | Galaxy A21s SM-A217, Exynos 850 | Ilias physical device | User-provided device; remote access not established | Not run |

IMPORTANT: Listed A13 / A04s use Android API 34, so these runs **cannot** stand in for Android 10/11/12 coverage. Galaxy A21 (without 's') is NOT the Galaxy A21s. A device-catalog listing is not proof that the hardware instance/SoC is available to this session.

For each real-device run:
- Record Build.MANUFACTURER / MODEL / DEVICE, Android SDK_INT, SoC identification, build fingerprint, battery level, temperature, plug status.
- Check BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER raw reading (µAh) and whether it is valid; compare with safe `charge_now` availability when permitted. Do **not** substitute battery percentage for a charge-counter delta.
- Go through both pre-start prompts, press Start, record timestamp and result. Confirm either running UI with actual samples or an explicit failure dialog (not return to home).
- Capture `GEL_LAB14A` exception stack trace, ActivityManager crash logs, tombstone/ANR if present; never upload customer data.
- If measurement unsupported: mark test `UNSUPPORTED_MEASUREMENT`, not PASS, not battery FAIL. Ensure no successful/stale Lab14A result is saved.
- If supported: validate sampled monotonicity, source/unit consistency, measured drain, cleanup after completion/cancel/retry, and Lab17/27 report impacts.
- Reproduce at least 3 starts per model, record outcomes separately.

## Phase 2 — Android versions (after phase 1)

- Android 10 / API 29: clean emulator and available physical device if possible.
- Android 11 / API 30: clean emulator and available physical device if possible.
- Android 12 / API 31: clean emulator and physical Galaxy A21s when its OS version matches.

For each API, exercise:
1. Valid realistic battery counter samples (instrumented/fake sensor adapter test only, never label as actual hardware reading).
2. Missing counter (`Long.MIN_VALUE`, `-1`, zero), null snapshot and exceptions.
3. Two advisory prompts and launch navigation; back/cancel/restart.
4. UI thread responsiveness and system log capture.
5. Result state must be unknown/unsupported when evidence absent; never green success with guessed data.

## Acceptance and release gates

1. Gradle compilation and focused JUnit contract tests actually pass (attach logs).
2. Phase 1 real-device evidence, with model/SoC verified and captured logs.
3. Phase 2 API 29/30/31 emulator evidence; distinguish synthetic inputs from physical measurements.
4. On Ilias Galaxy A21s, Lab14A either performs real measurements successfully or clearly identifies a hardware/OS limitation, without silently returning home.
5. No merge to `main`, no APK/AAB or Play upload until checks and owner authorization.

## Official catalogs
- https://docs.cloud.google.com/developer-device-platform/device-catalog
- https://firebase.google.com/docs/test-lab/android/available-testing-devices
