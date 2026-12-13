"""Check both Blockbench 5 Jirachi sources, or re-export geometry and ambient effects with --write.

The runtime atlases already contain the supplied artwork. Verify every pixel before
writing geometry. Never overwrite textures, source models or standard action clips.
"""
import argparse
import base64
import json
import struct
import zlib
from pathlib import Path


ASSETS = Path(__file__).resolve().parents[1] / "src/main/resources/assets/nimmermore"
MODELS = ASSETS / "bedrock/pokemon/models/0385_jirachi"
TEXTURES = ASSETS / "textures/pokemon/0385_jirachi"
NAMES = ("astral_jirachi", "astral_jirachi_lucid")


def rgba_rows(png, width, height):
    """Read the non-interlaced RGBA8 PNGs in these models without an image dependency."""
    if (png[:8] != b"\x89PNG\r\n\x1a\n" or png[12:16] != b"IHDR"
            or png[16:29] != struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)):
        raise ValueError(f"Expected {width}x{height} RGBA8 PNG")
    pos = 8
    compressed = bytearray()
    while pos < len(png):
        size, kind = struct.unpack_from(">I4s", png, pos)
        end = pos + 8 + size
        if zlib.crc32(png[pos + 4:end]) != struct.unpack_from(">I", png, end)[0]:
            raise ValueError("Invalid PNG checksum")
        if kind == b"IDAT":
            compressed.extend(png[pos + 8:end])
        pos = end + 4
        if kind == b"IEND":
            break
    stride = 4 * width
    data = zlib.decompress(compressed)
    if len(data) != (stride + 1) * height:
        raise ValueError("Invalid PNG row count")
    prior = bytes(stride)
    for pos in range(0, len(data), stride + 1):
        method = data[pos]
        row = bytearray(data[pos + 1:pos + 1 + stride])
        if method > 4:
            raise ValueError("Unknown PNG filter")
        for i, value in enumerate(row):
            left = row[i - 4] if i >= 4 else 0
            above = prior[i]
            corner = prior[i - 4] if i >= 4 else 0
            if method == 4:  # PNG Paeth predictor, preserving the specified tie order
                estimate = left + above - corner
                delta = min((left, above, corner), key=lambda x: abs(estimate - x))
            else:
                delta = (0, left, above, (left + above) // 2)[method]
            row[i] = (value + delta) & 255
        prior = bytes(row)
        yield prior


def verify_atlas(model):
    name = model["model_identifier"]
    width, height = model["resolution"]["width"], model["resolution"]["height"]
    textures = model["textures"]
    if [t["render_mode"] for t in textures] != ["default", "emissive"]:
        raise ValueError("Expected the base and emissive maps in order")

    def embedded(texture):
        header, payload = texture["source"].split(",", 1)
        if (header != "data:image/png;base64" or texture["layers_enabled"]
                or not texture["visible"] or not texture["internal"]):
            raise ValueError("Expected visible, embedded, flattened PNG textures")
        return rgba_rows(base64.b64decode(payload, validate=True), width, height)

    def runtime(layer):
        return rgba_rows((TEXTURES / f"{name}_{layer}.png").read_bytes(), width * 2, height)

    # The right half is reserved for _glow shells. The emissive layer must
    # leave the left half transparent, even where both maps have color.
    for y, (base, glow, atlas, emission) in enumerate(zip(
            *map(embedded, textures), runtime("base"), runtime("emissive"), strict=True)):
        if atlas != base + glow or emission != bytes(width * 4) + glow:
            raise ValueError(f"{name}: atlas row {y} differs from embedded textures. Review the artwork first.")


def pivot(xyz):
    x, y, z = xyz
    return [-x, y, z]


def rotation(xyz):
    x, y, z = xyz
    return [-x, -y, z]


def cube(element, width, height):
    start, end = element["from"], element["to"]
    result = {"origin": [-end[0], start[1], start[2]],
              "size": [round(b - a, 8) for a, b in zip(start, end, strict=True)]}
    if "inflate" in element:
        result["inflate"] = element["inflate"]
    if any(element.get("rotation", [])):
        result.update(pivot=pivot(element["origin"]), rotation=rotation(element["rotation"]))

    # Blockbench stores local UVs for both layers. Existing Nimmermore atlases
    # split them horizontally to avoid applying emission to the underlying cubes.
    offset = width if element["name"].endswith("_glow") else 0
    faces = {}
    for direction, face in element["faces"].items():
        if face["texture"] is None:
            continue
        if face["texture"] != 0 or face.get("rotation"):
            raise ValueError(f"Unexpected face material or UV rotation on {element['name']}")
        u, v, s, t = face["uv"]
        if not (0 <= u <= width and 0 <= s <= width and 0 <= v <= height and 0 <= t <= height):
            raise ValueError(f"UV outside the source texture on {element['name']}")
        if direction in ("up", "down"):
            u, v, s, t = s, t, u, v
        faces[direction] = {"uv": [u + offset, v], "uv_size": [s - u, t - v]}
    if element["box_uv"]:
        if len(faces) != 6:
            raise ValueError(f"Incomplete box UV on {element['name']}")
        u, v = element.get("uv_offset", [0, 0])
        result["uv"] = [u + offset, v]
        if element.get("mirror_uv"):
            result["mirror"] = True
    else:
        result["uv"] = faces
    return result


def geometry(model):
    width, height = model["resolution"]["width"], model["resolution"]["height"]
    groups = {g["uuid"]: g for g in model["groups"]}
    elements = {e["uuid"]: e for e in model["elements"]}
    if len(set(groups) | set(elements)) != len(model["groups"]) + len(model["elements"]):
        raise ValueError("Duplicate Blockbench UUID")
    bones = {}

    def visit(node, parent=None):
        group = groups.pop(node["uuid"])
        name = group["name"]
        if name in bones or not group["export"] or group["mirror_uv"]:
            raise ValueError(f"Unsupported or duplicate group {name}")
        bone = {"name": name, "pivot": pivot(group["origin"])}
        bones[name] = bone
        if parent:
            bone["parent"] = parent
        if any(group["rotation"]):
            bone["rotation"] = rotation(group["rotation"])
        for child in node["children"]:
            if isinstance(child, dict):
                visit(child, name)
                continue
            element = elements.pop(child)
            if not element.get("export", True):
                raise ValueError(f"Disabled element {element['name']}")
            if element["type"] == "cube":
                bone.setdefault("cubes", []).append(cube(element, width, height))
            elif element["type"] == "locator" and not any(element["rotation"]):
                bone.setdefault("locators", {})[element["name"]] = pivot(element["position"])
            else:
                raise ValueError(f"Unsupported element {element['name']}")

    root, = model["outliner"]
    visit(root)
    if groups or elements:
        raise ValueError("Unattached groups or elements in source model")
    # Keep the existing battle anchors and culling bounds; they are adapter
    # metadata rather than visible geometry. Bind special to the source eye.
    body = bones["body"]["locators"]
    for key, xyz in {"root": [0, 0, 0], "target": [0, 11, -1.7],
                     "middle": [0, 11, 0], "physical": [0, 10, -2]}.items():
        body.setdefault(key, xyz)
    torso = bones["torso"]["locators"]
    torso.setdefault("special", torso["third_eye"])
    description = {"identifier": "geometry." + model["model_identifier"],
                   "texture_width": width * 2, "texture_height": height,
                   "visible_bounds_width": 3, "visible_bounds_height": 3,
                   "visible_bounds_offset": [0, 0.75, 0]}
    return {"format_version": "1.12.0",
            "minecraft:geometry": [{"description": description, "bones": list(bones.values())}]}


GROUP = "animation.astral_jirachi."
OVERLAY = GROUP + "astral_glitch_idle"
ANIMATIONS = ASSETS / "bedrock/pokemon/animations/0385_jirachi/astral_jirachi.animation.json"


def decorative(name):
    return "glitch" in name or name.startswith(("ancient_", "halo_", "astral_halo"))


def cubic(u, a, b, c, d):
    return round((1-u)**3*a + 3*(1-u)**2*u*b + 3*(1-u)*u*u*c + u**3*d, 6)


def motion_channel(frames):
    """Preserve hard jumps and sample Blockbench's cubic ear and ribbon curves."""
    timeline = {}
    previous = None
    for frame in sorted(frames, key=lambda x: x["time"]):
        time = frame["time"]
        point, = frame["data_points"]
        flip = {"position": "x", "rotation": "xy", "scale": ""}[frame["channel"]]
        sign = [-1 if axis in flip else 1 for axis in "xyz"]
        value = [float(point[axis]) * s for axis, s in zip("xyz", sign)]
        if str(time) in timeline or frame["interpolation"] not in ("step", "linear", "bezier"):
            raise ValueError(f"Unsupported or duplicate decorative key at {time}")
        key = value
        if previous is not None:
            start, left = previous
            if start["interpolation"] == "step" and left != value:
                key = {"pre": left, "post": value}
            if start["interpolation"] == "bezier":
                # These files use synchronized time handles across all three axes.
                right_dt, = set(start["bezier_right_time"])
                left_dt, = set(frame["bezier_left_time"])
                for u in (0.25, 0.5, 0.75):
                    t = cubic(u, start["time"], start["time"] + right_dt, time + left_dt, time)
                    timeline[str(t)] = [
                        cubic(u, a, a + s * r, b + s * l, b)
                        for a, b, s, r, l in zip(left, value, sign, start["bezier_right_value"],
                                                  frame["bezier_left_value"])]
        timeline[str(time)] = key
        previous = frame, value
    return timeline


def decoration(model):
    source, = [a for a in model["animations"] if a["name"].endswith(".astral_glitch_idle")]
    if source["length"] != 4 or source["loop"] != "loop":
        raise ValueError("Expected the four-second decorative loop")
    bones = {}
    groups = {g["uuid"]: g["name"] for g in model["groups"]}
    for uid, track in source["animators"].items():
        if uid == "effects" or not track.get("keyframes"):
            continue
        name = groups[uid]
        if not decorative(name) or name != track["name"] or name in bones:
            raise ValueError(f"Unexpected decorative bone {name}")
        frames = track["keyframes"]
        bones[name] = {ch: motion_channel([f for f in frames if f["channel"] == ch])
                       for ch in sorted({f["channel"] for f in frames})}
    if len(bones) != 22:
        raise ValueError("Incomplete Jirachi decorative rig")
    effects = []
    for frame in source["animators"]["effects"]["keyframes"]:
        point, = frame["data_points"]
        if frame["time"] != 0 or not point["bind_to_actor"]:
            raise ValueError("Expected attached particles triggered on pose entry")
        identifier = Path(point["file"]).name.removesuffix(".particle.json")
        effects.append({"effect": "nimmermore:" + identifier, "locator": point["locator"]})
    if sorted(effect["locator"] for effect in effects) != ["astral_enchant", "astral_portal"]:
        raise ValueError("Expected one enchant and one portal trigger")
    return {"loop": True, "animation_length": 4, "bones": bones}, {
        "loop": True, "particle_effects": {"0.0": effects}}


def verify_motion(model, clips):
    """Compare every retained key with the shared runtime clip in Bedrock coordinates."""
    source = {a["name"].split(".")[-1]: a for a in model["animations"]}
    groups = {g["uuid"]: g["name"] for g in model["groups"]}
    count = 0

    def axis(value, invert):
        try:
            return float(value) * (-1 if invert else 1)
        except ValueError:  # Preserve MoLang expressions.
            return f"-({value})" if invert else value

    for key, clip in clips.items():
        original = source[key.split(".")[-1]]
        if (clip["animation_length"] != original["length"]
                or clip.get("loop", False) != (original["loop"] == "loop")):
            raise ValueError(f"{key}: length or loop differs")
        expected = {}
        for uid, track in original["animators"].items():
            if uid == "effects" or not track.get("keyframes"):
                continue
            name = groups[uid]
            # Both source projects repeat the same decorative overlay in each action.
            if decorative(name):
                continue
            if name != track["name"] or track.get("rotation_global") or track.get("quaternion_interpolation"):
                raise ValueError(f"{key}: unsupported animator for {name}")
            for frame in track["keyframes"]:
                channel = frame["channel"]
                flips = {"rotation": "xy", "position": "x", "scale": ""}[channel]
                points = [[axis(p[a], a in flips) for a in "xyz"] for p in frame["data_points"]]
                mode = frame["interpolation"]
                if len(points) not in (1, 2) or mode not in ("linear", "catmullrom"):
                    raise ValueError(f"{key}: unsupported interpolation for {name}")
                value = {"post": points[-1]}
                if len(points) == 2:
                    value["pre"] = points[0]
                if mode == "catmullrom":
                    value["lerp_mode"] = mode
                elif len(points) == 1:
                    value = points[0]
                frames = expected.setdefault(name, {}).setdefault(channel, {})
                if frame["time"] in frames:
                    raise ValueError(f"{key}: duplicate key on {name}")
                frames[frame["time"]] = value
                count += 1
        actual = {
            bone: {ch: {0: data} if isinstance(data, list) else {float(t): v for t, v in data.items()}
                   for ch, data in channels.items()}
            for bone, channels in clip["bones"].items()
        }
        if actual != expected or "particle_effects" in clip:
            raise ValueError(f"{key}: motion differs from {model['model_identifier']}")
    if len(clips) != 14:
        raise ValueError("Expected the 14 standard Jirachi actions")
    print(f"Matched {count} keyframes in {len(clips)} shared actions")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("astral", type=Path)
    parser.add_argument("lucid", type=Path)
    parser.add_argument("--write", action="store_true", help="Rebuild geometry and shared ambient effects")
    args = parser.parse_args()
    outputs = {}
    doc = json.loads(ANIMATIONS.read_bytes())
    clips = doc["animations"]
    ambient = [GROUP + variant + "_particles" for variant in ("astral", "lucid")]
    standard = {key: value for key, value in clips.items() if key not in (OVERLAY, *ambient)}
    shared = None
    for name, path, trigger in zip(NAMES, (args.astral, args.lucid), ambient):
        model = json.loads(path.read_bytes())
        if model["model_identifier"] != name or model["meta"]["model_format"] != "bedrock":
            parser.error(f"Expected the {name} Bedrock project")
        verify_atlas(model)
        verify_motion(model, standard)
        overlay, effects = decoration(model)
        if shared is not None and shared != overlay:
            parser.error("Astral and Lucid decorative motion differs")
        shared = overlay
        clips[trigger] = effects
        result = geometry(model)
        outputs[MODELS / f"{name}.nimmergeo.json"] = result
        print(f"{name}: verified both atlas layers, {len(model['groups'])} bones, "
              f"{sum(e['type'] == 'cube' for e in model['elements'])} cubes")
    clips[OVERLAY] = shared
    outputs[ANIMATIONS] = doc
    for path, result in outputs.items():
        if args.write:
            path.write_bytes((json.dumps(result, separators=(",", ":"), allow_nan=False) + "\n").encode())
        if json.loads(path.read_bytes()) != result:
            parser.error(f"{path.name} differs from the source export")
    print("Both models match one shared decorative loop and their own particle triggers.")


if __name__ == "__main__":
    main()
