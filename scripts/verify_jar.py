"""Validate the Nimmermore resources as packaged by Gradle."""

import json
import re
import struct
import sys
from pathlib import PurePosixPath
from zipfile import ZipFile


with ZipFile(sys.argv[1]) as jar:
    files = set(jar.namelist())
    for path in files:
        if path.startswith("assets/"):
            assert path == path.lower(), f"Uppercase asset path: {path}"
        if path.endswith(".json"):
            json.loads(jar.read(path))
        elif path.endswith(".png"):
            assert jar.read(path).startswith(b"\x89PNG\r\n\x1a\n"), path

    def load(path):
        return json.loads(jar.read(path))

    def asset(identifier):
        namespace, path = identifier.split(":", 1)
        return f"assets/{namespace}/{path}"

    def dimensions(path):
        return struct.unpack(">II", jar.read(path)[16:24])

    assets = "assets/nimmermore"
    bedrock = f"{assets}/bedrock/pokemon"
    species = load("data/nimmermore/species_additions/astral_jirachi.json")
    astral, = species["forms"]
    assert species["target"] == "cobblemon:jirachi"
    assert sum(astral["baseStats"].values()) == 777
    assert astral["primaryType"] == "steel" and astral["secondaryType"] == "fairy"
    assert "astral_third_type_glitch" in astral["labels"]
    assert astral["evYield"] == {"special_attack": 3}
    assert "100:astralrupture" in astral["moves"]

    resolver = load(f"{bedrock}/resolvers/0385_jirachi/1_astral_jirachi.json")
    assert [v["aspects"] for v in resolver["variations"]] == [["astral"], ["astral", "shiny"]]
    for variation in resolver["variations"]:
        model = variation["model"].split(":", 1)[1]
        geometry, = load(f"{bedrock}/models/0385_jirachi/{model}.json")["minecraft:geometry"]
        bones = {bone["name"]: bone for bone in geometry["bones"]}
        assert geometry["description"]["identifier"].islower()
        assert all(name == name.lower() for name in bones)
        assert all(name == name.lower() for bone in bones.values() for name in bone.get("locators", {}))
        assert all(bone.get("parent") in bones or "parent" not in bone for bone in bones.values())
        assert any("third_eye" in bone.get("locators", {}) for bone in bones.values())
        atlas = geometry["description"]["texture_width"], geometry["description"]["texture_height"]
        assert dimensions(asset(variation["texture"])) == atlas
        for layer in variation["layers"]:
            assert layer["emissive"] and dimensions(asset(layer["texture"])) == atlas
        name = variation["poser"].split(":", 1)[1]
        assert not variation.get("sprites"), "Astral Jirachi must use native 3D portraits"
        sprite_name = name + "_sprite.png"
        assert dimensions(f"{assets}/textures/pokemon/0385_jirachi/{sprite_name}") == (32, 32)
        assert any(isinstance(cube["uv"], dict) for bone in bones.values() for cube in bone.get("cubes", []))
        poser = load(f"{bedrock}/posers/0385_jirachi/{name}.json")
        animations = load(f"{bedrock}/animations/0385_jirachi/{name}.animation.json")["animations"]
        assert all(key == key.lower() for key in animations)
        for clip in animations.values():
            assert clip["bones"].keys() <= bones.keys()
        animation_references = list(poser["animations"].values())
        for pose in poser["poses"].values():
            animation_references.extend(pose["animations"])
        for group, clip in re.findall(r"bedrock\w*\('([^']+)', '([^']+)'", "\n".join(animation_references)):
            assert group == group.lower() and clip == clip.lower()
            if group == "jirachi":
                assert clip in {"ground_idle", "battle_idle", "ground_walk", "sleep", "left_shoulder", "right_shoulder", "blink", "cry", "recoil", "faint", "physical", "special", "status", "signature"}
            else:
                assert f"animation.{group}.{clip}" in animations
        for move, clip in poser["animations"].items():
            if move != "beam" and "'astral_beam'" in clip:
                assert f"data/nimmermore/action_effects/moves/astral_beam_{move}.json" in files
        assert f"animation.{name}.astral_rupture" in animations
        assert animations[f"animation.{name}.astral_glitch_idle"]["loop"]

    particles = {
        load(path)["particle_effect"]["description"]["identifier"]: load(path)["particle_effect"]
        for path in files
        if path.startswith(f"{assets}/bedrock/particles/") and path.endswith(".particle.json")
    }
    for effect in particles.values():
        texture = effect["description"]["basic_render_parameters"]["texture"]
        if texture.startswith("textures/particles/astral_jirachi"):
            assert f"assets/cobblemon/{texture}.png" in files
    rupture = load("data/cobblemon/action_effects/moves/astralrupture.json")["timeline"]
    assert any("astralrupture" in frame.get("animation", []) for frame in rupture)
    assert any("third_eye" in frame.get("locators", []) and "targetLocators" in frame for frame in rupture)
    assert "nimmermore:rupture_charge" in particles and "nimmermore:rupture_fracture" in particles
    assert "nimmermore:astral_beam_glitch" in particles
    assert "data/nimmermore/moves/astralrupture.js" in files
    print(f"Validated {PurePosixPath(sys.argv[1]).name}")
