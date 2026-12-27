# Lab 7 release-blocking field regression — 27 December 2026

Owner report on Play candidate 94 (7.0): rotation measurement automatically closed the rotation activity and opened proximity; the optional call action was already green, which looked like a rotation or proximity pass. A valid proximity FAR → NEAR → FAR sequence then immediately closed the proximity activity, returning to the labs list. The field log confirmed both sensors had been measured; it did not demonstrate a crash.

## Hotfix candidate 95 / 7.0.1
- Explicit 1/2 rotation and 2/2 proximity titles, independent results.
- Stable rotation evidence is retained on-screen with a named green success status and an explicit Continue to proximity button. No sensor callback can finish the activity.
- Proximity records its own evidence, holds the result, stops listening and waits for explicit Finish Lab 7 (or Retest). No automatic exit.
- Optional call and non-verdict actions are yellow. A measured or explicitly confirmed success is green; no response, unavailable and manually failed outcomes remain yellow. The existing independent reporting and certification conditions are unchanged.
- Preserve successful rotation and proximity outcomes across activity state recreation; do not silently repeat a successful test after returning to the foreground.
- No changes to Lab 6 or to numerical sensor thresholds.
- Play version 94 must not be published. Verify versionCode 95 has not been used before uploading. Do not send a new bundle until the physical acceptance below passes.

## Physical acceptance (owner/tester)
1. Open Lab 7. Check 1/2 title, hold upright then turn sideways slowly. Expected: clear green rotation success, still on rotation page. No premature transition, no false success on a quick jolt.
2. Tap Continue; check 2/2 title, optional call action yellow, proximity initially FAR or instructions to uncover. Cover the sensor, wait about one second, uncover; or move to the ear and away. Expected: FAR → NEAR → FAR and green proximity success, no automatic exit.
3. Tap Finish Lab 7. Expected: independent rotation and proximity lines in logs, both successful only if both were verified. Repeat with rotation skipped and with proximity non-response/unavailable; no combined pass.
4. Repeat on the phone that reproduced 94; verify optional manual call observation and negative verdict, retry, and cancellation; repeat on a physical Samsung/Redmi if available.
5. Check signed release APK version 7.0.1 / code 95 and only then upload matching verified AAB.

Automated source-contract tests guard the explicit completion paths. A full JVM/build receipt and physical Android test are still required; none claimed by this document.
