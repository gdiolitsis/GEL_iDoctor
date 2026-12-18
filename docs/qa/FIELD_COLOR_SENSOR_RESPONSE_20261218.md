# Field QA: CUBOT KINGKONG 5 Pro + Redmi Note 15 4G

Baseline: v6.1 (91), main c4f5b1b37bc9e7676049b2c12a986a7086b277d7.
No version bump, production release, or merge in this change.

## CUBOT KINGKONG 5 Pro — Android 11 (API 30)
Reported monochrome audio-lab results. Existing native ForegroundColorSpan
renderer is retained; the dark log view explicitly disables app-level
Force Dark and uses a SPANNABLE buffer when appending results. No system
settings are changed. Tests cover native spans and actual TextView content
at API 30 and 35. This cannot override system accessibility grayscale,
Bedtime grayscale, OEM display processing, or establish which caused the report.
Field acceptance: same physical device, Labs 1–5, neutral labels remain
white, verified values green, warnings yellow, failures red, preserve older
colors after multiple appended result lines. If monochrome persists inspect
system color correction/Bedtime settings and compare other colored app UI.

## Redmi 2510DRA23E — Android 15 (API 35)
Redmi Note 15 4G. Xiaomi describes ultrasonic proximity; Elliptic Labs
confirms its virtual proximity software on the global Redmi Note 15.
Sources:
- https://www.mi.com/uk/support/faq/details/KA-651617/
- https://ellipticlabs.com/mfn_news/elliptic-labs-shipping-with-xiaomi-across-redmi-turbo-5-series-and-redmi-note-15-series-smartphones/
- https://developer.android.com/develop/sensors-and-location/sensors/sensors_position

Actual Lab 7 previously returned only observed success or cancellation from
proximity. It already used the sensor's maximum range, not a fixed 5 cm.
New instructions for near-ear detection; status; explicit no-response result;
optional manual normal-call check (user places call, then confirms both screen
states; not presented as an Android sensor measurement). Registration failure
or unavailable API is distinct from a responsive sensor and from cancellation.
No response and manual failure result remain yellow and require recheck.
Lab 27 requires rotation + measured proximity or explicit manual call success;
a fresh incomplete Lab 7 invalidates prior completion, rather than issuing a
positive certificate based on old measurements.

Rotation has a separate no-response option and independent progression to
proximity. Touch and pinch support explicit reports distinct from cancellation,
preserve measured partial evidence, while NFC adds optional non-graded report.
Lab 9 already provides retest/report flow for GPS, gyro, compass, ambient
light, volume keys and a manual Power check. Audio/vibration and camera already
have user verdicts or timed failure handling; do not change diagnostic thresholds.

Field acceptance on Redmi:
1. Repeat ordinary hand and upright ear approach, verify observed FAR/NEAR/FAR.
2. If no response, report it and verify logs/export and incomplete Lab 7.
3. Repeat with optional real non-speaker call, confirm both screen states;
   distinguish success, reported failure, and abandoned call.
4. Retest rotation no-response and skip paths; ensure proximity still opens.
5. Verify previous successful Lab 7 cannot mask a fresh incomplete run.
6. Retest controls on small screens/large fonts and Greek/English.
Physical-device verification remains mandatory.
