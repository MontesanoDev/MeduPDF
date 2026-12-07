"""Combine the JavaFX natives from the four verified standalone builds."""

import hashlib
import subprocess
import sys
import tempfile
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile


directory = Path(sys.argv[1])
archives = sorted(directory.glob("MeduPDF-*-windows-x64.jar"))
windows, = archives
prefix = windows.name.removesuffix("-windows-x64.jar")
output = Path(sys.argv[2]) / f"{prefix}.jar"
output.parent.mkdir()

with tempfile.TemporaryDirectory() as work, ZipFile(output, "w", ZIP_DEFLATED) as jar:
    scratch = Path(work)
    entries = {}
    mac_libraries = {}
    for platform in ("windows-x64", "linux-x64", "macos-arm64", "macos-x64"):
        with ZipFile(directory / f"{prefix}-{platform}.jar") as source:
            for entry in source.infolist():
                if entry.is_dir() or entry.filename == "javafx-swt.jar":
                    continue
                contents = source.read(entry)
                if entry.filename.endswith((".css", ".properties", ".svg", ".txt")):
                    contents = contents.replace(b"\r\n", b"\n")
                if entry.filename.endswith(".dylib"):
                    library = scratch / f"{platform}-{Path(entry.filename).name}"
                    library.write_bytes(contents)
                    mac_libraries.setdefault(entry.filename, []).append(library)
                    continue
                digest = hashlib.sha256(contents).digest()
                if entry.filename not in entries:
                    jar.writestr(entry.filename, contents)
                    entries[entry.filename] = digest
                elif entries[entry.filename] != digest and not (
                    entry.filename.startswith("META-INF/")
                    or entry.filename == "com/sun/javafx/runtime/VersionInfo.class"
                    or (entry.filename.startswith("com/sun/javafx/scene/control/skin/")
                        and entry.filename.endswith(".bss"))
                ):
                    raise ValueError(f"Different contents for {entry.filename} in {platform}")

    for name, slices in sorted(mac_libraries.items()):
        if len(slices) != 2:
            raise ValueError(f"Expected both macOS architectures for {name}")
        library = scratch / Path(name).name
        subprocess.run(["lipo", "-create", *slices, "-output", library], check=True)
        jar.write(library, name)

digest = hashlib.sha256(output.read_bytes()).hexdigest()
output.with_suffix(".jar.sha256").write_text(f"{digest}  {output.name}\n", encoding="ascii")
