# Genesis stable release procedure

The owner has authorized a full v1.0.0 Genesis baseline, not a prerelease. No public
tag/release may be created before the permanent owner-controlled identity is
configured and independently verified. No disposable identity may be promoted.

## Owner identity setup

Follow [OWNER_SIGNING.txt](OWNER_SIGNING.txt) on the trusted Windows computer.
Generate/retain the permanent PKCS12 key, store passwords privately, and test two
encrypted offline backups. Never paste key bytes, passwords or Base64 into chat.
Supply only the public DER certificate SHA-256 for
`signing/production-certificate.sha256`. The owner directly provisions these
environment-scoped secrets in GitHub Settings → Environments → release:

- `CORTEX_KEYSTORE_BASE64`
- `CORTEX_STORE_PASSWORD`
- `CORTEX_KEY_PASSWORD`

Alias: `droidcortex-release`. The environment requires the owner reviewer, disables
administrator bypass and permits main only. GitHub is an automation copy; the owner
and encrypted offline backups remain permanent custodians.

## Qualified unsigned payload

Each main-push qualification builds the release variant and runs JVM, native host
and Android emulator tests with a disposable fixture identity.
`cortex-unsigned-release` retains the original Gradle unsigned APK, its SHA-256,
source commit/run ID, fixture certificate fingerprint and exact source archive.
It contains no production key. Native, Android and the complete synthetic packaging
rehearsal jobs must succeed; PR, failed, canceled,
other-repository and stale-source qualification runs fail the production gate.

After committing the owner's public certificate pin, allow that exact main commit
to qualify. Main remains frozen except for release preparation; no feature work
continues before owner testing and the next directive.

## Owner-reviewed stable workflow

Run **Owner-approved stable Genesis release** from main with its exact SHA,
successful main-push qualification run ID, confirmed tested offline backups and
literal `PUBLISH_GENESIS_V1`. The preflight checks the pin and source/run binding.
The protected publication job waits for owner environment approval. Do not dispatch
this workflow with missing signing configuration.

After approval, it validates the source ZIP, unsigned SHA/manifest/ABI/notices and
fixture certificate. `keytool` proves the pinned certificate and usable private
entry. Only the signing step receives the secrets; passwords use environment
references and restricted temporary private files are removed before packaging.
Nothing falls back to a debug signer.

Independent checks require a certificate distinct from the runtime fixture,
reject debuggable/incorrect-package APKs, verify the cryptographic signature,
enforce ARM64 native/16 KiB ZIP and ELF alignment and compare application ZIP
payload bytes to the qualified unsigned input. Only signature metadata may differ.
Results and exact source/run/hash provenance accompany native/Android/JVM evidence.

The workflow refuses an existing v1.0.0 release/tag or a changed main. Only after
all checks pass does it stage complete assets and publish **v1.0.0 Genesis** with
`draft=false`, `prerelease=false` and latest status. No debug/instrumentation APK is
included. Upload failure leaves a draft for explicit review rather than a partial
public stable release; existing assets are never clobbered.

## Baseline handoff

Verify downloaded APK checksums and the public certificate pin. Install alongside
NYX; never clear/uninstall legacy data. A differently signed test DroidCortex cannot
be upgraded directly; use supported export/import and separate profiles as needed.
Follow PIXEL_FOLD_ACCEPTANCE.md, report test results and provide the next directive.
The campaign stops after stable delivery; physical capabilities need real evidence.
