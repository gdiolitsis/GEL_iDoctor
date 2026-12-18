#!/usr/bin/env python3
"""Check all 64-bit ELF LOAD segments in an actual Android APK/AAB."""
import os
import pathlib
import subprocess
import sys
import tempfile
import zipfile


def check_archive(archive: str) -> None:
    with zipfile.ZipFile(archive) as ap, tempfile.TemporaryDirectory() as work:
        native = [
            entry for entry in ap.infolist()
            if entry.filename.endswith(".so")
            and any(
                entry.filename.startswith(prefix)
                for prefix in ("lib/", "base/lib/")
            )
            and pathlib.PurePosixPath(entry.filename).parent.name in
            ("arm64-v8a", "x86_64")
        ]
        if not native or not any(
            pathlib.PurePosixPath(entry.filename).parent.name == "arm64-v8a"
            for entry in native
        ):
            raise ValueError(f"{archive}: expected arm64 native libraries missing")
        for entry in native:
            # Use a fixed temporary filename rather than extracting archive paths.
            so = pathlib.Path(work) / "library.so"
            so.write_bytes(ap.read(entry))
            result = subprocess.run(
                ["readelf", "--wide", "--program-headers", str(so)],
                check=True, capture_output=True, text=True,
                env={**os.environ, "LC_ALL": "C"},
            )
            alignments = [
                int(line.split()[-1], 0)
                for line in result.stdout.splitlines()
                if line.strip().startswith("LOAD ")
            ]
            if not alignments or min(alignments) < 16384:
                raise ValueError(
                    f"{archive}: {entry.filename}: incompatible LOAD alignments "
                    f"{alignments}"
                )
            print(f"{archive}: {entry.filename}: LOAD >= 16384: OK")


if __name__ == "__main__":
    if len(sys.argv) < 2:
        raise SystemExit("usage: check_release_native_alignment.py <APK/AAB> [...]")
    for path in sys.argv[1:]:
        check_archive(path)
