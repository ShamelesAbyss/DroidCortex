#!/usr/bin/env bash
set -euo pipefail
umask 077
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
tmp="$(mktemp -d)"
trap 'rm -rf -- "$tmp"' EXIT
mkdir -p "$tmp/tools" "$tmp/signing"
cp "$root/tools/check_cortex_signer.sh" "$root/tools/decode_protected_keystore.py" "$tmp/tools/"
export CORTEX_STORE_PASSWORD=fixture-only-password CORTEX_KEY_PASSWORD=fixture-only-password
export RUNNER_TEMP="$tmp"
keytool -genkeypair -keystore "$tmp/fixture.p12" -storetype PKCS12 -alias droidcortex-release \
  -keyalg RSA -keysize 2048 -validity 2 -dname 'CN=DISPOSABLE Cortex checker fixture' \
  -storepass:env CORTEX_STORE_PASSWORD -keypass:env CORTEX_KEY_PASSWORD >/dev/null 2>&1
keytool -exportcert -keystore "$tmp/fixture.p12" -alias droidcortex-release \
  -storepass:env CORTEX_STORE_PASSWORD -file "$tmp/public.der" >/dev/null 2>&1
export CORTEX_KEYSTORE_BASE64
CORTEX_KEYSTORE_BASE64="$(base64 -w0 "$tmp/fixture.p12")"
reject() {
  if bash "$tmp/tools/check_cortex_signer.sh" > "$tmp/diagnostic.log" 2>&1; then
    echo "Unexpected acceptance: $1" >&2; exit 1
  fi
  echo "CORTEX_SIGNER_REJECTED $1"
}
reject missing-owner-pin
sha256sum < "$tmp/public.der" | cut -d' ' -f1 > "$tmp/signing/production-certificate.sha256"
saved="$CORTEX_KEYSTORE_BASE64"
CORTEX_KEYSTORE_BASE64='not valid base64'
reject malformed-input
CORTEX_KEYSTORE_BASE64="$saved"
bash "$tmp/tools/check_cortex_signer.sh" > "$tmp/diagnostic.log" 2>&1
grep -Fq 'DroidCortex owner identity verified:' "$tmp/diagnostic.log"
echo CORTEX_SIGNER_MATCH_AND_PRIVATE_PROOF_OK
printf '%064d\n' 2 > "$tmp/signing/production-certificate.sha256"
reject wrong-certificate
sha256sum < "$tmp/public.der" | cut -d' ' -f1 > "$tmp/signing/production-certificate.sha256"
keytool -importcert -noprompt -alias droidcortex-release -keystore "$tmp/public-only.p12" -storetype PKCS12 \
  -storepass:env CORTEX_STORE_PASSWORD -file "$tmp/public.der" >/dev/null 2>&1
CORTEX_KEYSTORE_BASE64="$(base64 -w0 "$tmp/public-only.p12")"
reject certificate-without-private-entry
echo 'CORTEX_SIGNER_SYNTHETIC_TESTS_PASS (disposable fixture keys only)'
