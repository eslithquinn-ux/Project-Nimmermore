"""Run simulator regressions against the trusted Cobblemon build dependency."""
import argparse
import io
import shutil
import subprocess
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile


ROOT = Path(__file__).resolve().parents[1]


def apply_mega_patches(engine, mega):
    """Mirror 1.4's ShowdownPatcher inside the temporary simulator only."""
    for folder, files in {
        "": ["index"],
        "data": ["moves", "abilities", "conditions"],
        "sim": ["battle-actions", "battle", "pokemon", "side"],
        "data/mods/cobblemon": ["items", "conditions", "typechart", "moves", "abilities"],
    }.items():
        prefix = "mods/" if folder == "data/mods/cobblemon" else ""
        for name in files:
            data = mega.read(f"assets/mega_showdown/showdown/{prefix}{name}.js")
            (engine / folder / f"{name}.js").write_bytes(data)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--cobblemon", type=Path, default=ROOT / "libs/cobblemon.jar")
    parser.add_argument("--mod", type=Path, help="Test packaged scripts and species instead of source")
    parser.add_argument("--mega", type=Path, help="Apply Mega Showdown 1.4 simulator patches from this trusted JAR")
    args = parser.parse_args()
    node = shutil.which("node")
    if not node:
        parser.error("Install Node.js 20+ to run the bundled Showdown simulator.")
    if not args.cobblemon.is_file():
        parser.error("Missing Cobblemon 1.8.4. Specify --cobblemon PATH or set up libs/cobblemon.jar.")

    with TemporaryDirectory(prefix="nimmermore-sim-") as tmp:
        engine = Path(tmp) / "engine"
        with ZipFile(args.cobblemon) as cob:
            archive = cob.read("data/cobblemon/showdown.zip")
        with ZipFile(io.BytesIO(archive)) as sim:
            sim.extractall(engine, [n for n in sim.namelist() if n.endswith((".js", ".json"))])
        extra_args = []
        if args.mega:
            from create import generate

            with ZipFile(args.mega) as mega:
                apply_mega_patches(engine, mega)
            # Use an unshipped draft to check the generator against the patched engine.
            draft = Path(tmp) / "draft"
            generate("mega", "flygon", draft, jar=args.cobblemon)
            extra_args.append(draft / "data/nimmermore")
            print("Using Mega Showdown simulator patches.", flush=True)
        resources = ROOT / "src/main/resources"
        if args.mod:
            resources = Path(tmp) / "mod"
            with ZipFile(args.mod) as jar:
                jar.extractall(resources, [n for n in jar.namelist() if n.startswith("data/nimmermore/")])
        subprocess.run([node, ROOT / "scripts/test_showdown.cjs", engine, resources / "data/nimmermore", *extra_args],
                       check=True)


if __name__ == "__main__":
    main()
