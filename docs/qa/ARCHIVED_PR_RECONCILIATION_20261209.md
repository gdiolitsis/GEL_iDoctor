# GEL iDoctor — Archived PR reconciliation, 9 December 2026

## Safeguard
The user and Ilias confirmed Lab14A completed on a real Samsung Galaxy A21s. Preserve the tested startup, workload and battery-measurement code. Never regress this for the sake of replaying an older PR.

## In main now (fast-forward source commit 1e60fd714259eed1d548c5318b5088128ccb6ef0)
- #219 Samsung Lab14A startup branch, preserved in #220.
- #220 signed v6 (6.0, versionCode 86): approved human battery verdict updates. GitHub Actions run 48213700194 passed.
This does not imply every other archived PR is merged.

## Staged in this PR reconciliation branch, pending full CI
- #206 technician FULL ACCESS wording: retained latest technician-access semantics from report QA lineage (paid, approved Gift and Tester PRO).
- #207 Firebase Hosting App Links files: firebase.json and hosting/.well-known/assetlinks.json. Source only, no hosting deployment.
- #208 service report separator policy helper plus PDF source activity and preview resources; historical artwork equivalence needs separate visual acceptance.
- #209 remote customer log/report Android helpers, entitlement plumbing and Firebase Functions source + unit tests. No Firebase deployment.
- #210 bilingual guided cache continuation UI.
- #211 one PDF export, remove retired HTML report component and legacy HTML-specific tests.
- #213 digital Service Report intake, repair details and touch-signature form plus preview asset; owner confirms feature successful in a tested app, but current integrated build still requires CI.
- #217 read-only Firebase OIDC manual GitHub workflow; workflow added, no OIDC authentication claim.

## Explicitly NOT replayed into the tested Lab14A runtime
- #212 Lab14BatterySampler and related counter logic: changes the stress measurement path and diverges from the physically successful Samsung version. Importing it blindly conflicts with explicit owner requirement to preserve functioning 14A. Requires differential evidence and physical acceptance before any substitution.

## Status
No automatic merging of unrelated PR histories and no closing as “merged.” This is a staged integration branch; do not promote to main until Android, relevant JUnit and Firebase tests pass. No Play or Firebase deployment is authorized by this source integration.
