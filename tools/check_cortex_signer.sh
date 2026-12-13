#!/usr/bin/env bash
# Protected diagnostic only; never builds, publishes, uploads or prints private material.
set -euo pipefail
umask 077
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
pin="$root/signing/production-certificate.sha256"
[[ -f "$pin" ]] || { echo 'Owner production certificate pin is not configured.' >&2; exit 1; }
expected="$(tr -d '\r\n' < "$pin")"
[[ "$expected" =~ ^[0-9a-f]{64}$ && "$expected" != "$(printf '%064d' 0)" ]] || { echo 'Invalid public certificate pin.' >&2; exit 1; }
[[ -n "${CORTEX_KEYSTORE_BASE64:-}" && -n "${CORTEX_STORE_PASSWORD:-}" && -n "${CORTEX_KEY_PASSWORD:-}" ]] || {
  echo 'Required owner-provisioned environment secrets are missing.' >&2; exit 1;
}
scratch="$(mktemp -d "${RUNNER_TEMP:-${TMPDIR:-/tmp}}/cortex-signer.XXXXXXXX")"
trap 'rm -f -- "$scratch/store" "$scratch/cert.der" "$scratch/proof.csr"; rmdir -- "$scratch"' EXIT
printf '%s' "$CORTEX_KEYSTORE_BASE64" | python3 "$root/tools/decode_protected_keystore.py" "$scratch/store"
unset CORTEX_KEYSTORE_BASE64
if ! keytool -exportcert -alias droidcortex-release -storetype PKCS12 -keystore "$scratch/store" \
    -storepass:env CORTEX_STORE_PASSWORD -file "$scratch/cert.der" >/dev/null 2>&1; then
  echo 'Cannot read the owner signing certificate.' >&2; exit 1;
fi
actual="$(sha256sum < "$scratch/cert.der" | cut -d' ' -f1)"
[[ "$actual" == "$expected" ]] || { echo 'Owner certificate mismatch; refusing signing authority.' >&2; exit 1; }
if ! keytool -certreq -alias droidcortex-release -storetype PKCS12 -keystore "$scratch/store" \
    -storepass:env CORTEX_STORE_PASSWORD -keypass:env CORTEX_KEY_PASSWORD -file "$scratch/proof.csr" >/dev/null 2>&1; then
  echo 'Matching public certificate exists but private signing entry is unusable.' >&2; exit 1;
fi
echo "DroidCortex owner identity verified: certificate SHA-256 $expected"
