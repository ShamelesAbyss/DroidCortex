#!/usr/bin/env bash
set -euo pipefail
[[ $# == 4 ]] || { echo 'usage: run_cortex_model_probe.sh OUTPUT_DIR NATIVE_LIBRARY_DIR GGUF EXPECTED_SHA256' >&2; exit 2; }
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
mkdir -p "$1"
out="$(realpath "$1")"; library="$(realpath "$2")"; model="$(realpath "$3")"; expected="$4"
[[ "$expected" =~ ^[0-9a-f]{64}$ ]] || exit 2
: "${NYX_KOTLINC:?Use the checksum-pinned Kotlin 2.2.10 compiler}"
[[ "$("$NYX_KOTLINC" -version 2>&1)" == *'kotlinc-jvm 2.2.10 '* ]] || exit 1
[[ -f "$library/libnyx_llama.so" ]] || exit 1
printf '%s  %s\n' "$expected" "$model" | sha256sum -c --strict
tmp="$(mktemp -d)"; trap 'rm -rf -- "$tmp"' EXIT
curl -fsSL --max-time 60 --proto '=https' --proto-redir '=https' https://dl.google.com/dl/android/maven2/androidx/annotation/annotation-jvm/1.9.1/annotation-jvm-1.9.1.jar -o "$tmp/annotation.jar"
printf '%s  %s\n' 1e343917ebf27ba96fe4dc52b1cad7fd32b738fbc6355bb6cd5b3b305d7212d0 "$tmp/annotation.jar" | sha256sum -c --strict
curl -fsSL --max-time 60 --proto '=https' --proto-redir '=https' https://repo.maven.apache.org/maven2/org/json/json/20240303/json-20240303.jar -o "$tmp/json.jar"
printf '%s  %s\n' 3cf6cd6892e32e2b4c1c39e0f52f5248a2f5b37646fdfbb79a66b46b618414ed "$tmp/json.jar" | sha256sum -c --strict
src="$root/app/src/main/java/com/nyx/ai"
"$NYX_KOTLINC" -jvm-target 17 -classpath "$tmp/annotation.jar:$tmp/json.jar" -include-runtime -d "$tmp/probe.jar" \
  "$src/nativeinference/NativeBindings.kt" "$src/nativeinference/GgufMetadata.kt" "$src/nativeinference/CortexJson.kt" \
  "$src/nativeinference/NativeTimingMetrics.kt" "$src/performance/CortexCognition.kt" \
  "$root/app/src/test/java/com/nyx/ai/nativeinference/CortexModelProbe.kt"
sha256sum "$library/libnyx_llama.so" > "$out/native-library.sha256"
git -C "$root" status --porcelain > "$out/working-tree-status.txt"
timeout -k 10s 300s java -Djava.library.path="$library" -cp "$tmp/probe.jar:$tmp/annotation.jar:$tmp/json.jar" \
  com.nyx.ai.nativeinference.CortexModelProbe "$model" "$out/model-probe.json" "$(git -C "$root" rev-parse HEAD)" "$expected" \
  > "$out/model-probe.log" 2>&1
cat "$out/model-probe.json"
