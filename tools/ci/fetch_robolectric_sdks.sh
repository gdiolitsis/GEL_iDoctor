#!/usr/bin/env bash
# Exact runtime SDKs selected by Robolectric 4.16.1 for the current Android tests.
# Ref: robolectric-4.16.1 DefaultSdkProvider (PREINSTRUMENTED_VERSION = 7).
# SHA-512 digests from the corresponding official Maven Central publications.
set -euo pipefail
out="${1:?Usage: fetch_robolectric_sdks.sh OUTPUT_DIRECTORY}"
mkdir -p "$out"
# The Google-hosted Maven Central mirror is already the repository used by
# Robolectric in app/build.gradle; the bytes must match the pinned digests.
base=https://maven-central.storage-download.googleapis.com/maven2/org/robolectric/android-all-instrumented
while read -r version digest; do
  file="android-all-instrumented-$version.jar"
  if [[ ! -f "$out/$file" ]] || ! printf '%s  %s\n' "$digest" "$out/$file" | sha512sum --check --status; then
    tmp="$out/$file.part"
    rm -f "$tmp"
    curl --fail --location --silent --show-error --connect-timeout 15 --max-time 180 \
      --retry 2 --retry-max-time 240 --retry-all-errors "$base/$version/$file" --output "$tmp"
    printf '%s  %s\n' "$digest" "$tmp" | sha512sum --check
    mv "$tmp" "$out/$file"
  fi
  printf '%s  %s\n' "$digest" "$out/$file" | sha512sum --check
done <<'SDK_DIGESTS'
10-robolectric-5803371-i7 d8907eec0646ae1b71ec306cc61449c76c61a7a08eaca44eb4aa30937cfcf5dcaf7d0938cbea76b3bd85a83646b012ff499faa11cea45e32df7aff62e791951f
11-robolectric-6757853-i7 686c3d5faf7772795fc28f356baf9a92dcd89dedc2f7a16720ce4eb8d7b5ee5932500c623c3028355cc13a14c855210bcba796180681a01b0a7f2a276eb5303d
12-robolectric-7732740-i7 1fe2738ae44f06ec77ddfd61a04ab80d6d070a7692724d983855157065b13d31a2dc98363846d7f6178e287b0a445a71adf4f6661e8443b21b4682b433ca5399
15-robolectric-13954326-i7 5fc64ffccf4788154162686b3966ddd63abea8326542c465e2a7f0129fc92770d0e1e8ddcfabd7f1500e491ec02e3b4104b9e51b61fccd9cf08006c9dc02987c
SDK_DIGESTS
