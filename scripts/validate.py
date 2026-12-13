"""Validate the Nimmermore resource tree, a proposed addition or a built mod."""
from __future__ import annotations

import argparse
import io
import json
import re
import shutil
import tempfile
from contextlib import ExitStack
from pathlib import Path
from zipfile import BadZipFile, ZipFile

from assets import validate_assets

PROJECT = Path(__file__).resolve().parents[1]
ROOT = PROJECT / "src/main/resources"
LANG = Path("assets/nimmermore/lang/en_us.json")
STATS = set("hp attack defence special_attack special_defence speed".split())
TYPES = set("normal fire water grass electric ice fighting poison ground flying psychic bug rock ghost dragon dark steel fairy glitch".split())
DREAM = "nimmermore-dreambound"


def unique(entries):
    result = {}
    for key, value in entries:
        if key in result:
            raise ValueError(f"duplicate JSON key {key}")
        result[key] = value
    return result


def invalid_number(value):
    raise ValueError(f"invalid number {value}")


def read(path):
    return json.loads(path.read_bytes(), object_pairs_hook=unique, parse_constant=invalid_number)


def overlay(root, draft):
    """Combine resources in a temporary directory, allowing only new language keys."""
    if not draft.is_dir() or not (draft / "data/nimmermore").is_dir():
        raise ValueError("Select the draft root containing data/nimmermore")
    for src in sorted(draft.rglob("*")):
        if src.is_symlink():
            raise ValueError(f"Symlink in draft: {src}")
        if not src.is_file():
            continue
        rel = src.relative_to(draft)
        if rel.parts[:2] not in (("data", "nimmermore"), ("assets", "nimmermore")):
            raise ValueError(f"Keep non-resource files outside the draft: {rel}")
        dest = root / rel
        if rel == LANG:
            existing, new = read(dest), read(src)
            overlap = existing.keys() & new.keys()
            if overlap:
                raise ValueError(f"Existing translation keys: {sorted(overlap)}")
            dest.write_text(json.dumps(existing | new, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        elif dest.exists():
            raise ValueError(f"Draft would overwrite {rel}")
        else:
            dest.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(src, dest)


def add_draft(root, merged, draft, old_lang):
    """Copy checked additions exclusively, replacing the language file last."""
    with ExitStack() as rollback:
        for path in sorted(draft.rglob("*")):
            if not path.is_file():
                continue
            rel = path.relative_to(draft)
            if rel == LANG:
                continue
            dest = root / rel
            if not dest.resolve().is_relative_to(root.resolve()):
                raise ValueError(f"Destination outside resources: {rel}")
            dest.parent.mkdir(parents=True, exist_ok=True)
            with (merged / rel).open("rb") as src, dest.open("xb") as stream:
                rollback.callback(dest.unlink, missing_ok=True)
                shutil.copyfileobj(src, stream)
        if (draft / LANG).exists():
            if (root / LANG).read_bytes() != old_lang:
                raise ValueError("Language file changed during validation. Try again.")
            with tempfile.TemporaryDirectory(dir=(root / LANG).parent) as tmp:
                staged = Path(tmp) / "en_us.json"
                shutil.copyfile(merged / LANG, staged)
                staged.replace(root / LANG)
        rollback.pop_all()


def registries(cob):
    species = {"cobblemon:" + Path(p).stem: json.loads(cob.read(p))
               for p in cob.namelist() if p.startswith("data/cobblemon/species/") and p.endswith(".json")}
    with ZipFile(io.BytesIO(cob.read("data/cobblemon/showdown.zip"))) as sim:
        def ids(category):
            source = sim.read(f"data/{category}.js").decode()
            values = set(re.findall(r'^  "?([a-z0-9]+)"?: \{', source, re.M))
            if not values:
                raise ValueError("Unsupported Showdown registry format")
            return values
        return species, ids("moves"), ids("abilities")


def validate(root, cob, mega=None):
    errors, warnings = [], []
    species, moves, abilities = registries(cob)
    documents, seen = {}, {}
    if not (root / LANG).is_file():
        errors.append(f"Missing {LANG}")
    for file in sorted(root.rglob("*")):
        if not file.is_file():
            continue
        path = file.relative_to(root)
        if path.parts[0] in ("data", "assets") and not re.fullmatch("[a-z0-9_./-]+", path.as_posix()):
            errors.append(f"{path}: invalid resource path")
        try:
            if file.suffix == ".json":
                documents[path] = read(file)
            if path.parts[0] == "data" and len(path.parts) >= 4:
                namespace, kind = path.parts[1:3]
                if kind in ("moves", "abilities", "species", "species_additions", "species_features"):
                    expected = ".js" if kind in ("moves", "abilities") else ".json"
                    if file.suffix != expected:
                        raise ValueError("expected " + expected)
                    if kind in ("moves", "abilities"):
                        index = moves if kind == "moves" else abilities
                        if file.stem in index or not re.fullmatch("[a-z0-9]+", file.stem):
                            raise ValueError("duplicate or invalid " + kind + " identifier")
                        index.add(file.stem)
                    elif kind == "species":
                        key = namespace + ":" + file.stem
                        if key in species:
                            raise ValueError(f"duplicate species {key}")
                        species[key] = documents[path]
        except (ValueError, KeyError) as exc:
            errors.append(f"{path}: {exc}")
    if errors:
        return errors, warnings

    lang = documents[LANG]
    if not isinstance(lang, dict):
        return [f"{LANG}: expected an object"], warnings

    def check(condition, message):
        if not condition:
            errors.append(f"{path}: {message}")

    def register(kind, value):
        key = (kind, value)
        check(key not in seen, f"duplicate {kind} {value} (also in {seen.get(key)})")
        seen[key] = path

    def reference(value):
        target = value.split()[0]
        if ":" not in target:
            target = "cobblemon:" + target
        check(target in species, f"unknown species {target}")
        return target

    def move(name):
        check(name in moves, f"unknown move {name}")

    def traits(obj, parent, astral):
        stats = obj.get("baseStats", parent.get("baseStats", {}))
        check(stats.keys() == STATS and all(type(n) is int and n > 0 for n in stats.values()),
              "expected six positive integer base stats")
        primary = obj.get("primaryType", parent.get("primaryType"))
        secondary = obj.get("secondaryType", parent.get("secondaryType"))
        labels = obj.get("labels", [])
        third = [s.removeprefix("astral_third_type_") for s in labels if s.startswith("astral_third_type_")]
        types = [primary] + ([secondary] if secondary else []) + third
        check(all(t in TYPES for t in types) and len(types) == len(set(types)), f"invalid or duplicate types {types}")
        check(not third or (astral and secondary and len(third) == 1), "third type requires a dual-typed Astral form")
        check("glitch" not in types or astral, "Glitch requires Astral")
        check(not astral or "soulbond" not in labels + parent.get("labels", []), "Astral cannot be Soulbond")
        pool = obj.get("abilities", parent.get("abilities", []))
        check(isinstance(pool, list) and bool(pool), "expected abilities")
        for entry in pool:
            check(entry.removeprefix("h:") in abilities, f"unknown ability {entry}")
        for item in obj.get("moves", []):
            source, name = item.split(":")
            check(source in {"tm", "egg", "tutor", "legacy", "special"} or
                  (source.isdecimal() and 1 <= int(source) <= 100), f"unsupported learn method {source}")
            move(name)
        for evolution in obj.get("evolutions", []):
            register("evolution", evolution["id"])
            reference(evolution["result"])
            check(evolution["variant"] in {"level_up", "item_interact", "trade"}, "unsupported evolution variant")
            for name in evolution.get("learnableMoves", []):
                move(name)
            for req in evolution["requirements"]:
                if req["variant"] == "level":
                    check(1 <= req["minLevel"] <= 100, "invalid evolution level")
                if req["variant"] == "has_move":
                    move(req["move"])
        for entry in obj.get("pokedex", []):
            if ".species." in entry:
                check(entry in lang, f"missing translation {entry}")

    for key in ("moves", "abilities"):
        for script in (root / "data/nimmermore" / key).glob("*.js"):
            path = script.relative_to(root)
            stem = "move" if key == "moves" else "ability"
            for suffix in ("", ".desc"):
                translation = f"cobblemon.{stem}.{script.stem}{suffix}"
                check(translation in lang, f"missing translation {translation}")

    mega_forms = set()
    mega_links = set()
    forms = set()
    dex_links = []
    for path, obj in documents.items():
        try:
            if "/bedrock/pokemon/resolvers/" in path.as_posix():
                reference(obj["species"])
            if path.parts[0] != "data" or len(path.parts) < 4:
                continue
            namespace, kind = path.parts[1:3]
            if namespace == "nimmermore" and kind not in {
                "species", "species_additions", "species_features", "dex_entries", "dex_entry_additions",
                "dexes", "action_effects", "mega_showdown", "spawn_pool_world", "moves", "abilities"
            }:
                warnings.append(f"{path}: unsupported data directory, check spelling")
            if kind in ("species", "species_additions"):
                if kind == "species":
                    target = namespace + ":" + path.stem
                    check(type(obj["nationalPokedexNumber"]) is int and obj["nationalPokedexNumber"] > 0,
                          "invalid Pokédex number")
                    register("dex number", (namespace, obj["nationalPokedexNumber"]))
                    slug = re.sub("[^a-z0-9]", "", obj["name"].lower())
                    register("species name", (namespace, slug))
                    check(f"{namespace}.species.{slug}.name" in lang, "missing species name translation")
                    check(bool(obj["moves"]), "missing learnset")
                    traits(obj, {}, False)
                else:
                    target = reference(obj["target"])
                parent = species.get(target, {})
                for form in obj.get("forms", []):
                    aspects = form["aspects"]
                    check(isinstance(aspects, list) and bool(aspects), "missing form aspects")
                    register("form", (target, form["name"].lower()))
                    register("form mapping", (target, tuple(sorted(aspects))))
                    forms.add((target, form["name"]))
                    check("lucid" not in aspects and "shiny" not in aspects, "use shiny resolver for Lucid")
                    traits(form, parent, "astral" in aspects)
                    if "astral" in aspects:
                        check("astral" in obj.get("features", []) and
                              Path("data/nimmermore/species_features/astral.json") in documents, "missing Astral feature")
                    if DREAM in aspects:
                        check(aspects == [DREAM] and target.startswith("nimmermore:") and
                              "dreambond" in parent.get("labels", []) and form.get("abilities") == ["dreambound"]
                              and not form.get("battleOnly"), "invalid Dreambound opt-in, aspect or ability")
                    if "mega" in aspects:
                        check("mega_evolution" in obj.get("features", []) and form.get("battleOnly")
                              and form.get("dynamaxBlocked"), "invalid Mega form flags")
                        mega_forms.add(parent["name"])
                if kind == "species" and "dreambond" in obj.get("labels", []):
                    check(sum(DREAM in f["aspects"] for f in obj.get("forms", [])) == 1,
                          "dreambond label needs exactly one Dreambound form")
            elif kind == "dex_entry_additions":
                target = reference(obj["entryId"])
                for form in obj["forms"]:
                    dex_links.append((path, target, form["displayForm"]))
            elif kind == "dexes":
                for entry in obj["entries"]:
                    reference(entry)
            elif kind == "dex_entries":
                reference(obj["speciesId"])
            elif kind == "spawn_pool_world":
                for spawn in obj["spawns"]:
                    register("spawn", spawn["id"])
                    spawned = reference(spawn["pokemon"])
                    if "astral" in spawn["pokemon"].split()[1:]:
                        check(any(d.get("target") == spawned and "astral" in d.get("features", [])
                                  for k, d in documents.items() if "species_additions" in k.parts),
                              f"no Astral addition for {spawned}")
                    check(spawn["weight"] > 0 and spawn["type"] == "pokemon", "unsupported spawn")
                    limits = list(map(int, spawn["level"].split("-")))
                    check(len(limits) in (1, 2) and 1 <= limits[0] <= limits[-1] <= 100, "invalid level range")
            elif path.parts[2:4] == ("mega_showdown", "mega"):
                conditions = obj["aspect_conditions"]
                check(conditions["apply"]["aspects"] == ["mega_evolution=mega"] and
                      conditions["revert"]["aspects"] == ["mega_evolution=none"], "unsupported Mega conditions")
                stone = obj["showdown_id"]
                register("Mega item", stone)
                item = f"data/{namespace}/mega_showdown/showdown/held_items/{stone}.js"
                check((root / item).is_file(), f"missing item script {item}")
                if mega:
                    check(not any(p.endswith("/" + stone + ".json") and "/mega_showdown/mega/" in p
                                  for p in mega.namelist()), f"Mega stone already defined: {stone}")
                mega_links.update(obj["pokemons"])
        except (KeyError, AttributeError, IndexError, TypeError, ValueError) as exc:
            errors.append(f"{path}: malformed or missing field ({exc})")
    for path, target, form in dex_links:
        check((target, form) in forms, f"missing form {target} {form}")
    if mega_forms != mega_links:
        errors.append(f"Mismatched Mega form and stone names: {sorted(mega_forms ^ mega_links)}")
    if not errors:
        validate_assets(root, errors, warnings, cob, mega)
    return errors, warnings


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--cobblemon", type=Path, default=PROJECT / "libs/cobblemon.jar")
    parser.add_argument("--mega", type=Path)
    choice = parser.add_mutually_exclusive_group()
    choice.add_argument("--draft", type=Path)
    choice.add_argument("--jar", type=Path)
    parser.add_argument("--add", action="store_true", help="Add a validated draft to src/main/resources")
    args = parser.parse_args()
    if args.add and not args.draft:
        parser.error("--add requires --draft")
    try:
        with ExitStack() as stack:
            root = ROOT
            cob = stack.enter_context(ZipFile(args.cobblemon))
            mega = stack.enter_context(ZipFile(args.mega)) if args.mega else None
            if args.draft or args.jar:
                root = Path(stack.enter_context(tempfile.TemporaryDirectory()))
                if args.draft:
                    old_lang = (ROOT / LANG).read_bytes()
                    shutil.copytree(ROOT, root, dirs_exist_ok=True)
                    overlay(root, args.draft)
                else:
                    jar = stack.enter_context(ZipFile(args.jar))
                    if len(set(jar.namelist())) != len(jar.namelist()):
                        raise ValueError("Duplicate archive entry")
                    jar.extractall(root, [n for n in jar.namelist() if n.startswith(("assets/", "data/"))])
            errors, warnings = validate(root, cob, mega)
            if args.add and not errors:
                add_draft(ROOT, root, args.draft, old_lang)
                print("Added new resources and merged translations into src/main/resources.")
    except (OSError, ValueError, BadZipFile, KeyError) as exc:
        parser.error(str(exc))
    for warning in warnings:
        print("Warning:", warning)
    for error in errors:
        print("Error:", error)
    print(f"{len(errors)} error(s), {len(warnings)} warning(s). Mega dependency checks: {'on' if mega else 'off'}.")
    raise SystemExit(int(bool(errors)))


if __name__ == "__main__":
    main()
