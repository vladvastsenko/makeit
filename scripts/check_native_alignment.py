"""Validate every 64-bit native library in an APK / app bundle."""
import struct
import sys
import zipfile

PAGE = 16 * 1024
for package in sys.argv[1:]:
    count = 0
    with zipfile.ZipFile(package) as archive:
        for name in archive.namelist():
            if not name.endswith(".so") or not any(f"/{abi}/" in name for abi in ("arm64-v8a", "x86_64")):
                continue
            data = archive.read(name)
            assert data[:4] == b"\x7fELF" and data[4] == 2, (package, name, "not ELF64")
            endian = "<" if data[5] == 1 else ">"
            # ELF64 header: program-header table offset, entry size, and count.
            phoff = struct.unpack_from(endian + "Q", data, 32)[0]
            phentsize, phnum = struct.unpack_from(endian + "HH", data, 54)
            loads = 0
            for i in range(phnum):
                typ, _, off, vaddr, _, _, _, alignment = struct.unpack_from(endian + "IIQQQQQQ", data, phoff + i * phentsize)
                if typ == 1:  # PT_LOAD
                    loads += 1
                    assert alignment >= PAGE and (off - vaddr) % PAGE == 0, (package, name, "unaligned load segment", alignment)
            assert loads > 0, (package, name, "no loadable segments")
            count += 1
            print(f"{package}: {name} 16 KiB ELF alignment OK")
    assert count > 0, f"No 64-bit libraries found in {package}"
