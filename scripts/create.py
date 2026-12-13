"""Generate a new, isolated tree of native Cobblemon resources. Never overwrite art."""
import argparse
import json
import re
from pathlib import Path
from zipfile import ZipFile

PROJECT = Path(__file__).resolve().parents[1]
TEMPLATES = PROJECT / "templates"


def template(name):
    return json.loads((TEMPLATES / (name + ".json")).read_bytes())


def astral_resolver(archive, target, stem, folder):
    """Reuse the actual base poser, including its action clips and pose conditions."""
    prefix = "assets/cobblemon/bedrock/pokemon/"
    paths = archive.namelist()
    order = 1
    candidates = set()
    for path in paths:
        if not path.startswith(prefix + "resolvers/") or not path.endswith(".json"):
            continue
        doc = json.loads(archive.read(path))
        if doc.get("species") != target:
            continue
        # Apply after native variations such as gender-specific models.
        order = max(order, doc.get("order", 0) + 1)
        for row in doc["variations"]:
            if row.get("aspects") == [] and row.get("poser"):
                candidates.add(row["poser"])

    # Some species have no art or use a code-only poser. Leave the field
    # missing for validation instead of fabricating a resource identifier.
    poser = next(iter(candidates)) if len(candidates) == 1 else None
    if poser:
        matches = [p for p in paths if p.startswith(prefix + "posers/")
                   and "cobblemon:" + Path(p).stem == poser and p.endswith(".json")]
        if len(matches) != 1 or poser == "cobblemon:substitute":
            poser = None

    resolver = template("astral_resolver")
    resolver.update(species=target, order=order)
    for row in resolver["variations"]:
        suffix = "_lucid" if "shiny" in row["aspects"] else ""
        row["model"] = f"nimmermore:{stem}.geo"
        if poser:
            row["poser"] = poser
        row["texture"] = f"nimmermore:textures/pokemon/{folder}/{stem}{suffix}.png"
    return resolver


def generate(kind, key, out, *, number=None, name=None, dreambond=False, soulbond=False,
             jar=PROJECT / "libs/cobblemon.jar"):
    if not re.fullmatch("[a-z][a-z0-9_]*", key):
        raise ValueError("ID must be lowercase, e.g. test_star")
    if kind not in ("species", "astral", "mega"):
        raise ValueError("Unknown draft kind")
    base = kind == "species"
    if not base and (dreambond or soulbond or number or name):
        raise ValueError("Only a new species takes a name, number, Dreambond or Soulbond option")
    if base and (not number or not 1 <= number <= 2147483647):
        raise ValueError("Use --number with an unused positive Pokédex number")
    target = ("nimmermore:" if base else "cobblemon:") + key
    stem = key if base else kind + "_" + key
    data = "data/nimmermore"
    art = "assets/nimmermore"
    bed = art + "/bedrock/pokemon"
    lang = {}
    files = {}

    if base:
        name = name or key.replace("_", " ").title()
        slug = re.sub("[^a-z0-9]", "", name.lower())
        if not slug:
            raise ValueError("Name must have a Showdown ID")
        desc = f"nimmermore.species.{slug}.desc"
        lang[f"nimmermore.species.{slug}.name"] = name
        species = template("species")
        species.update(name=name, nationalPokedexNumber=number, pokedex=[desc])
        if soulbond:
            species["labels"].append("soulbond")
        if dreambond:
            species["labels"].append("dreambond")
            species["forms"].append(dict(name="Dreambound", aspects=["nimmermore-dreambound"],
                                         baseStats=species["baseStats"].copy(), battleOnly=False,
                                         abilities=["dreambound"]))
        files[f"{data}/species/{key}.json"] = species
        files[f"{data}/dex_entries/{key}.json"] = dict(id=target, speciesId=target, conditionAspects=[],
            displayAspects=[], variations=[], forms=[dict(displayForm="Normal", unlockForms=["Normal"])])
        files[f"{data}/dexes/{key}.json"] = dict(id=target, type="cobblemon:simple_pokedex_def", entries=[target], sortOrder=number)
    else:
        with ZipFile(jar) as archive:
            native = [p for p in archive.namelist()
                      if p.startswith("data/cobblemon/species/") and p.endswith("/" + key + ".json")]
            if len(native) != 1:
                raise ValueError(f"No unique Cobblemon species named {key}")
            original = json.loads(archive.read(native[0]))
            number = original["nationalPokedexNumber"]
            if kind == "astral":
                resolver = astral_resolver(archive, target, stem, f"{number:04d}_{key}")
        name = original["name"]
        if any(kind in f.get("aspects", []) for f in original.get("forms", [])):
            raise ValueError("The native form already exists")
        desc = f"cobblemon.species.{key}-{kind}.desc"
        lang[f"cobblemon.ui.pokedex.info.form.{key}-{kind}"] = kind.title()
        mega = kind == "mega"
        form = dict(name=kind.title(), aspects=[kind], battleOnly=mega, pokedex=[desc],
                    labels=[*original.get("labels", []), "mega" if mega else "astral_form"],
                    baseStats=original["baseStats"], primaryType=original["primaryType"],
                    abilities=original["abilities"])
        if "secondaryType" in original:
            form["secondaryType"] = original["secondaryType"]
        if mega:
            form["dynamaxBlocked"] = True
            stone = key.replace("_", "") + "ite"
            files[f"{data}/mega_showdown/mega/{stone}.json"] = dict(showdown_id=stone, pokemons=[name],
                aspect_conditions=dict(apply=dict(aspects=["mega_evolution=mega"]),
                                       revert=dict(aspects=["mega_evolution=none"])))
            item = dict(name=stone.title(), megaStone={name: name + "-Mega"}, itemUser=[name], gen=9)
            files[f"{data}/mega_showdown/showdown/held_items/{stone}.js"] = "(" + json.dumps(item, indent=2) + ")"
        files[f"{data}/species_additions/{stem}.json"] = dict(target=target,
            features=["mega_evolution" if mega else "astral"], forms=[form])
        files[f"{data}/dex_entry_additions/{stem}.json"] = dict(entryId=target,
            forms=[dict(displayForm=form["name"], unlockForms=[form["name"]])])

    lang[desc] = "Draft description. Replace before use."
    files[f"{art}/lang/en_us.json"] = lang
    if kind != "mega":
        spawn = template("spawn")
        spawn["spawns"][0].update(id="nimmermore-" + stem + "-1", pokemon=target + ("" if base else " astral"))
        files[f"{data}/spawn_pool_world/{stem}.json"] = spawn
    folder = f"{number:04d}_{key}"
    textures = f"textures/pokemon/{folder}"
    exports = [f"{bed}/models/{folder}", f"{art}/{textures}"]
    if kind != "astral":
        exports.append(f"{bed}/animations/{folder}")
        resolver = dict(species=target, order=int(not base), variations=[])
        rigs = [(stem, [] if base else [kind])]
        if dreambond:
            rigs.append((stem + "_dreambound", ["nimmermore-dreambound"]))
        for rig, aspects in rigs:
            files[f"{bed}/posers/{folder}/{rig}.json"] = json.loads(json.dumps(template("poser")).replace("example", rig))
            for suffix in ("", "_shiny"):
                resolver["variations"].append(dict(
                    aspects=aspects + (["shiny"] if suffix else []), layers=[],
                    model=f"nimmermore:{rig}.geo", poser=f"nimmermore:{rig}",
                    texture=f"nimmermore:{textures}/{rig}{suffix}.png"))
    files[f"{bed}/resolvers/{folder}/{stem}.json"] = resolver
    out.mkdir(parents=True, exist_ok=False)
    for folder_name in exports:
        (out / folder_name).mkdir(parents=True, exist_ok=True)
    for path, obj in files.items():
        dest = out / path
        dest.parent.mkdir(parents=True, exist_ok=True)
        dest.write_text((obj if isinstance(obj, str) else json.dumps(obj, indent=2, ensure_ascii=False)) + "\n",
                        encoding="utf-8")
    return resolver["variations"]


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("kind", choices=["species", "astral", "mega"])
    parser.add_argument("id")
    parser.add_argument("--out", type=Path, required=True, help="New draft folder outside src")
    parser.add_argument("--number", type=int)
    parser.add_argument("--name")
    parser.add_argument("--dreambond", action="store_true")
    parser.add_argument("--soulbond", action="store_true")
    args = parser.parse_args()
    if args.out.resolve().is_relative_to(PROJECT / "src"):
        parser.error("Use a separate draft directory outside src")
    try:
        rows = generate(args.kind, args.id, args.out, number=args.number, name=args.name,
                        dreambond=args.dreambond, soulbond=args.soulbond)
    except (OSError, ValueError) as exc:
        parser.error(str(exc))
    print("Draft created. Review all sample values and add your models and textures.")
    if args.kind == "astral":
        if rows[0].get("poser"):
            print(f"Both variants use {rows[0]['poser']}. Match the original rig and test its animations.")
        else:
            print("No unique base JSON poser found. Both poser fields are omitted. Supply a compatible "
                  "original species poser and animations before importing. See docs/CREATOR-GUIDE.md.")
    else:
        print("Export animations for each custom rig using the generated poser as a starting point.")
    for row in rows:
        print(row["model"], row["texture"])
    print(f'Next: python3 scripts/validate.py --draft "{args.out}"')
