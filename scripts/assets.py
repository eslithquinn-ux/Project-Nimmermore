"""Static checks for Nimmermore's Bedrock exports, resolver chains and particle atlas."""

from __future__ import annotations

from copy import deepcopy
import json
import math
import re
import struct
import zlib
from collections import defaultdict
from contextlib import contextmanager
from pathlib import Path
from zipfile import ZipFile


# Match the literal calls made by the supplied posers. Dynamic MoLang requires the game.
BEDROCK = re.compile(r"""\bbedrock\w*\(\s*['"]([^'"]+)['"]\s*,\s*['"]([^'"]+)['"]""")
ANIMATION_ARRAY = re.compile(
    r"""\bbedrock\w*\(\s*['"]([^'"]+)['"]\s*,\s*q\.array\(([^)]*)\)""")
LIMBS = re.compile(r"\b(quadruped_walk|biped_walk|bimanual_swing|sine_wing_flap)\(([^)]*)\)")
LITERAL = re.compile(r"""['"]([^'"]+)['"]""")
LOOK = re.compile(r"""\b(?:look|pitch_tilt)\(\s*['"]([^'"]+)['"]""")
NAME = re.compile(r"[a-z0-9_]+")
BEAM_TYPES = ("bug dark dragon electric fairy fighting fire flying ghost grass ground "
              "ice normal poison psychic rock steel water stellar glitch").split()
PATH = re.compile(r"[a-z0-9_.-]+(?:/[a-z0-9_.-]+)*")


def _objects(value):
    """Include nested sequence keyframes and particle events."""
    if isinstance(value, dict):
        yield value
        value = value.values()
    elif not isinstance(value, list):
        return
    for child in value:
        yield from _objects(child)


def _png_size(path):
    # Check chunk boundaries and CRCs too. A truncated file can have a valid header.
    with path.open("rb") as stream:
        if stream.read(8) != b"\x89PNG\r\n\x1a\n":
            raise ValueError("invalid PNG signature")
        size = None
        image = False
        while True:
            length, kind = struct.unpack(">I4s", stream.read(8))
            if length > path.stat().st_size:
                raise ValueError("truncated PNG chunk")
            payload = stream.read(length)
            crc, = struct.unpack(">I", stream.read(4))
            if zlib.crc32(kind + payload) != crc:
                raise ValueError("PNG checksum mismatch")
            if size is None:
                if kind != b"IHDR" or length != 13:
                    raise ValueError("invalid PNG header")
                size = struct.unpack(">II", payload[:8])
            if kind == b"IDAT" and length:
                image = True
            if kind == b"IEND":
                if not image or not all(size) or length:
                    raise ValueError("invalid PNG data")
                return size


def _model(doc, filename):
    geometry, = doc["minecraft:geometry"]
    desc = geometry["description"]
    identifier = desc["identifier"]
    if not re.fullmatch(r"geometry\.[a-z0-9_.]+", identifier):
        raise ValueError(f"invalid geometry identifier {identifier}")
    size = desc["texture_width"], desc["texture_height"]
    if any(type(n) is not int or n <= 0 for n in size):
        raise ValueError("invalid texture dimensions")
    parents = {}
    locators = set()
    for bone in geometry["bones"]:
        name = bone["name"]
        if not NAME.fullmatch(name) or name in parents:
            raise ValueError(f"invalid or duplicate bone {name}")
        parents[name] = bone.get("parent")
        for field in ("pivot", "rotation"):
            if field in bone:
                vector = bone[field]
                if (not isinstance(vector, list) or len(vector) != 3
                        or any(type(v) not in (int, float) or not math.isfinite(v) for v in vector)):
                    raise ValueError(f"invalid {field} on {name}")
        for locator in bone.get("locators", {}):
            if not NAME.fullmatch(locator) or locator in locators:
                raise ValueError(f"invalid or duplicate locator {locator}")
            locators.add(locator)
        for cube in bone.get("cubes", []):
            uv = cube["uv"]
            if isinstance(uv, dict):
                if not filename.endswith(".nimmergeo.json"):
                    raise ValueError(f"{name} uses per-face UVs, use .nimmergeo.json")
                for face, coords in uv.items():
                    if (face not in {"up", "down", "west", "east", "north", "south"}
                            or len(coords["uv"]) != 2 or len(coords["uv_size"]) != 2
                            or coords.get("uv_rotation", 0) % 90):
                        raise ValueError(f"invalid per-face UV on {name}.{face}")
            elif not isinstance(uv, list) or len(uv) != 2:
                raise ValueError(f"invalid box UV on {name}")
    if not parents:
        raise ValueError("model has no bones")
    for bone in parents:
        chain = set()
        current = bone
        while current is not None:
            if current in chain:
                raise ValueError(f"bone parent cycle at {current}")
            if current not in parents:
                raise ValueError(f"{bone} has missing parent {current}")
            chain.add(current)
            current = parents[current]
    return size, parents.keys(), locators


def validate_assets(root: Path, errors: list[str], warnings: list[str],
                    cobblemon: ZipFile | None = None, mega: ZipFile | None = None):
    """Validate a resources directory. Supplied archives remain open for the caller."""
    models, posers, textures, clips, particles = {}, {}, {}, {}, {}
    resolvers, effects = [], []
    expected = defaultdict(set)
    third_eye = set()
    native = {}
    native_clips = {}
    native_bases = defaultdict(set)
    external = set()
    external_particles = set()
    for jar in (cobblemon, mega):
        if jar is None:
            continue
        for path in jar.namelist():
            if not path.startswith("assets/"):
                continue
            external.add(path)
            if ("/bedrock/pokemon/" in path or "/bedrock/generic/" in path) and path.endswith(".json"):
                parts = path.split("/")
                native[parts[4], parts[1] + ":" + parts[-1][:-5]] = (jar, path)
                if parts[4] == "resolvers":
                    doc = json.loads(jar.read(path))
                    for variation in doc.get("variations", []):
                        if not variation.get("aspects") and all(
                                variation.get(k) for k in ("model", "texture", "poser")):
                            native_bases[doc["species"]].add((variation["poser"], variation["model"]))
                if path.endswith(".animation.json"):
                    native_clips[parts[-1].removesuffix(".animation.json")] = (jar, path)
            if path.endswith(".particle.json"):
                # The identifier can differ from the filename.
                match = re.search(rb'"identifier"\s*:\s*"([^"]+)"', jar.read(path))
                if match:
                    external_particles.add(match[1].decode())

    @contextmanager
    def check(path):
        try:
            yield
        except (ValueError, KeyError, TypeError, IndexError, AttributeError, OSError, struct.error) as exc:
            errors.append(f"{path}: invalid resource ({exc})")

    def add(index, key, value):
        if key in index:
            raise ValueError(f"duplicate identifier {key}")
        index[key] = value

    def missing(label, path, key):
        errors.append(f"{path}: missing {label} {key}")

    def texture(path, key, size=None):
        namespace, name = key.split(":", 1)
        if (not NAME.fullmatch(namespace) or not PATH.fullmatch(name)
                or not name.startswith("textures/") or not name.endswith(".png")):
            raise ValueError(f"invalid texture path {key}")
        filename = f"assets/{namespace}/{name}"
        if filename in textures:
            if size and textures[filename] != size:
                errors.append(f"{path}: {key} is {textures[filename]}, model requires {size}")
        elif filename not in external and not skip_external(namespace):
            missing("texture", path, key)

    def skip_external(namespace):
        return (namespace == "cobblemon" and cobblemon is None
                or namespace == "mega_showdown" and mega is None)

    for file in sorted(root.glob("assets/**/*")):
        if not file.is_file():
            continue
        path = file.relative_to(root).as_posix()
        namespace = path.split("/")[1]
        if not PATH.fullmatch(path):
            errors.append(f"{path}: invalid resource path, use lowercase and underscores")
        with check(path):
            key = namespace + ":" + file.stem
            if file.suffix == ".png":
                textures[path] = _png_size(file)
            elif file.suffix == ".json" and "/bedrock/" in path:
                doc = json.loads(file.read_bytes())
                if "/bedrock/pokemon/models/" in path:
                    if not file.name.endswith((".nimmergeo.json", ".geo.json")):
                        raise ValueError("use .geo.json or .nimmergeo.json")
                    add(models, key, _model(doc, file.name))
                elif "/bedrock/pokemon/posers/" in path:
                    if not doc["poses"]:
                        raise ValueError("poser has no poses")
                    add(posers, key, (path, doc))
                elif "/bedrock/pokemon/animations/" in path:
                    if not file.name.endswith(".animation.json"):
                        raise ValueError("use .animation.json")
                    if not doc["animations"]:
                        raise ValueError("empty animation export")
                    for name, clip in doc["animations"].items():
                        if not re.fullmatch(r"animation\.[a-z0-9_]+\.[a-z0-9_]+", name):
                            raise ValueError(f"invalid animation identifier {name}")
                        if not isinstance(clip, dict) or not isinstance(clip.get("bones", {}), dict):
                            raise ValueError(f"invalid animation {name}")
                        add(clips, name, clip)
                    effects.append((path, doc))
                elif "/bedrock/pokemon/resolvers/" in path:
                    resolvers.append((path, doc))
                elif "/bedrock/particles/" in path:
                    if not file.name.endswith(".particle.json"):
                        raise ValueError("use .particle.json")
                    desc = doc["particle_effect"]["description"]
                    add(particles, desc["identifier"], (path, desc))
                    effects.append((path, doc))
                else:
                    warnings.append(f"{path}: unsupported Bedrock path, check asset location")

    for file in sorted(root.glob("data/*/**/*.json")):
        path = file.relative_to(root)
        namespace, category = path.parts[1:3]
        with check(path):
            if category == "action_effects":
                effects.append((path, json.loads(file.read_bytes())))
            elif category in ("species", "species_additions"):
                doc = json.loads(file.read_bytes())
                target = doc.get("target", namespace + ":" + file.stem)
                if category == "species" and doc.get("implemented", True):
                    expected[target].add(frozenset())
                for form in doc.get("forms", []):
                    raw = form.get("aspects", [])
                    if not isinstance(raw, list) or not all(isinstance(a, str) for a in raw):
                        raise ValueError("invalid form aspects")
                    aspects = frozenset(raw)
                    if "astral_third_eye_beams" in form.get("labels", []):
                        third_eye.add((target, aspects))
                    if aspects:
                        expected[target].add(aspects)
                        if "astral" in aspects:
                            expected[target].add(aspects | {"shiny"})

    # SnowstormParticleReader strips "textures/particles/". The atlas reads "particle/".
    for path, desc in particles.values():
        with check(path):
            ref = desc["basic_render_parameters"]["texture"]
            namespace, _, name = ref.rpartition(":")
            namespace = namespace or "cobblemon"
            name = name.removeprefix("textures/particles/").removesuffix(".png")
            filename = f"assets/{namespace}/textures/particle/{name}.png"
            if filename in textures or filename in external:
                continue
            if namespace == "cobblemon" and name == "white_ball" and mega is None:
                continue
            if name.startswith(("astral_", "nimmermore_")) or not skip_external(namespace):
                missing("particle atlas texture", path, filename)
    beams = False
    for path, doc in effects:
        for node in _objects(doc):
            key = node.get("effect")
            if key == "'nimmermore:third_eye_' + q.move.type":
                beams = True
            if not isinstance(key, str) or not re.fullmatch(r"[a-z0-9_.-]+:[a-z0-9_/.-]+", key):
                continue
            if key in particles or key in external_particles:
                continue
            if key.startswith("cobblemon:mega_evolution_") and mega is None:
                continue
            if key.startswith("cobblemon:nimmermore_") or not skip_external(key.split(":")[0]):
                missing("particle effect", path, key)

    if beams:
        for element in BEAM_TYPES:
            key = "nimmermore:third_eye_" + element
            if key not in particles:
                missing("particle effect", "Third-eye timelines", key)

    local_clips = set(clips)

    def animation(name):
        group = name.split(".")[1]
        if name not in clips and group in native_clips:
            jar, entry = native_clips.pop(group)
            for ref, clip in json.loads(jar.read(entry))["animations"].items():
                clips.setdefault(ref, clip)
        return clips.get(name)

    def motion_binding(poser):
        # Variant-specific colors may use different particle-only clips. Every
        # motion, pose, condition, quirk and locator must still agree.
        if poser not in posers:
            return poser
        doc = deepcopy(posers[poser][1])
        for pose in doc["poses"].values():
            calls = pose.get("animations", [])
            for i, call in enumerate(calls):
                if not isinstance(call, str) or not call.startswith("q.bedrock(") or not call.endswith(")"):
                    continue
                match = BEDROCK.fullmatch(call[2:-1])
                if match is None:
                    continue
                clip = clips.get("animation." + ".".join(match.groups()), {})
                if set(clip) == {"loop", "particle_effects"} and clip["loop"]:
                    calls[i] = {time: [item.get("locator") for item in _objects(entries)
                                       if "effect" in item]
                                for time, entries in clip["particle_effects"].items()}
        return doc

    checked = set()

    def rig(target, path, model, poser):
        if (target, model, poser) in checked:
            return
        checked.add((target, model, poser))
        for kind, key, index in (("models", model, models), ("posers", poser, posers)):
            namespace, name = key.split(":", 1)
            if not NAME.fullmatch(namespace) or not PATH.fullmatch(name):
                raise ValueError(f"invalid {kind} reference {key}")
            if key not in index and (kind, key) not in native and not skip_external(namespace):
                missing(kind[:-1], path, key)
        upstream_bones = None
        if poser in posers:
            source, doc = posers[poser]
        elif model in models and ("posers", poser) in native:
            # An Astral draft can reuse a native JSON poser with a custom rig.
            jar, source = native["posers", poser]
            doc = json.loads(jar.read(source))
            # Compare only against an unambiguous base resolver for this species.
            # Native clips can include tracks that even the original rig lacks.
            bases = native_bases.get(target, set())
            if len(bases) == 1:
                base_poser, base_model = next(iter(bases))
                if base_poser == poser and ("models", base_model) in native:
                    archive, entry = native["models", base_model]
                    geometry, = json.loads(archive.read(entry))["minecraft:geometry"]
                    upstream_bones = {bone["name"] for bone in geometry["bones"]}
        else:
            return
        text = json.dumps(doc)
        referenced = {f"animation.{group}.{name}" for group, name in BEDROCK.findall(text)}
        for group, entries in ANIMATION_ARRAY.findall(text):
            referenced.update(f"animation.{group}.{name}" for name in LITERAL.findall(entries))
        bones = set(LOOK.findall(text))
        if doc.get("rootBone"):
            bones.add(doc["rootBone"])
        for function, args in LIMBS.findall(text):
            # Wing flap accepts an axis name before the two wing bones.
            names = LITERAL.findall(args)
            bones.update(names[-2:] if function == "sine_wing_flap" else names)
        for pose in doc["poses"].values():
            bones.update(part["part"] for part in pose.get("transformedParts", []))
            calls = [call for call in pose.get("animations", []) if isinstance(call, str)]
            if len(calls) != len(set(calls)):
                errors.append(f"{source}: duplicate pose animation")
        locators = set()
        upstream_tracks = set()
        for name in sorted(referenced):
            clip = animation(name)
            if clip is None:
                missing("animation", source, name)
                continue
            if upstream_bones is not None and name not in local_clips:
                upstream_tracks.update(clip.get("bones", {}))
            else:
                bones.update(clip.get("bones", {}))
            locators.update(node["locator"] for node in _objects(clip.get("particle_effects"))
                            if "locator" in node)
        if model in models:
            _, available, anchors = models[model]
            if upstream_bones is not None:
                # A direct poser or local clip reference is always required.
                inherited = upstream_tracks - upstream_bones - available - bones
                if inherited:
                    warnings.append(f"{model}: native animation bones also absent in {base_model}: "
                                    + ", ".join(sorted(inherited)))
                bones.update(upstream_tracks & upstream_bones)
            for key in sorted(bones - available):
                missing("bone", source, f"{key} in {model}")
            for key in sorted(locators - anchors):
                missing("locator", source, f"{key} in {model}")

    # Cobblemon applies matching variations in order, so shiny rows can inherit a rig.
    rows = defaultdict(dict)
    for path, doc in resolvers:
        with check(path):
            target = doc["species"]
            if type(doc.get("order", 0)) is not int:
                raise ValueError("resolver order must be an integer")
            if not doc["variations"]:
                raise ValueError("empty resolver")
            for row in doc["variations"]:
                aspects = row["aspects"]
                if not isinstance(aspects, list) or not all(isinstance(a, str) and a for a in aspects):
                    raise ValueError("aspects must be an array of names")
                combo = frozenset(aspects)
                if len(combo) != len(aspects) or "lucid" in combo:
                    raise ValueError("invalid aspects, use unique entries and shiny for Lucid")
                if combo in rows[target]:
                    raise ValueError(f"duplicate mapping for {target} {sorted(combo)}")
                rows[target][combo] = (doc.get("order", 0), path, row)
    for target, mappings in expected.items():
        for combo in sorted(mappings, key=sorted):
            if combo not in rows[target]:
                missing("resolver", target, sorted(combo))
    for target, options in rows.items():
        # SpawnPokemonPacket can resolve a species before its aspects arrive.
        # A registered resolver bypasses the repository's global Substitute fallback.
        if cobblemon is not None and target not in native_bases and frozenset() not in options:
            errors.append(f"{target}: missing empty-aspect fallback for spawning, "
                          "supply a low-order base resolver with model, poser and texture")
        ordered = sorted(options.items(), key=lambda item: item[1][0])
        for i, (combo, (_, path, row)) in enumerate(ordered):
            with check(path):
                merged = {}
                for subset, (_, _, base) in ordered[:i]:
                    if subset < combo:
                        merged.update(base)
                if any(subset < combo for subset, _ in ordered[i + 1:]):
                    errors.append(f"{path}: place general mappings before {sorted(combo)}")
                if {"astral", "shiny"} <= combo:
                    if not row.get("texture") or row["texture"] == merged.get("texture"):
                        errors.append(f"{path}: Lucid must supply its own shiny texture")
                    if "poser" in row and motion_binding(row["poser"]) != motion_binding(merged.get("poser")):
                        errors.append(f"{path}: Lucid must share the Astral poser")
                merged.update(row)
                for field in ("model", "poser", "texture"):
                    if not merged.get(field):
                        raise ValueError(f"missing {field} for {target} {sorted(combo)}")
                model, poser = merged["model"], merged["poser"]
                if "astral" in combo and "cobblemon:substitute" in (model.removesuffix(".geo"), poser):
                    errors.append(f"{path}: Astral form inherits Substitute, supply a model and poser")
                rig(target, path, model, poser)
                if (target, combo - {"shiny"}) in third_eye and model in models:
                    if "third_eye" not in models[model][2]:
                        missing("third_eye locator", path, model)
                size = models[model][0] if model in models else None
                texture(path, merged["texture"], size)
                for layer in merged.get("layers", []):
                    texture(path, layer["texture"], size)
