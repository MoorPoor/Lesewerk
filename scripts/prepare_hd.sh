#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
CACHE="${HD_ORT_CACHE:-$HOME/.cache/lesewerk-hd}"
mkdir -p "$CACHE"
AAR="$CACHE/onnxruntime-android-1.20.0.aar"
HASH=07a8f71ef890afed8c6087a56220e6d558a492804276ee2dd7cb7f6262242027
verify() { printf '%s  %s\n' "$HASH" "$1" | sha256sum -c -; }
if ! test -s "$AAR" || ! verify "$AAR"; then
  rm -f "$AAR"
  path=com/microsoft/onnxruntime/onnxruntime-android/1.20.0/onnxruntime-android-1.20.0.aar
  for base in https://repo.maven.apache.org/maven2 https://repo1.maven.org/maven2 https://maven-central.storage-download.googleapis.com/maven2; do
    echo "Downloading HD runtime from $base"
    if curl -fL --connect-timeout 15 --max-time 120 --retry 1 --retry-max-time 150 "$base/$path" -o "$T/ort.aar" && verify "$T/ort.aar"; then
      mv "$T/ort.aar" "$AAR"
      break
    fi
    rm -f "$T/ort.aar"
  done
fi
verify "$AAR" || { echo 'No verified ONNX Runtime 1.20.0 archive available' >&2; exit 1; }
cp "$AAR" "$T/ort.aar"
D=app/src/main/jniLibs/arm64-v8a; H=app/src/main/third_party/onnxruntime/include/onnxruntime/core/session
mkdir -p "$D" "$H" app/src/main/assets/licenses
rm -f "$D/liblesewerk_ort_hd.so"
unzip -p "$T/ort.aar" jni/arm64-v8a/libonnxruntime.so > "$T/libonnxruntime.so"
python3 scripts/rename_hd_soname.py "$T/libonnxruntime.so" "$D/liblese_ort_hd.so"
unzip -q "$T/ort.aar" 'headers/*.h' -d "$T"
cp "$T"/headers/*.h "$H/"
for header in onnxruntime_cxx_api.h onnxruntime_c_api.h onnxruntime_cxx_inline.h onnxruntime_float16.h; do
  test -s "$H/$header" || { echo "Missing HD ONNX header: $H/$header" >&2; exit 1; }
done
test -s "$D/liblese_ort_hd.so"
ls -l "$H"
python3 scripts/collect_notices.py app/src/main/assets/licenses "$T/ort.aar"
for N in LICENSE ThirdPartyNotices.txt; do curl -fL --connect-timeout 15 --max-time 90 --retry 2 --retry-max-time 120 "https://raw.githubusercontent.com/microsoft/onnxruntime/v1.20.0/$N" -o "app/src/main/assets/licenses/ORT-HD-$N.txt"; done
for pair in 'google/sentencepiece/v0.2.1/LICENSE' 'mackron/dr_libs/50bb723e6a459dbb781e26cefee4fd9ca6714d6a/LICENSE'; do curl -fL --connect-timeout 15 --max-time 90 --retry 2 --retry-max-time 120 "https://raw.githubusercontent.com/$pair" -o "app/src/main/assets/licenses/$(echo "$pair" | cut -d/ -f2)-LICENSE.txt"; done
cp app/src/main/cpp/pocket/LICENSE* app/src/main/assets/licenses/
