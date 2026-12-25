# GEL iDoctor 7.0 — broad package visibility release gate

Status: technical necessity reviewed; **Google Play eligibility and declaration approval not verified**.
The candidate retains the existing permission. This is not permission approval and must not trigger a Play upload or alter the active closed test.

## Exact source evidence

Review base: b5dc121877235f0e4fbff2c09fe6dcba1fea6a34. The manifest has exactly one QUERY_ALL_PACKAGES declaration (line 8), blob a67d4dbf796729b126bf158dde4b4a81dc9c4b3f. The following source blobs were matched to the reviewed GitHub tree:

- AppListActivity.java (65593b3548749cc702dae57bfec4b555d60dcf8e), loadAllApps at line 1035: enumerate installed system and user applications, inspect labels and package storage sizes.
- AppImpactEngine.java (9ce01d212d67b9201c049aac302136bf2702d1c1), analyze at lines 182–283: installed-package inventory, UIDs, requested permissions and grant flags; Lab 26 reports the visible inventory.
- GuidedOptimizerActivity.java (f4efce98af03e9b95e2a68499b0ded5523e0ae15), lines 1983–2002: find dormant applications, including those absent from the recent usage-history map, using installation dates.
- ManualTestsActivity.java (e67e4d42848b1bac9a5db47442bf3c9047c5e740), lines 28557/29077, 32288, 32407: root package evidence, installed-app footprint and non-system app granted-permission evidence.

Android 11+ limits getInstalledApplications/getInstalledPackages/getPackageInfo by default. Targeted <queries> can cover known root/interop packages, a browser or launcher intent category, but cannot preserve discovery of arbitrary dormant or non-launcher/service-only apps. Usage Access cannot substitute for full installed-package enumeration. Removing the permission without a redesigned explicitly partial inventory can undercount diagnostics and compromise risk evidence.

The generic lint ID QueryAllPackagesPermission recommends scoped queries in most cases. Its one-element acknowledgement is a documented technical exception only, not a global suppression or proof of Google Play compliance. Retained permission set and runtime behavior are unchanged.

## Before public release

- Verify an accepted, truthful declaration in Play Console that broad package visibility is indispensable to eligible core user-facing functionality and prominently described in the listing. Explain the specific use cases above, why narrower visibility is insufficient, and the actual data handling. Do not assume approval from closed testing.
- Confirm the actual release merged manifest declares the existing permission exactly once and no unintended permissions; validate the updated live privacy policy, Data safety declarations and appropriate prominent disclosure/consent for optional uploaded diagnostic logs. Installed-app inventory is sensitive; no sale or advertising/analytics monetization.
- On Android 11 and latest target platform, use controlled test apps with a launcher, no launcher/service-only, and dormant app absent from recent UsageStats. Verify inventory, per-app storage with Usage Access, granted-permission evidence, optimizer and reports; no false completeness when a query fails. These device checks are pending, not passed.
- If the declaration is not accepted, redesign a scoped implementation with explicit incomplete coverage and regression tests; never hide the permission or imply complete coverage. Do not upload/publish until this gate and all other release gates are resolved and the owner separately authorizes submission.

References: [Google Play broad package visibility policy](https://support.google.com/googleplay/android-developer/answer/10158779), [Android package visibility filtering](https://developer.android.com/training/package-visibility), [declaring package visibility](https://developer.android.com/training/package-visibility/declaring), [Android lint check documentation](https://googlesamples.github.io/android-custom-lint-rules/checks/QueryAllPackagesPermission.md.html), [Data safety](https://support.google.com/googleplay/android-developer/answer/10787469).
