# Pixel 10 Pro Fold / GrapheneOS owner qualification

Record pass/fail/not-tested with exact APK/source SHA, certificate, model hash, GGUF
architecture/quantization, device/OS build, Android page size, thermal state, battery,
context, threads and requested/actual backend. Emulator timings are not phone timings.

1. Retain legacy NYX installed and backed up by supported means. Install DroidCortex
   as com.droidcortex.ai alongside it. A disposable test APK is not the future permanent
   identity; use a separate test device/profile if avoiding future test-app data migration.
   Do not uninstall or clear NYX. Confirm both icons/apps and separate private state.
2. Verify the APK hash, certificate class, non-debuggable release manifest, ARM64
   libraries and 16 KiB ELF/APK alignment. Record actual `getconf PAGE_SIZE` if using
   owner-authorized ADB; alignment alone does not establish 16 KiB runtime behavior.
3. In airplane mode import an authorized checksum-pinned instruct GGUF through SAF.
   Load, generate, stop during prefill/decode, retry, switch model, reject an oversized
   context, unload and reload. Confirm no canceled text resumes and no cloud fallback.
4. Run Observatory with consent from a cool device above 20% battery, saver off.
   Record all raw trials, task failures and native timing counters. Export JSON/CSV;
   inspect for private text/paths/secrets. Repeat matching before/after workloads.
   PSS is a process observation, not model allocation or peak/energy measurement.
5. Exercise critical memory/thermal handling only with OS-provided safe conditions or
   documented test hooks; never disable protections or intentionally overheat the device.
   Record sustained throughput and real thermal/battery observations separately.
6. Visit all nine destinations, cover/inner/cover, rotation, IME, large text, TalkBack,
   background/foreground, process restart and canceled objective recovery. No indefinite
   wake locks, hidden restart or replay of mutating tasks is acceptable.
7. Portable data: export an approved disposable conversation, preview/import, repeat
   import, edit imported title and repeat. Existing edits must survive; malformed,
   duplicate-ID, oversized and corrupt archives must fail without partial import.
   Confirm objective summaries do not create runnable objectives or transfer grants.
8. Test optional Termux/PRoot/Ollama separately with narrow approval; absence must
   not affect Cortex native inference. Regrant provider/workspace permissions explicitly.

Production signing, broader models, native tool reliability and physical GPU performance
remain separate gates. Keep negative results; do not convert a missed test into a pass.
