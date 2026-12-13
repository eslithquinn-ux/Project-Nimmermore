"""Fetch or verify the pinned NeoForge dependency archives for local checks and CI."""
import hashlib
import shutil
import tempfile
import urllib.request
from pathlib import Path

LIBS = Path(__file__).resolve().parents[1] / "libs"
ARCHIVES = {
    "cobblemon.jar": (
        "MdwFAVRL/versions/xsVHrAsY/Cobblemon-neoforge-1.8.4%2B1.21.1.jar",
        "060579fb8ac67ddd131c9cc9076ef512cda9e66e7a584c7c82326be9ef0cbb69"
        "ce6c99ff772aa78f990dc1b771bac02f3bbba68a9c7ff68c557009c64f733d04"),
    "mega.jar": (
        "SszvX85I/versions/w1eAR0kY/mega_showdown-neoforge-1.4%2B1.8.4%2B1.21.1-release.jar",
        "baad5d2343cf93c3fbd602d2b7bc8ff09e84807846dce0e142de191eecfd286f"
        "a71d5d91ee95335ab01cc15adde66226f000091cb06311b7ffba889dbcb39ab5"),
}


def verify(file, expected):
    with file.open("rb") as stream:
        if hashlib.file_digest(stream, "sha512").hexdigest() != expected:
            raise SystemExit(f"SHA-512 mismatch for {file}. Check the version and move any existing file aside.")


def main():
    LIBS.mkdir(exist_ok=True)
    for name, (path, expected) in ARCHIVES.items():
        dest = LIBS / name
        if not dest.exists():
            req = urllib.request.Request("https://cdn.modrinth.com/data/" + path,
                                         headers={"User-Agent": "Nimmermore-build/0.4"})
            with tempfile.TemporaryDirectory(dir=LIBS) as tmp:
                download = Path(tmp) / name
                with urllib.request.urlopen(req, timeout=90) as response, download.open("wb") as stream:
                    shutil.copyfileobj(response, stream)
                verify(download, expected)
                download.rename(dest)
        verify(dest, expected)
        print(f"Verified libs/{name}")


if __name__ == "__main__":
    main()
