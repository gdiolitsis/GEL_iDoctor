#!/usr/bin/env bash
# Package matching, unstripped WebRTC ELF libraries as Play Console native debug symbols.
# This is a diagnostics-only artifact. It does NOT repair existing ANRs.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
AAB="${1:-$ROOT/app/build/outputs/bundle/release/app-release.aab}"
OUT="${2:-$ROOT/build/play-native-symbols}"
source "$ROOT/tools/webrtc/webrtc-promoted.env"

for cmd in unzip readelf zip sha256sum awk grep; do command -v "$cmd" >/dev/null; done
test -s "$AAB" || { echo "Missing AAB: $AAB" >&2; exit 1; }
mkdir -p "$OUT"
OUT="$(cd "$OUT" && pwd)"
STAGE="$(mktemp -d)"
trap 'rm -rf "$STAGE"' EXIT

read_id() {
  readelf -n "$1" | awk '/Build ID:/ {print $3; exit}'
}

for abi in arm64-v8a armeabi-v7a; do
  packaged="$STAGE/packaged-$abi.so"
  bundle_path="base/lib/$abi/$WEBRTC_LIBRARY"
  unzip -p "$AAB" "$bundle_path" > "$packaged"
  test -s "$packaged" || { echo "Missing $bundle_path" >&2; exit 1; }
  original="$ROOT/$WEBRTC_SYMBOL_DIR/$abi/$WEBRTC_LIBRARY"
  test -s "$original" || { echo "Missing unstripped twin for $abi. Run tools/webrtc/fetch_promoted_webrtc.sh --with-symbols" >&2; exit 1; }
  a="$(read_id "$packaged")"
  b="$(read_id "$original")"
  test -n "$a" && test "$a" = "$b" || { echo "Build ID mismatch $abi: packaged=$a symbols=$b" >&2; exit 1; }
  readelf -S "$original" | grep -q '\.symtab'
  readelf -S "$original" | grep -Eq '\.debug_(info|line|abbrev)'
  mkdir -p "$STAGE/symbols/$abi"
  cp "$original" "$STAGE/symbols/$abi/$WEBRTC_LIBRARY"
  echo "MATCHED_WEBRTC_BUILD_ID_$abi=$a"
done

( cd "$STAGE/symbols" && zip -q -r "$OUT/GEL_iDoctor_Play_native_debug_symbols.zip" arm64-v8a armeabi-v7a )
test -s "$OUT/GEL_iDoctor_Play_native_debug_symbols.zip"
sha256sum "$AAB" > "$OUT/AAB_SHA256.txt"
sha256sum "$OUT/GEL_iDoctor_Play_native_debug_symbols.zip" > "$OUT/SYMBOLS_SHA256.txt"
printf '%s\n' "Matched WebRTC native libraries only. Other third-party native libraries, if present, are not represented." > "$OUT/COVERAGE.txt"
echo "PLAY_NATIVE_SYMBOL_ZIP=PASS"
