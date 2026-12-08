# Lab14A Exynos 850 — cloud instrumentation execution plan

Prepared 2026-12-08. **Not executed.** Run commands only after confirming GCP project, device variant, billing, and authorization.

## Inputs already built

- GitHub Actions run 48033075044 (success)
- Artifact: `lab14a-device-probe-debug-apks`, ID 16155086399, expires 2026-12-15 09:49 UTC
- Contains debug target APK from `app/build/outputs/apk/debug/*.apk` and androidTest APK from `app/build/outputs/apk/androidTest/debug/*.apk`.
- Test class: `com.gel.cleaner.Lab14ADeviceBatteryProbeTest`
- Android app package: `com.gel.iDoctor`

## Read-only discovery — Cloud Shell or authenticated Google Cloud environment

Use the Google Cloud project **actually linked to the GEL iDoctor Firebase project**. Verify the exact project ID; do not guess.

```bash
gcloud config list --format='text(core.project,core.account)'
gcloud firebase test android models list
gcloud firebase test android versions list
```

Look for physical Samsung 4G Galaxy A13 (Exynos 850 on relevant SKU) or A12 Nacho SM-A127F; **catalog labels alone are insufficient to establish the chipset**. Exynos 850 verification must come from device identifiers / reliable variant evidence. Note whether Android 10, 11, 12 are actually offered for the selected hardware.

## Guarded test command template (DO NOT run yet)

After downloading the paired APKs from the above artifact into the Cloud Shell environment, and obtaining verified model and OS IDs:

```bash
gcloud firebase test android run \
  --type=instrumentation \
  --app=/path/to/app-debug.apk \
  --test=/path/to/app-debug-androidTest.apk \
  --test-targets='class com.gel.cleaner.Lab14ADeviceBatteryProbeTest' \
  --device=model=VERIFIED_PHYSICAL_MODEL_ID,version=VERIFIED_OS_VERSION_ID,locale=en,orientation=portrait \
  --timeout=5m
```

This operation may incur charges and must not run without cost/permission review. No service-account key material should be stored in this repository. Prefer short-lived Google authentication or federation rather than static secrets.

## Actual desired evidence

1. Test Lab matrix and device identity: `Build.MODEL`, `Build.DEVICE`, `Build.HARDWARE`, API level.
2. Device logcat filtered by `GEL_LAB14A_PROBE` and `GEL_LAB14A`.
3. Raw BatteryManager charge counter/current/SoC and normalized engine snapshot.
4. Distinguish probe passing (readings captured) from the full Lab14A Start UI succeeding.
5. For full behavioral comparison, APK 6 remains a distinct previously shared user build; it was not located among current artifacts.

## Follow-on

Only after a real Exynos 850 probe and full Lab14A reproduction, design an evidence-based compatibility fix, test Android 10/11/12 devices, and then consider a new candidate build. Do not change main/Play release until verified.

Sources:
- https://firebase.google.com/docs/test-lab/android/command-line
- https://firebase.google.com/docs/test-lab/android/available-testing-devices
- https://docs.cloud.google.com/developer-device-platform/migrate
