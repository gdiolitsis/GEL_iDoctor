# iDoctor 7.0 (93) JVM suite recovery, 25 December 2026

Candidate 679b0482c687c419df724605f81429ae9aeef011, Actions run
[51765004083](https://github.com/gdiolitsis/GEL_iDoctor/actions/runs/51765004083):
backend 49/49, source checks and Java debug/test compilation succeeded.
The Gradle testDebugUnitTest task started, then timed out after 65 minutes.
The evidence ZIP contained an empty Gradle test output binary and no XML test
receipts; signing, release lint/build and emulator jobs did not run. The precise
hang cause is not established by that log.

Independent actual standalone JUnit 4.13.2 on Temurin 17:
- Before repair: 130 classes/717 tests passed; seven classes had 11 assertion
  failures. The same seven failure counts reproduced on pre-integration main
  c4f5b1b37bc9e7676049b2c12a986a7086b277d7.
- After repair: 137 classes/750 tests passed with no failures. Seven Robolectric
  classes and five Android/org.json-dependent classes were not included in this
  standalone run; they are still mandatory in the full Gradle suite.
- A targeted real JUnit run of 11 classes/76 tests passed.

The repair preserves the intentionally single assessed voltage sag and single
evidence-based human conclusion. It prevents a stale prior category on invalid
sag, checks thermal-rise evidence before the critical-sag branch, avoids claiming
a rebound where it was not confirmed, and states conditional continued-use
guidance without implying a fault or requiring a repeat stress test. Old source
assertions were reconciled with these stronger contracts, not suppressed.
The obsolete swelling proxy remains removed; Lab 17 retains measured thermal,
electrical and gauge evidence.

The CI workflow now prefetches all four exact runtime SDK jars (Robolectric
4.16.1, APIs 29/30/31/35) from Maven Central using pinned SHA-512 digests and
uses the verified local directory for SDK resolution. Actual download and
repeat verification of all four jars succeeded. Per-test progress and periodic
JVM stack snapshots help diagnose any remaining hang. Full JVM receipts for
every test class, no failed/error/skipped test cases, release lint, APK/AAB,
native alignment, signing and emulator QA remain required. These changes do
not establish that the Gradle hang has been resolved until a new full run passes.
