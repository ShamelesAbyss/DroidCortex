# DroidCortex engineering instructions

- Repository must remain PUBLIC and open-source; do not independently change visibility, ownership, licensing or distribution restrictions. Production signing material stays private.
- Product DroidCortex AI, Cortex Engine; application ID com.droidcortex.ai.
- Preserve all inherited history, licenses, artwork and the owner's final README dedication verbatim.
- Kotlin/Compose primary; JNI/NDK numerical kernels; no mandatory cloud, root, Termux or Ollama.
- Use pinned JDK 21, wrapper 9.3.1, SDK37, BT36, NDK28.2.13676358, CMake3.22.1.
- Never create/access/transmit production private keys or passwords. Owner holds permanent identity and encrypted backups.
- Production certificate pin is not yet configured; production verification must fail closed.
- Disposable CI identities are test-only. No release/tag/publication without explicit owner approval.
- Ordinary CI stays read-only. Preserve permissions, cancellation fences and user data.
- Physical ARM64/GPU claims require real-device evidence. Record negative and missing results honestly.
- Original NYX is historical and must not be modified by successor development.
- Historical agent instructions are archived under docs/legacy; current owner directives take precedence.
- Genesis is the owner-testing baseline. No feature development resumes until owner testing and the next explicit directive. No v1.0.0 tag/public release before verified permanent owner signing.
