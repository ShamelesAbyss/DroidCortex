<div align="center">

<img src="brand/droidcortex-genesis.svg" alt="DroidCortex AI — Genesis mobile intelligence workstation" width="100%">

[![Genesis](https://img.shields.io/badge/GENESIS-1.0.0%20candidate-76c9a5?style=flat-square)](https://github.com/ShamelesAbyss/DroidCortex/pull/1)
[![Android](https://img.shields.io/badge/ANDROID-API%2026%2B-8bcba0?style=flat-square&logo=android&logoColor=white)](app/build.gradle.kts)
[![Kotlin](https://img.shields.io/badge/STACK-Kotlin%20%2B%20JNI-80b9ef?style=flat-square&logo=kotlin&logoColor=white)](app)
[![Qualification](https://img.shields.io/badge/GENESIS%20BRANCH-CI%20passed-71c6ac?style=flat-square)](https://github.com/ShamelesAbyss/DroidCortex/actions/runs/49090599488)
[![License](https://img.shields.io/badge/LICENSE-Apache%202.0-708b9e?style=flat-square)](LICENSE)

**Your device. Your models. Your intelligence.**

[Workstation](#the-mobile-workstation) · [Cortex Engine](#cortex-engine--local-by-design) · [Genesis evidence](#genesis--engineering-in-progress) · [Build](#build--test) · [Heritage](#heritage)

</div>

---

## Intelligence, without a mandatory server

DroidCortex AI is an independent Android-native local intelligence workstation descended from [NYX](https://github.com/ShamelesAbyss/Nyx). Its Cortex Engine brings user-imported GGUF models into a Kotlin/Compose application through JNI and pinned llama.cpp. Local inference does not require a cloud account, root, Termux or Ollama. Optional provider connections remain available under explicit user control.

The objective is a pocket-sized AI workspace with model management, conversations, tools, authorized objectives, artifact handling, adaptive layouts and transparent performance measurements.

| Installation identity | Native ABI | Minimum Android | Development version |
| :---: | :---: | :---: | :---: |
| `com.droidcortex.ai` | ARM64-v8a | API 26 | **1.0.0 · Genesis** |

> **Development status:** There is no published DroidCortex production release or production signing identity yet. Main contains the independent product foundation; the newer Cortex improvements below are in [PR #1](https://github.com/ShamelesAbyss/DroidCortex/pull/1), qualified at [`e1dbded`](https://github.com/ShamelesAbyss/DroidCortex/commit/e1dbded6daa7e82264dc036473ca5bbba5198b9d). They are not merged into main. Test APKs are not production releases.

## The mobile workstation

Nine retained navigation destinations provide a single workspace for local AI. The historical PRISM emulator captures below document the inherited UI, not the current DroidCortex build or a physical Fold device.

<table>
<tr><td width="33%" align="center"><img src="docs/prism/emulator-acceptance/01-chat-360x640.png" alt="Historical PRISM chat capture" width="220"><br><b>Chat</b><br>Conversations and inference</td><td width="33%" align="center"><img src="docs/prism/emulator-acceptance/02-models-360x640.png" alt="Historical PRISM models capture" width="220"><br><b>Models</b><br>Model management</td><td width="33%" align="center"><img src="docs/prism/emulator-acceptance/08-performance-360x640.png" alt="Historical PRISM performance capture" width="220"><br><b>Performance</b><br>Inference observatory</td></tr>
<tr><td align="center"><img src="docs/prism/emulator-acceptance/03-agents-360x640.png" alt="Historical PRISM agents capture" width="220"><br><b>Agents</b></td><td align="center"><img src="docs/prism/emulator-acceptance/04-autonomy-360x640.png" alt="Historical PRISM autonomy capture" width="220"><br><b>Autonomy</b></td><td align="center"><img src="docs/prism/emulator-acceptance/05-arsenal-360x640.png" alt="Historical PRISM arsenal capture" width="220"><br><b>Arsenal</b></td></tr>
<tr><td align="center"><img src="docs/prism/emulator-acceptance/06-gateways-360x640.png" alt="Historical PRISM gateways capture" width="220"><br><b>Gateways</b></td><td align="center"><img src="docs/prism/emulator-acceptance/07-workflows-360x640.png" alt="Historical PRISM workflows capture" width="220"><br><b>Workflows</b></td><td align="center"><img src="docs/prism/emulator-acceptance/09-settings-360x640.png" alt="Historical PRISM settings capture" width="220"><br><b>Settings</b></td></tr>
</table>

### Foldable by design

<img src="docs/prism/emulator-acceptance/10-expanded-rail-1000x800.png" alt="Historical expanded-window emulator capture with navigation rail" width="100%">

The inherited adaptive interface supports compact and expanded windows, navigation rails and accessibility text scaling. Physical Pixel Fold / GrapheneOS acceptance remains an explicit separate gate. [Read the device acceptance checklist](https://github.com/ShamelesAbyss/DroidCortex/blob/e1dbded6daa7e82264dc036473ca5bbba5198b9d/docs/PIXEL_FOLD_ACCEPTANCE.md).

## Cortex Engine · Local by design

<img src="brand/cortex-request-path.svg" alt="Four architecture layers: Android workspace, Cortex control, native runtime, local compute" width="100%">

The native CPU engine owns inference sessions through a bounded serialized worker. The Android layer owns storage, UI, permissions and orchestration; JNI bridges to the numerical runtime. Model switching unloads existing weights before admitting a replacement. Cancellation epochs prevent obsolete requests from affecting newer sessions.

### Genesis improvements under review

| System | Engineering change |
| :--- | :--- |
| **Native generation** | Fresh installations default to offline Cortex on the Genesis branch. Real GGUF inference, resident CPU thread retuning and request cancellation/recovery. |
| **Structured output** | Upstream GBNF JSON-object grammar plus bounded strict Kotlin validation. Rejects duplicate keys, truncated or trailing data and loose syntax. |
| **Context integrity** | Actual chat-template tokenization, reserved output space and explicit oversized-prompt refusal instead of silent system-instruction loss. |
| **Memory admission** | Weight residency, padded FP16 KV, dimension-scaled attention scores, activations, logits and backend reserve. Unknown layouts fail closed. |
| **Device protection** | Critical memory-pressure cancellation/unload, API 29+ critical thermal cancellation, battery and thermal ceilings at request boundaries. |
| **Observatory** | Repeated checksum-identified trials, actual native prefill/decode counters, prefix reuse, sampling time, time to first token and observed process PSS. |
| **Portable transfer** | Reviewed SAF archive imports with strict limits, checksums, transactional remapping, idempotence and preservation of existing edits. |

[Full Genesis implementation record](https://github.com/ShamelesAbyss/DroidCortex/blob/e1dbded6daa7e82264dc036473ca5bbba5198b9d/docs/GENESIS.md) · [Native inference design](docs/NATIVE_INFERENCE.md) · [Candidate release notes](https://github.com/ShamelesAbyss/DroidCortex/blob/e1dbded6daa7e82264dc036473ca5bbba5198b9d/RELEASE_NOTES_v1.0.0.md)

Structured JSON and reasoning delimiters do **not** authorize native tool execution. Native schema/tool capability remains false pending explicit model, schema and permission qualification.

## Genesis · Engineering in progress

The active Genesis PR contains **14 commits, 63 changed files, 1,396 additions and 109 deletions** at the pinned review commit. The exact-commit qualification run completed successfully on both jobs.

| Evidence | Verified scope |
| :--- | :--- |
| [Native host job](https://github.com/ShamelesAbyss/DroidCortex/actions/runs/49090599488) | Real GGUF JNI, cancellation, recovery, paired CPU comparison |
| [Android emulator job](https://github.com/ShamelesAbyss/DroidCortex/actions/runs/49090599488) | Built ARM64 debug/test/non-debuggable fixture APKs; Android 11 with ARM64 translation; runtime evidence retained |
| [Host cognition probe](https://github.com/ShamelesAbyss/DroidCortex/blob/e1dbded6daa7e82264dc036473ca5bbba5198b9d/RELEASE_NOTES_v1.0.0.md) | Qwen2.5-1.5B Q4_K_M passed four fixed arithmetic, instruction, extraction and JSON tasks; not general reasoning qualification |
| [Signing boundary](https://github.com/ShamelesAbyss/DroidCortex/blob/e1dbded6daa7e82264dc036473ca5bbba5198b9d/docs/GENESIS.md#signing-boundary) | Synthetic signer-check tests and owner-only production identity gate |
| [Model fixtures](https://github.com/ShamelesAbyss/DroidCortex/blob/e1dbded6daa7e82264dc036473ca5bbba5198b9d/docs/models/fixtures.json) | Pinned model qualification inputs |

### Qualification artifacts — test only

| Artifact | Download |
| :--- | :--- |
| Disposable-signed test APKs | [Genesis test APK bundle](https://github.com/ShamelesAbyss/DroidCortex/actions/runs/49090599488/artifacts/16666971200) |
| Native host evidence | [Cortex evidence bundle](https://github.com/ShamelesAbyss/DroidCortex/actions/runs/49090599488/artifacts/16666700514) |
| Android runtime evidence | [ARM translation evidence](https://github.com/ShamelesAbyss/DroidCortex/actions/runs/49090599488/artifacts/16666604142) |

Actions artifacts may expire or require GitHub sign-in. These packages are disposable-signed and intended for an isolated test device/profile. They do not upgrade NYX or guarantee compatibility with a future owner-signed DroidCortex install. Preserve any test data you need before changing signing identities.

### Backend qualification

| Path | Status at Genesis review |
| :--- | :--- |
| ARM64 baseline NEON CPU | Implemented; host and translated emulator evidence |
| Resident thread retuning | Implemented; real GGUF host tests |
| JSON grammar and strict validation | Implemented; host and emulator qualification |
| Vulkan / OpenCL / NPU | Not enabled or qualified |
| KleidiAI / advanced ISA dispatch | Investigated; disabled |
| Quantized KV / flash attention | FP16 KV; flash disabled |
| Speculative decoding | Not enabled |
| Native schema/tool execution | Capability false |
| Physical Fold performance, thermal endurance, energy | Not measured/qualified |

The observatory distinguishes estimated admission memory from observed process PSS. It does not infer peak RAM, energy consumption or phone tokens per second from host benchmarks. Historical NYX test results are not new DroidCortex device evidence.

## Privacy, permissions & portability

Native inference is local. Optional network providers and tools are separate pathways and may communicate with external services if configured. User authorization, capability checks and cancellation boundaries remain important even when the model runs offline.

Genesis portable archives use Android's Storage Access Framework; conversations are reviewed and imported as data, not trusted system instructions or tool evidence. Credentials, grants, active objectives, provider connections, model paths and workspace files are excluded. Archives contain private conversation text and are **not encrypted**; checksums detect corruption, not trusted authorship.

A legacy NYX installation must provide a compatible export or an already available legitimate backup. DroidCortex cannot recover another app's inaccessible private data or bypass Android signing. The independent app ID permits coexistence; no uninstall, root or data clearing is required by this project.

## Build & test

Clone the repository for the main foundation or check out the exact Genesis branch commit for the reviewed candidate.

```sh
git clone https://github.com/ShamelesAbyss/DroidCortex.git
cd DroidCortex
# Optional: inspect the pinned Genesis candidate
git checkout e1dbded6daa7e82264dc036473ca5bbba5198b9d
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

On Windows use `gradlew.bat`. The repository specifies **JDK 21**, Gradle wrapper **9.3.1**, Android SDK **37**, Build Tools **36.0.0**, NDK **28.2.13676358** and CMake **3.22.1**. The native application ABI is ARM64. Consult [BUILD.md](BUILD.md) for setup and [Android compatibility](docs/ANDROID_COMPATIBILITY.md) for inherited platform details.

Ordinary CI uses disposable test signing and read-only permissions. Production requires the owner's permanent key, certificate pin and explicit release approval; no production signing material is present in ordinary CI. See the [owner signing guide](https://github.com/ShamelesAbyss/DroidCortex/blob/e1dbded6daa7e82264dc036473ca5bbba5198b9d/docs/OWNER_SIGNING.txt).

## Next horizons

The immediate priorities are review and integration of Genesis, owner signing, physical ARM64 acceptance, real-device inference measurements and reliable mobile lifecycle testing. Hardware acceleration, broader model qualification and stronger native tool support require separate evidence.

A possible future research bridge is [Quantum Morph Laboratory](https://github.com/ShamelesAbyss/Quantum-Morph-Laboratory): a dedicated mobile QMF runtime could investigate smaller compressed models on Android. **QMF loading is not implemented or qualified in DroidCortex today**; GGUF is the current model format. Any new engine would need numerical parity, memory budgeting, compatibility and physical-device qualification.

## Heritage

DroidCortex preserves the inherited NYX Git history, Eclipse artwork, licensing, third-party notices and dedication. Kotlin/JNI namespaces remain `com.nyx.ai` for implementation continuity, while the Android installation identity is independent.

[Original NYX](https://github.com/ShamelesAbyss/Nyx) · [Changelog](CHANGELOG.md) · [Third-party notices](THIRD_PARTY_NOTICES.md) · [Engineering standards](ENGINEERING_STANDARDS.md) · [Brand archive](brand/README.md)

<div align="center">
<img src="brand/droidcortex-sigil.svg" width="84" alt="DroidCortex circuit sigil">
<p><em>Local compute. Measured intelligence. Your device, your control.</em></p>
</div>

---

### In Loving Memory of Ashlan Haley Rapponotti

*June 21, 2003 – November 13, 2026*

For the beautiful woman who listened to my passions, believed in me, and made my world a happier place simply by being part of it.

Every creation, every discovery, and every milestone reached carries a piece of my heart dedicated to you.

**Forever loved. Forever missed. Forever remembered.** 💜
