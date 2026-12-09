# GEL iDoctor — Archived PR reconciliation, 9 December 2026

## Safeguard
The user and Ilias confirmed Lab14A completed on a real Samsung Galaxy A21s. Preserve the tested startup, workload and battery-measurement code. Never regress this for the sake of replaying an older PR.

## In main now (fast-forward source commit 1e60fd714259eed1d548c5318b5088128ccb6ef0)
- #219 Samsung Lab14A startup branch, preserved in #220.
- #220 signed v6 (6.0, versionCode 86): approved human battery verdict updates. GitHub Actions run 48213700194 passed.
This does not imply every other archived PR is merged.

## Integrated into main — successful CI, 9 December 2026
- #206 technician FULL ACCESS wording: retained latest technician-access semantics from report QA lineage (paid, approved Gift and Tester PRO).
- #207 Firebase Hosting App Links files: firebase.json and hosting/.well-known/assetlinks.json. Source only, no hosting deployment.
- #208 service report separator policy helper plus PDF source activity and preview resources; historical artwork equivalence needs separate visual acceptance.
- #209 remote customer log/report Android helpers, entitlement plumbing and Firebase Functions source + unit tests. No Firebase deployment.
- #210 bilingual guided cache continuation UI.
- #211 one PDF export, remove retired HTML report component and legacy HTML-specific tests.
- #213 digital Service Report intake, repair details and touch-signature form plus preview asset; owner confirms feature successful in a tested app, and unified main build passed CI (GitHub Actions run 48217955836).
- #217 read-only Firebase OIDC manual GitHub workflow; workflow added, no OIDC authentication claim.

## #212 RESOLVED — accepted existing implementation, no code change
- Owner explicitly confirmed the approved Lab14A sampling arrangement: charge-counter readings at the start and end of stress, plus intermediate observations for validation and the already established fallback behavior. The different historical `Lab14BatterySampler` implementation is NOT to be reintroduced. This is a closed, superseded PR, not an unfinished feature. Preserve the already physically verified Samsung A21s runtime. No modification to Lab14A is authorized or necessary.

## Status — unified source is already in main
- Main: `45bc805053705fd60d52588b65e6432b596fcefd` (integration PR #221 merged).
- Signed integrated QA build and Android/Firebase regression tests: GitHub Actions run `48217955836`, success.
- Archived PR #212: **RESOLVED / superseded by owner's accepted working implementation**, not merged; no outstanding change required to Lab14A.
- This documents source/build checks, not a new physical acceptance of the integrated APK. No Play or Firebase deployment is implied.
