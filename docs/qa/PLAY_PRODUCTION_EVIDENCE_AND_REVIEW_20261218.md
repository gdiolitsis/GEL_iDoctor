# GEL iDoctor — production review preparation

As of 2026-12-18, signed 6.2 (92), commit
`3024705d7fd02349cf42071f78ff81729887807a`, was submitted by the owner to
Closed testing — Alpha. Initial checks in Play Console are not final approval.
This separate draft adds an in-app privacy policy link; **it does not modify
the submitted AAB or authorize another upload**. No actual user/tester
personal information belongs in this public repository.

## 1. Closed testing and evidence
- Keep the existing Alpha track and enrolled testers; confirm Play Console
  shows 12 continuously opted-in testers for 14 days. Ask actual testers to
  update to 6.2 when offered and use the relevant features.
- Record genuine feedback (model, OS, app version, lab or feature,
  expected/actual result, fix, re-test status). Collect via private feedback
  or owner-approved communications; never fabricate reports or simulate
  engagement. Do not publish device identifiers or tester identities.
- Known real feedback: A21s Lab14A startup and button sizing in earlier
  builds; CUBOT Android 11 monochrome audio results; Redmi Android 15
  proximity non-response. The last two fixes are in 6.2; physical re-test
  results are pending. Keep the report of incomplete/failed tests separate
  from observed success.
- Write the application answers only from verified evidence at application
  time: who tested and how, anonymized feedback, resulting changes,
  usefulness, remaining limitations and why the release is ready.

## 2. Functional value and honest store listing
- Confirm publicly visible listing matches actual current behavior, GR/EN.
  Android is on-device diagnostics; Apple tools analyze user-supplied
  evidence and provide reference guidance, not direct remote hardware tests.
  Remote diagnostics are read-only, not remote device control.
- Explain functional certification is based on available completed tests
  and evidence, not a manufacturer's warranty/official certification.
  Keep incomplete/unavailable/manual findings distinguishable.
- Review eight screenshots and actual store text. Do not claim universal
  compatibility, guaranteed detection or absolute device health.

## 3. Stability and release verification
- Signed 6.2 build 50323354928 passed targeted tests, APK/AAB signing,
  and packaged 16 KB ELF/ZIP checks. Preflight 50323359735 and field tests
  50323360059 passed on the exact signed-build source.
- The full PRO Android CI 50323359653 was cancelled; Lab 28–29 broad CI
  was in progress at the audit. Do not report either as passed. Investigate
  timeouts and collect full-suite evidence without silently excluding failures.
- Check Android Vitals and pre-launch reports for code 92, including crashes
  and ANRs; repeat tests on physical CUBOT, Redmi and A21s, and two-device
  remote-session flows. See PUBLIC_PLAY_RELEASE_GATE_20261218.md.
- Use only the exact accepted signed artifact (verify certificates/hash).

## 4. Sensitive permissions
- Source manifest requests QUERY_ALL_PACKAGES; use exists in
  AppListActivity, AppImpactEngine, GuidedOptimizerActivity, ManualTestsActivity.
  The permission is potentially restricted; its actual Google declaration
  status has not been independently verified.
- In Play Console, inspect App content / permission declarations and policy
  status; only retain if actually necessary for policy-compliant core
  functionality and declaration can truthfully justify broad visibility.
  Otherwise develop a scoped package-visibility alternative with transparent
  coverage limitations; do not hide the permission or invent justification.
- Review actual packaged manifest and purposes for Usage Access, phone
  state, location, microphone, camera, Bluetooth, NFC, and foreground service.
  Remove unsupported/unneeded permissions only after regression testing.
  Remote-command dataSync service/permission is commented out in source.

## 5. Privacy and data safety
- The 6.2 source contains external privacy/deletion page improvements and
  in-app account deletion, but no direct in-app privacy policy link was
  identified in the main menu. This draft adds a localized, public,
  no-login link using the OS browser (no extra data passed in the URL).
- Verify the live public HTTPS URL https://gel-idoctor.web.app/privacy
  and external account deletion instructions. Source changes are not a
  deployment; do not claim the live site is up to date until checked.
- Reconcile Data safety declarations with actual SDKs and data flows:
  Firebase Authentication, Firestore, Functions, Crashlytics NDK,
  diagnostic sharing and device/app identifiers, purchase verification,
  optional account details and retention/deletion. Identify collection vs
  sharing, purpose, optionality and service-provider exceptions from
  actual code and production settings, not guesses.
- Confirm requests for account deletion work both inside the app and outside,
  deletion of associated data and justified retention documentation. Confirm
  published hosting and deployed backend/rules version, after owner approval.
- In-app privacy and app access:
  https://support.google.com/googleplay/android-developer/answer/9859455
  Data safety: https://support.google.com/googleplay/android-developer/answer/10787469
  Deletion: https://support.google.com/googleplay/android-developer/answer/13327111

## 6. Review access and listing
- Provide durable reviewer instructions through Play Console App access
  that allow access to restricted PRO features without real payment;
  do not put reviewer credentials or activation codes in public repo.
- Give accurate GR/EN description and screenshots and verify categories,
  content rating, target audience, ads declaration, contact and policy status.
  Review remote diagnostics disclosures and no remote-control claims.

## 7. Payments
- Code uses Google Play Billing Client 9.1.0; this is source evidence,
  not proof of production subscription and report products being active.
- In Play Console, confirm active subscription/base plan, report one-time
  in-app products and displayed price/period. On license-testing accounts,
  exercise purchase/restore, pending/cancelled/expired/refunded access and
  separate report entitlement. Never require reviewers to make a real payment.
- Verify subscription terms and cancellation/manage-subscription access.
  Closed-test PRO entitlement and eight-hour remote client access are not
  public recurring paid subscriptions.

## Final approval gate
Do not claim zero rejection risk or submit a fabricated declaration. Owner
must validate actual Play Console status and authorize any further
deployment, version/build or production submission. Keep the present
test rollout untouched while preparing these items.

Official references:
- https://support.google.com/googleplay/android-developer/answer/14151465
- https://support.google.com/googleplay/android-developer/answer/10158779
- https://support.google.com/googleplay/android-developer/answer/9898783
- https://support.google.com/googleplay/android-developer/answer/9858738
