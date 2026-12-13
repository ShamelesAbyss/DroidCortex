#!/usr/bin/env bash
# Runs only inside the owner-approved protected environment. No key generation.
set +x
set -euo pipefail
umask 077
cd "$(dirname "$0")/.."
input=${1:?Unsigned APK required}
output=${2:?New production APK path required}
test -f "$input" && test ! -L "$input" && test ! -e "$output"
: "${ANDROID_HOME:?Pinned Android Build Tools are required}"
bash tools/check_cortex_signer.sh
scratch=$(mktemp -d "${RUNNER_TEMP:-${TMPDIR:-/tmp}}/cortex-production.XXXXXXXX")
trap 'rm -f -- "$scratch/store"; rmdir -- "$scratch"' EXIT
printf '%s' "$CORTEX_KEYSTORE_BASE64" | python3 tools/decode_protected_keystore.py "$scratch/store"
unset CORTEX_KEYSTORE_BASE64
bt="$ANDROID_HOME/build-tools/36.0.0"
"$bt/zipalign" -c -P 16 4 "$input"
"$bt/apksigner" sign --alignment-preserved true --ks "$scratch/store" --ks-type PKCS12 \
  --ks-key-alias droidcortex-release --ks-pass env:CORTEX_STORE_PASSWORD \
  --key-pass env:CORTEX_KEY_PASSWORD --out "$output" "$input"
"$bt/apksigner" verify --verbose "$output"
