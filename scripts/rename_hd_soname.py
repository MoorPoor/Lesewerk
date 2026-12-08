#!/usr/bin/env python3
"""Rename only the existing ELF SONAME string, without relocating any ELF data."""
import difflib
import re
import struct
import subprocess
import sys
from pathlib import Path

OLD = b'libonnxruntime.so'
NEW = b'liblese_ort_hd.so'
assert len(OLD) == len(NEW)

def rename(source, destination):
    data = source.read_bytes()
    if data[:6] != b'\x7fELF\x02\x01':
        raise ValueError('Expected little-endian ELF64')
    phoff = struct.unpack_from('<Q', data, 32)[0]
    entsize, count = struct.unpack_from('<HH', data, 54)
    ph = [struct.unpack_from('<II6Q', data, phoff + i*entsize) for i in range(count)]
    dynamic, = [p for p in ph if p[0] == 2]
    tags = {}
    for pos in range(dynamic[2], dynamic[2]+dynamic[5], 16):
        tag, val = struct.unpack_from('<qQ', data, pos)
        if tag == 0: break
        tags.setdefault(tag, []).append(val)
    addr, = tags[5]
    size, = tags[10]
    soname, = tags[14]
    segment, = [p for p in ph if p[0] == 1 and p[3] <= addr and addr+size <= p[3]+p[5]]
    offset = segment[2]+addr-segment[3]+soname
    if soname+len(OLD)+1 > size or data[offset:offset+len(OLD)+1] != OLD+b'\0':
        raise ValueError('Unexpected original SONAME')
    result = data[:offset]+NEW+data[offset+len(OLD):]
    # Do not publish a candidate until all checks pass. The ELF base version
    # definition can share its string with DT_SONAME; that is the only allowed
    # version-table change. In particular, never accept changed verneed names.
    candidate = destination.with_suffix('.tmp')
    candidate.write_bytes(result)
    def readelf(flag, path):
        return subprocess.check_output(['readelf', '-W', flag, str(path)], text=True, env={**__import__('os').environ, 'LC_ALL':'C'})
    def require_equal(expected, actual, label):
        if expected != actual:
            print(''.join(difflib.unified_diff(expected.splitlines(True), actual.splitlines(True), fromfile='expected', tofile='actual')), file=sys.stderr)
            raise ValueError(label)
    try:
        old_versions = readelf('-V', source)
        # Only the BASE definition (not dependencies or public symbol versions)
        # is allowed to reflect the new SONAME.
        expected = ''.join(line.replace('Name: '+OLD.decode(), 'Name: '+NEW.decode()) if re.search(r'Flags:\s+BASE\s+Index:\s+1\b', line) else line for line in old_versions.splitlines(True))
        require_equal(expected, readelf('-V', candidate), 'Unexpected ELF symbol-version change')
        old_dynamic = readelf('-d', source)
        expected_dynamic = ''.join(line.replace(OLD.decode(), NEW.decode()) if '(SONAME)' in line else line for line in old_dynamic.splitlines(True))
        require_equal(expected_dynamic, readelf('-d', candidate), 'Unexpected change to ELF dynamic table')
        needed = set(re.findall(r'\(NEEDED\).*?\[([^]]+)\]', old_dynamic))
        for name in re.findall(r'File:\s+(\S+)\s+Cnt:', old_versions):
            if name not in needed:
                raise ValueError(f'Original ELF version dependency {name!r} absent from DT_NEEDED')
        candidate.replace(destination)
    finally:
        candidate.unlink(missing_ok=True)
    print(f'HD SONAME verified: {NEW.decode()} (version needs unchanged; only BASE name may change)')

if __name__ == '__main__':
    rename(Path(sys.argv[1]), Path(sys.argv[2]))
