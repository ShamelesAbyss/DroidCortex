# Genesis merged-source security review

Reviewed source: `eb9595459361a287d4c3f54967d12e79e6bd5229`, merging the qualified
`e1dbded` engine with the newer `35c94ed` branding. A read-only snapshot of the
complete tracked tree was inventoried (4,728 files). This was a risk-based Standard
source audit by one reviewer, not a claim that every vendor file was manually
audited, a formal proof, an independent second review or a runtime exploit test.

No reportable vulnerability was established in the inspected controls:

- Android exported components and explicit Termux callback authority.
- Bounded portable archive parsing, SAF preview/approval and data-only imports.
- Model-tool authorization, structured command catalog and network/DNS/redirect guards.
- Private artifact confinement, digest verification and owner-selected handoff.
- GGUF import ownership, JNI bounds and native session/cancellation wrappers.
- Exact-source qualification, private signing custody and stable publication gates.

Source anchors include `AndroidManifest.xml:21-59`, `migration/PortableArchive.kt:17-79`,
`migration/PortableTransfer.kt:40-78`, `terminal/TerminalAgentTools.kt:128-210`,
`network/NetworkTransportGuard.kt:15-69`, `workbench/WorkbenchStore.kt:304-353`,
`nativeinference/NativeSessionRuntime.kt:67-110,229-265`, `cpp/nyx_jni.cpp:48-83`,
`tools/stable_release.py`, `tools/sign_owner_release.sh` and the protected stable
workflow. Application anchors are relative to `app/src/main/java/com/nyx/ai/`
unless otherwise stated. Source snapshots/canonical local audit evidence retain
the full boundary reasoning and caveats.

Gitleaks 8.30.1 scanned 111.25 MB of merged source with full redaction and returned
the same eight previously reviewed fixture/vendor false positives: four fixed
Kotlin test references, one upstream test input, one localhost curl example and
two xxhash expressions. No new production credential finding was identified.
This bounded scan is not proof that every possible secret representation is absent.

The follow-up packaging rehearsal is read-only against repository credentials:
it uses only disposable synthetic keys, produces no public assets/tags, checks all
six stable delivery files/checksums and discards its temporary keys/APKs. Its
qualification job is additionally required before production promotion.

Permanent owner identity/backups, environment approval and physical hardware tests
remain separate gates. The audit did not access or validate private credentials,
test a physical device, or exhaustively audit pinned upstream parsers/numerical
kernels. Use trusted, licensed GGUFs; upstream documents additional isolation for
hostile models. Native JSON or reasoning text does not grant tool authority.
