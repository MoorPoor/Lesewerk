#!/usr/bin/env python3
"""Rename only the existing ELF SONAME string, without relocating any ELF data."""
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
    destination.write_bytes(result)
    def readelf(flag, path):
        return subprocess.check_output(['readelf', '-W', flag, str(path)], text=True)
    if readelf('-V', source) != readelf('-V', destination):
        raise ValueError('ELF symbol-version information changed')
    if readelf('-d', source).replace(OLD.decode(), NEW.decode()) != readelf('-d', destination):
        raise ValueError('Unexpected change to ELF dynamic table')
    print(f'HD SONAME verified: {NEW.decode()} (version tables unchanged)')

if __name__ == '__main__':
    rename(Path(sys.argv[1]), Path(sys.argv[2]))
