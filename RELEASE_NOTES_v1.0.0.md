# DroidCortex v1.0.0 | Genesis

The first independent DroidCortex baseline brings the preserved NYX workstation
and Operation Singularity engineering into **Cortex Engine**, an Android-native
offline GGUF runtime. Kotlin/Compose owns the application; ARM64 NDK/JNI and pinned
llama.cpp own numerical inference. Termux, Ollama and network providers are optional.

## Installation and release identity

- Application: **DroidCortex AI**, package `com.droidcortex.ai`.
- Version **1.0.0**, Android versionCode **1**, minimum Android **8.0 / API 26**.
- ARM64-v8a APK with 16 KiB ZIP and native ELF alignment.
- The stable release asset is a **non-debuggable production release APK**, signed
  with the permanent owner-controlled certificate. It is published only after
  protected owner review and independent certificate/package verification.
- Certificate SHA-256, exact source commit, qualification run and APK SHA-256 are
  recorded in the accompanying provenance and verification assets.

DroidCortex installs alongside legacy NYX. It cannot update NYX because both the
installation identity and signing lineage are independent. Do not uninstall or
clear NYX to install this release. Earlier disposable-signed DroidCortex test builds
also cannot be updated by a differently signed production APK: preserve their data
with supported exports and use a separate profile when needed. No automatic
uninstall, signature bypass or private-data extraction is performed.

## Cortex Engine

- Fresh installations default to local native inference, without a required server.
- Resident thread-policy changes retain loaded weights and context; model switches
  unload the old session before admitting replacement weights.
- A bounded worker, request epochs, cancellation fences and residency leases
  prevent stale generation and calibration cleanup from reviving evicted models.
- Native JSON-object GBNF sampling is followed by bounded strict Kotlin validation,
  rejecting duplicate keys, truncation, trailing data and loose JSON syntax.
- Chat templates use actual tokenization and reserved output space; oversized
  prompts fail explicitly instead of silently discarding system instructions.
- Memory admission accounts conservatively for weights, padded FP16 KV, attention
  matrices, batch activations, logits and backend/system reserves.
- Android critical memory and thermal handling cancels safely; manual/adaptive
  thread policies respect thermal, battery and battery-saver ceilings.

## Offline Intelligence Observatory

Performance adds checksum-identified opt-in calibration, warmup and repeated trials,
median selection, TTFT, synchronized native prefill/decode counters, sampling time,
prefix reuse and observed process PSS. Four independently graded fixed arithmetic,
instruction, extraction and JSON cases provide narrow quality checks. Explicit
JSON/CSV exports omit prompts, responses, credentials, model paths and device
fingerprints. No automatic benchmark upload is performed.

PSS observations are not true peak/model-only memory. Unknown sensors remain
unknown; battery energy, sustained phone throughput and thermal endurance are not
inferred from host timings.

## Workstation, portability and heritage

Chat, Models, Agents, Autonomy, Arsenal, Gateways, Workflows, Performance and Settings
remain available with adaptive layouts, accessibility, artifact handling, optional
providers and permission-bound tools/objectives. Genesis adds a custom cortex/circuit
identity while preserving inherited Eclipse artwork and Ashlan's memorial.

Settings → Advanced provides SAF portable export, import preview and explicit
approval. Strict bounded archives use checksums, transactional ID remapping and
idempotent imports without overwriting edited records. Imported system/tool content
becomes explicitly untrusted history. Objective/settings summaries remain archival
data; executable state, grants, credentials, provider connections, model paths and
workspace files are excluded. Workspace Save as and GGUF reimport remain separate
owner actions. Archives contain private plaintext; protect them accordingly.

An installed legacy NYX must offer a compatible export, or the owner must already
have a legitimate backup. The successor cannot recover inaccessible legacy data.

## Qualification and measured performance

The preserved engine commit `e1dbded6daa7e82264dc036473ca5bbba5198b9d` passed
**1,291 JVM tests in 144 suites** with no failures, errors or skips, **14 Android
UI/fold/migration tests**, and **four native/model-repository tests**, including
offline real GGUF load, streaming, cancellation, reuse and unload in the
non-debuggable release variant under Android 11 x86_64 ARM64 translation.
The merged release commit must pass its own exact-source qualification; its run
and final results are recorded in release provenance and the verification archive.
Production signing changes the signature, not the independently compared qualified
application payload. Emulator acceptance is not physical ARM64 performance.
The complete six-asset packaging/checksum path is also rehearsed using a separate
disposable synthetic identity and actual completed test evidence; no rehearsal
key or APK is promoted or published.

Paired Linux x86_64 host trials against inherited session behavior at NYX
`633ba94` measured median thread transitions **58.868 → 0.026 ms**, TTFT
**58.207 → 7.344 ms**, and generation **284.195 → 224.954 ms**. One warmup and five
trials at each of two/four threads used the same pinned SmolLM2 fixture and warm
prefix. Control-first ordering, cache reuse and scheduling can bias results; these
numbers establish neither phone/GPU speedup nor tail latency. Raw trials accompany
qualification evidence. A pinned Qwen2.5-1.5B Q4_K_M host probe passed four exact
fixed tasks; it does not establish general reasoning or tool reliability.

Earlier disk-capacity, dependency-resolution and ADB staging failures remain
negative historical results. They were corrected and are not counted as passes.

## Scope and remaining limits

The verified baseline uses ARMv8 NEON CPU kernels, FP16 KV and no flash attention.
Vulkan/OpenCL/NPU, multi-ISA KleidiAI, quantized KV, speculative decoding and native
schema/tool execution are not enabled or qualified. JSON syntax and model prose
never grant tool authority. Physical Pixel 10 Pro Fold/GrapheneOS, sustained thermal,
energy, endurance and broader model qualification remain owner test gates. See
`docs/PIXEL_FOLD_ACCEPTANCE.md`. No byte-identical unsigned APK reproducibility
claim is made; source inputs and unsigned payload hashes are recorded exactly.

## Release contents

`DroidCortex-v1.0.0.apk`, complete `DroidCortex-Source-v1.0.0.zip`,
`DroidCortex-v1.0.0-PROVENANCE.json`, `DroidCortex-v1.0.0-VERIFICATION.zip`, these
release notes and `DroidCortex-v1.0.0-SHA256SUMS.txt`. There are no debug or
instrumentation APKs among the stable release assets, and no production signing
credentials in source, logs or artifacts.

Genesis is the owner-testing baseline. Further development waits for the owner's
test results and next explicit directive. Original NYX history, licenses,
third-party notices, Eclipse artwork and the memorial dedication remain preserved.
