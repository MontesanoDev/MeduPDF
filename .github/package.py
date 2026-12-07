"""Package and smoke-test the Maven build on its native GitHub Actions runner."""

import hashlib
import ctypes
import os
import shutil
import subprocess
import sys
import tarfile
import time
import xml.etree.ElementTree as ET
from pathlib import Path


def run(*args):
    subprocess.run(args, check=True)


def check_launch(*command):
    with subprocess.Popen(command) as app:
        try:
            for _ in range(20):
                if app.poll() is not None:
                    raise RuntimeError(f"{command[0]} exited during startup ({app.returncode})")
                if os.name == "nt":
                    find_window = ctypes.windll.user32.FindWindowW
                    find_window.restype = ctypes.c_void_p
                    window = find_window(None, "MeduPDF")
                    if window:
                        ctypes.windll.user32.PostMessageW(ctypes.c_void_p(window), 0x0010, 0, 0)
                        return
                    time.sleep(1)
                    continue
                threads = subprocess.run(
                    ["jcmd", str(app.pid), "Thread.print"], capture_output=True, timeout=15
                )
                if b'"JavaFX Application Thread"' in threads.stdout and b"com.sun.glass.ui." in threads.stdout:
                    return
                time.sleep(1)
            raise RuntimeError(f"JavaFX did not start in {command[0]}")
        finally:
            if app.poll() is None:
                app.kill()


if sys.argv[1] == "--check-jar":
    check_launch("java", "-jar", sys.argv[2])
    sys.exit(0)

platform = sys.argv[1]
version = ET.parse("pom.xml").findtext("{*}version")
if os.environ.get("GITHUB_REF_TYPE") == "tag" and os.environ["GITHUB_REF_NAME"] != f"v{version}":
    sys.exit(f"The release tag must match the Maven version v{version}")

prefix = f"MeduPDF-{version}-{platform}"
target = Path("target")
release = target / "release"
inputs = target / "jpackage-input"
images = target / "app-image"
icons = Path("src/main/resources/icons")
release.mkdir()
inputs.mkdir()
jar = release / f"{prefix}.jar"
shutil.copyfile(target / f"MeduPDF-{version}-standalone.jar", jar)
shutil.copyfile(jar, inputs / "MeduPDF.jar")

app = images / "MeduPDF"
package_version = version
options = []
if platform.startswith("macos-"):
    iconset = target / "MeduPDF.iconset"
    iconset.mkdir()
    for size in (16, 32, 128, 256, 512):
        for scale, suffix in ((1, ""), (2, "@2x")):
            shutil.copyfile(icons / "png" / f"medupdf-{size * scale}.png",
                            iconset / f"icon_{size}x{size}{suffix}.png")
    icon = target / "MeduPDF.icns"
    run("iconutil", "-c", "icns", iconset, "-o", icon)
    # jpackage requires a positive first component for CFBundleVersion.
    package_version = os.environ["GITHUB_RUN_NUMBER"]
    options = ["--mac-package-identifier", "it.leonardomontemurro.medupdf"]
    app = images / "MeduPDF.app"
    launcher = app / "Contents/MacOS/MeduPDF"
elif platform == "windows-x64":
    icon = icons / "medupdf.ico"
    launcher = app / "MeduPDF.exe"
elif platform == "linux-x64":
    icon = icons / "png/medupdf-256.png"
    launcher = app / "bin/MeduPDF"
else:
    sys.exit(f"Unknown packaging platform: {platform}")

run("jpackage", "--type", "app-image", "--name", "MeduPDF", "--dest", images,
    "--input", inputs, "--main-jar", "MeduPDF.jar", "--icon", icon,
    "--app-version", package_version, "--vendor", "Leonardo Montemurro",
    "--add-modules", "java.desktop,java.logging,java.scripting,jdk.unsupported,jdk.jfr,jdk.localedata",
    "--java-options", "--enable-native-access=ALL-UNNAMED", *options)

if platform.startswith("macos-"):
    run("plutil", "-replace", "CFBundleShortVersionString", "-string", version, app / "Contents/Info.plist")
    run("codesign", "--force", "--sign", "-", app)
    run("codesign", "--verify", "--deep", "--strict", app)

check_launch("java", "-jar", jar)
check_launch(launcher)

archive = release / f"{prefix}-portable.zip"
if platform.startswith("macos-"):
    run("ditto", "-c", "-k", "--sequesterRsrc", "--keepParent", app, archive)
elif platform == "windows-x64":
    shutil.make_archive(str(archive.with_suffix("")), "zip", images, app.name)
else:
    archive = release / f"{prefix}-portable.tar.gz"
    with tarfile.open(archive, "w:gz") as tar:
        tar.add(app, arcname=app.name)

digest = hashlib.sha256(archive.read_bytes()).hexdigest()
(release / f"{archive.name}.sha256").write_bytes(f"{digest}  {archive.name}\n".encode("ascii"))
jar.rename(target / jar.name)
