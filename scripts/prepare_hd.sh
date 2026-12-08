#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
curl -fL --retry 4 https://repo.maven.apache.org/maven2/com/microsoft/onnxruntime/onnxruntime-android/1.20.0/onnxruntime-android-1.20.0.aar -o "$T/ort.aar"
echo "07a8f71ef890afed8c6087a56220e6d558a492804276ee2dd7cb7f6262242027  $T/ort.aar" | sha256sum -c -
D=app/src/main/jniLibs/arm64-v8a; H=app/src/main/third_party/onnxruntime/include/onnxruntime/core/session
mkdir -p "$D" "$H" app/src/main/assets/licenses
unzip -p "$T/ort.aar" jni/arm64-v8a/libonnxruntime.so > "$D/liblesewerk_ort_hd.so"
patchelf --set-soname liblesewerk_ort_hd.so "$D/liblesewerk_ort_hd.so"
unzip -q "$T/ort.aar" 'headers/*.h' -d "$T"
cp "$T"/headers/*.h "$H/"
for header in onnxruntime_cxx_api.h onnxruntime_c_api.h onnxruntime_cxx_inline.h onnxruntime_float16.h; do
  test -s "$H/$header" || { echo "Missing HD ONNX header: $H/$header" >&2; exit 1; }
done
test -s "$D/liblesewerk_ort_hd.so"
ls -l "$H"
python3 scripts/collect_notices.py app/src/main/assets/licenses "$T/ort.aar"
for N in LICENSE ThirdPartyNotices.txt; do curl -fL --retry 3 "https://raw.githubusercontent.com/microsoft/onnxruntime/v1.20.0/$N" -o "app/src/main/assets/licenses/ORT-HD-$N.txt"; done
for pair in 'google/sentencepiece/v0.2.1/LICENSE' 'mackron/dr_libs/50bb723e6a459dbb781e26cefee4fd9ca6714d6a/LICENSE'; do curl -fL --retry 3 "https://raw.githubusercontent.com/$pair" -o "app/src/main/assets/licenses/$(echo "$pair" | cut -d/ -f2)-LICENSE.txt"; done
cp app/src/main/cpp/pocket/LICENSE* app/src/main/assets/licenses/
