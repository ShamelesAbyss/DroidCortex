# Genesis engineering record

Inherited baseline: NYX main 633ba94e6152692829474fb7b8a971a735306b9b.
Singularity: e4e0385b8446e3d0da7cbfbc3f7da0b6db68d907 (latest milestone not qualified at freeze).
Engine pin: 09338b85e8b230742fa56f93a1d9f0bf006ca2d3. No vendored kernel changes.

Fresh installs default to Cortex native inference, without a server connection. Saved provider choices remain explicit.
Identity is now com.droidcortex.ai; Kotlin/JNI namespaces remain stable. New key
cannot update NYX. Original repository, keys, releases and installed data are untouched.
Archived workflows are documentation; successor ordinary CI must use no production secrets.

Qualification in progress. No physical Pixel Fold, GPU, sustained thermal, energy,
or production signing claim. Historical host results are not current Android results.


## Cortex Engine implementation

The request route remains Compose → NyxViewModel/InferenceOptions → native provider
→ NativeRuntime/NativeSessionRuntime → NativeBindings → nyx_jni → Session → llama.cpp.
One coroutine worker and explicit request-epoch/cancellation fences own the native
session. Kotlin retains storage, permissions, orchestration and UI ownership.
Weights/context remain resident during thread-policy changes; queued old requests
are invalidated by Stop. Model switches unload before admission to avoid double weights.

Native JSON-object mode installs the pinned upstream GBNF sampler before sampling.
Strict bounded Kotlin validation rejects truncated JSON, duplicate keys, loose parser
syntax and trailing content. JSON syntax is not schema authorization or tool authority;
native function/tool capability stays false pending model/schema/permission qualification.
Reasoning delimiters are model output, never authorization. Context uses actual template
tokenization, reserves bounded output, and refuses oversized prompts without silently
dropping system instructions. No guessed chat-template fallback is introduced.

The non-flash CPU memory estimate includes full weight-file residency, padded FP16 KV,
256 MiB backend reserve, dimension-scaled attention-score matrices, batch activations
and logits. It is deliberately conservative, not peak allocation or a guarantee.
Available OS memory already excludes the current process footprint; admission additionally
reserves a system margin. Unknown attention layouts fail closed. Actual process PSS is
sampled separately and labeled as an observation, not model-only or peak RAM.

Native timings count actual prompt/reused/evaluated tokens, synchronized prefill and
decode calls, sampling time and reusable token positions. Final emitted tokens that
were not decoded are excluded from decode counters. Tokenization, sampling, callbacks
and warm-prefix effects are separated in definitions. No energy estimate is fabricated.

Android ComponentCallbacks2 cancels and safely unloads under critical memory pressure;
UI_HIDDEN alone does not cancel explicit background work. API29+ critical thermal
signals cancel native work. Manual and adaptive thread requests obey thermal/battery/
battery-saver ceilings at the next request boundary; native worker ownership remains
serialized. API26 remains supported. Physical lifecycle/thermal acceptance is separate.

## Observatory and migration

Performance contains checksum-identified opt-in warmup/repeated CPU trials, median
selection, TTFT, evaluated prefill/decode counters and process PSS observations.
Four fixed arithmetic/instruction/extraction/JSON tasks are independently graded.
Reports omit prompts, output text, model paths, credentials and device fingerprint.
JSON/CSV exports are explicit user actions; no automatic network reporting exists.
These small fixed tasks are not a general reasoning or tool-reliability qualification.

Settings → Advanced offers a bounded, versioned, checksum-validated portable archive
through SAF. Reviewed imports remap IDs, transact through Room, are idempotent, and
never overwrite edited existing records. Conversations remain data. Imported system/tool messages are explicitly labeled as untrusted history and stored as user messages; the archive cannot create a trusted system role or tool evidence. Objective/settings
summaries are archived as conversations, not activated execution state. Credentials,
grants, leases, provider connections, model paths and workspace files are excluded.
Workbench Save as and GGUF reimport remain explicit separate user operations.
Archives contain private conversation text and are not encrypted; the UI discloses
this before export. Checksums detect corruption, not a trusted archive author.

The installed legacy NYX must already offer a compatible export or the owner must
possess a legitimately obtained backup. The successor cannot add an exporter to that
installed app without its old signer and cannot read its inaccessible private data.
No root, signature bypass, uninstall or data clearing is part of migration.

## Backend qualification matrix

| Capability | Current implementation | Qualification boundary |
| --- | --- | --- |
| ARM64 CPU, baseline ARMv8 NEON | Bundled JNI/NDK llama.cpp | APK/instrumentation checks plus owner hardware acceptance |
| Resident CPU retuning | In-place serialized thread update | Real GGUF host replay and paired benchmark |
| JSON object grammar | Native GBNF plus strict Kotlin validation | Real GGUF host; Android suite checks same path |
| Native schema/tools | Capability remains false | No tool-execution reliability claim |
| Vulkan/OpenCL/NPU | Not enabled | No attached physical device/driver qualification |
| KleidiAI/dotprod/i8mm dispatch | Investigated, default off | Current single baseline CPU build lacks qualified multi-ISA dispatch; no unsafe global flags |
| Quantized KV / flash attention | FP16 KV, flash disabled | Memory/correctness/per-model testing required before enabling |
| Speculative decoding | Not enabled | No mobile memory/thermal/net-benefit evidence |

KleidiAI in this upstream uses additional downloaded/pinned code and distinct quantization
coverage; integration must retain its license/notices and an actual baseline fallback.
Turning on a CMake flag alone would not qualify runtime ISA safety or improve model
reasoning. Vulkan feature presence is not compute/backend/driver qualification.
The Cortex CPU path remains offline and independent of Termux/Ollama/cloud services.

## Signing boundary

The public repository has a protected release environment with owner reviewer,
administrator bypass disabled and main-only deployment policy. No production secrets
or public certificate pin have been installed. The owner alone generates the permanent
key and encrypted offline backups (docs/OWNER_SIGNING.txt). Ordinary CI uses scoped
disposable fixture keys and contents:read. The manual owner-identity workflow verifies
a pinned certificate and usable private entry but builds/uploads/publishes nothing.
There is no automatic production signing or release promotion.
