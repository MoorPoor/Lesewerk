"""Compare the exact ARM64 runtime from Sherpa against its declared supplier archive."""
import hashlib
import pathlib
import sys
import zipfile

supplier, aar, output = map(pathlib.Path, sys.argv[1:])
path = 'jni/arm64-v8a/libonnxruntime.so'
with zipfile.ZipFile(supplier) as a, zipfile.ZipFile(aar) as b:
    candidates = [n for n in a.namelist() if n == path or n.endswith('/' + path)]
    if len(candidates) != 1:
        raise SystemExit('Cannot uniquely identify supplier ARM64 binary')
    digest = lambda z, n: hashlib.sha256(z.read(n)).hexdigest()
    supplied, packaged = digest(a, candidates[0]), digest(b, path)
    notices = [n for n in a.namelist() if pathlib.PurePosixPath(n).name.lower() in ('license','license.txt','thirdpartynotices.txt','notice','notice.txt')]
    output.write_text(f'Supplier SHA256: {supplied}\nAAR SHA256: {packaged}\nBinary match: {supplied == packaged}\nSupplier notice entries: {notices}\nA match establishes binary identity, not full source provenance or license compliance.\n')
    print(output.read_text())
    if supplied != packaged:
        raise SystemExit('ONNX binary mismatch; investigate before release')
