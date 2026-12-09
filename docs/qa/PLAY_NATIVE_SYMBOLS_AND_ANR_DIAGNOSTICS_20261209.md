# Play Console native-code warning / ANR diagnostics

The Google Play Console warning on GEL iDoctor v6.0 (versionCode 90) says the
uploaded AAB contains native code but no separate debug-symbol upload.
**This is a diagnostics warning, not evidence that an ANR occurred.**
It must not be interpreted as a stability regression or a fix for ANRs.

## What this change does

* Fetches the pinned WebRTC production AAR and the **matching unstripped** twins.
* Builds an AAB from the PR source for diagnostic verification only.
* Checks the packaged WebRTC ELF Build IDs against the unstripped symbol libraries.
* Produces `GEL_iDoctor_Play_native_debug_symbols.zip` with the paths
  `arm64-v8a/libjingle_peerconnection_so.so` and
  `armeabi-v7a/libjingle_peerconnection_so.so`.
* Includes AAB/symbol ZIP SHA-256 evidence and a coverage notice.

The generated ZIP is **not automatically uploaded to Play Console**.
It does not include unrelated native libraries. The Gradle release build already
configures `ndk.debugSymbolLevel 'symbol_table'`, but imported prebuilt
third-party native libraries may require separate matching unstripped symbols.

## Existing release 90

Do **not** rebuild and re-upload versionCode 90. The separately generated symbol
ZIP may be relevant to the installed v90 bundle only if Build IDs of each packaged
WebRTC library are confirmed identical to the already-uploaded AAB. Rebuilding
source is not proof of byte-for-byte identity. For that release, inspect the exact
signed AAB artifact before making any symbol upload claims.

## Actual ANR investigation

To diagnose a real ANR, retrieve Android Vitals ANR clusters and traces (or
Crashlytics evidence) from the affected release. Identify affected devices,
main-thread blocking stacks, frequency, and versions before proposing a runtime
fix. Native symbols improve stack readability; they do not prevent ANRs.
