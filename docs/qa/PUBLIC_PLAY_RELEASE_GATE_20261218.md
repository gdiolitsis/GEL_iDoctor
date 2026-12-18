# GEL iDoctor — public Play release acceptance gate (2026-12-18)

This is a release checklist, not a declaration of production readiness.
Baseline Play tester build: 6.1 (91); candidate branch
`fix/field-color-sensor-response-20261218`, draft PR #232.
No merge, production Firebase deploy, version bump or Play submission is
authorized by this checklist. Keep the existing closed testing track open.

## Verified engineering work

- [x] Field regression fixes and tests documented in
  [FIELD_COLOR_SENSOR_RESPONSE_20261218.md](FIELD_COLOR_SENSOR_RESPONSE_20261218.md).
  Targeted Android CI passed on 8257419 and on 46d2a40
  (run 50317896230); 49 focused tests (Robolectric API 30/35 and logic tests).
- [x] Backend dependencies: lock-only update; no direct dependency changes.
  On Node 22.24.0/npm 10.9.4, clean npm ci, npm audit --audit-level=moderate
  reported 0 vulnerabilities, module loaded, all 49 backend tests passed.
  GitHub run 50317896387 also completed the audit and backend access steps
  successfully. This does not imply a deployed backend has been patched.
- [x] Correct privacy-policy source to disclose read-only sessions, sharing
  and retention; add a direct outside-app deletion request link in English
  and Greek. Anchor and mailto verified in source. Not deployed or verified
  on the live site.
- [x] Add unsigned release build and native 64-bit ELF/zip alignment CI.
  Standalone checker rejects 4 KB test ELF and missing libraries and accepts
  correctly aligned 16 KB test ELF. This tests the tool, not the actual app.

## Blockers to remove before signing off a public release

- [ ] Latest exact-commit targeted CI, PRO validation and Lab 28–29 evidence
  contract completed. Investigate any failures/timeouts; never treat
  skipped, queued or cancelled checks as passing.
- [ ] Latest exact-source optimized Release APK and AAB build; verify 16 KB
  ELF/ZIP alignment of the actual libraries. Device smoke test on a 16 KB
  Android environment where available; verify no compatibility-mode reliance.
- [ ] Real CUBOT KINGKONG 5 Pro (Android 11): Labs 1–5, actual color output,
  prior colors after consecutive log append, manual negative/positive results.
- [ ] Real Redmi 2510DRA23E (Android 15): normal proximity and near-ear
  approach; no-response result, manual normal-call success/failure, rotation,
  repeated test, Lab 27 completeness gating. No hanging, no false PASS.
- [ ] Samsung Galaxy A21s Lab 14A under normal real-device conditions;
  retain previously accepted verdicts and confirm fresh build. Older
  Android, small screens and large fonts, Greek/English, no NFC/SIM.
- [ ] Smoke test all current visible Android and Apple tools, including
  report keyboard/contrast, TXT report/export, Certification and Used
  Device Guide; no unsupported positive findings.
- [ ] Production backend readiness: after approval, verify deployed project
  gel-idoctor and region europe-west1, preserve current deployed rules,
  deploy the exact audited Functions/rules source as appropriate and verify.
  Review [GEL_V55_FIREBASE_ROLLOUT.md](GEL_V55_FIREBASE_ROLLOUT.md)
  against the current source, not historical version references.
- [ ] Two real devices: authorized technician + free customer; both QR
  and code; explicit sharing consent; exact result colors and remote-only
  exported report; cancellation, expiry, entitlement boundaries, no remote
  control or screen capture. Verify current tester access policy separately
  from public subscription/gift access; a regular free user cannot originate
  a technician session.
- [ ] Verify actual Play subscription and report purchases/restoration,
  expired/revoked access, account deletion, and independent report entitlement.
  Use controlled test identities/instruments, never real unnecessary charges.
- [ ] Verify production privacy/deletion URL deployment and accessibility
  from outside the app, actual request-handling inbox, and process to verify
  and delete anonymous/session data. Agree retention schedule for server
  diagnostics; expiry stops access but does not itself delete records.
- [ ] Play Console App content: accurate live Data safety answers including
  optional remote logs, crash/session data, Google authentication, purchases,
  device/app identifiers and installed app inventory as applicable; account
  deletion link; app access/reviewer instructions; permissions declaration for
  QUERY_ALL_PACKAGES (do not assume approval merely because closed testing ran).
  Keep permission only if Play accepts the core-functionality justification.
- [ ] Review Play Console Android Vitals and pre-launch report for latest
  candidate, and address release-blocking crashes, ANRs, policy warnings, and
  device compatibility. Upload matching native debug symbols only after Build
  IDs are verified against the actual packaged native libraries.
- [ ] Confirm next unused versionCode in Play Console before selecting the
  signed candidate version. Do not upload a rebuilt duplicate code 91.
  Verify expected package, exact source commit, signing certificates,
  version labels and artifact checksums; keep APK for device QA, AAB for Play.
- [ ] Confirm at least 12 qualifying testers remained opted in continuously
  for 14 days in Play Console, then request production access if eligible.
  Production access is not a public release; release only after approval and
  all mandatory checklist items have evidence/owner sign-off.

Official reference:
- https://support.google.com/googleplay/android-developer/answer/14151465
- https://support.google.com/googleplay/android-developer/answer/10158779
- https://support.google.com/googleplay/android-developer/answer/13327111
- https://developer.android.com/guide/practices/page-sizes

Engineering principle: report only the evidence actually collected;
explain its meaning without alarming users or inventing diagnostic results.
