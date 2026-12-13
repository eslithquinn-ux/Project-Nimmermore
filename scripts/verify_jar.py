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
    assert astral["baseStats"] == {"hp": 127, "attack": 77, "defence": 117,
                                   "special_attack": 177, "special_defence": 147, "speed": 132}
    assert astral["abilities"] == ["serenegrace", "magicguard", "h:adaptability"]
    assert sum(astral["baseStats"].values()) == 777
    dream = load("data/nimmermore/species/dreambond_test.json")
    assert {"dreambond", "soulbond"} <= set(dream["labels"])
    assert sum(dream["baseStats"].values()) == 325
    assert sum(dream["forms"][0]["baseStats"].values()) == 435
    mixins = load("nimmermore.mixins.json")
    for mixin in mixins["mixins"] + mixins["client"]:
        assert mixins["package"].replace(".", "/") + "/" + mixin + ".class" in files, mixin
    for palette in ("astral_jirachi", "astral_jirachi_shiny"):
        texture = f"assets/cobblemon/textures/particle/{palette}_particles.png"
        assert jar.read(texture) == jar.read(texture.replace("/particle/", "/particles/"))
    assert astral["primaryType"] == "steel" and astral["secondaryType"] == "fairy"
    assert "astral_third_type_glitch" in astral["labels"]
    assert astral["evYield"] == {"special_attack": 3}

    resolver = load(f"{bedrock}/resolvers/0385_jirachi/1_astral_jirachi.json")
    assert [v["aspects"] for v in resolver["variations"]] == [["astral"], ["astral", "shiny"]]
    name = "astral_jirachi"
    assert {v["poser"] for v in resolver["variations"]} == {"nimmermore:" + name}
    poser = load(f"{bedrock}/posers/0385_jirachi/{name}.json")
    animations = load(f"{bedrock}/animations/0385_jirachi/{name}.animation.json")["animations"]
    standard = {"battle_idle", "ground_idle", "ground_walk", "sleep", "blink", "left_shoulder",
                "right_shoulder", "cry", "recoil", "faint", "physical", "special", "status", "signature"}
    assert set(animations) == {f"animation.{name}.{clip}" for clip in standard}
    references = re.findall(r"bedrock\w*\('([^']+)', '([^']+)'", json.dumps(poser))
    assert set(references) == {(name, clip) for clip in standard}
    for pose in poser["poses"].values():
        assert sum("q.bedrock(" in call for call in pose["animations"]) == 1
    rig = None
    for variation in resolver["variations"]:
        model = variation["model"].split(":", 1)[1]
        geometry, = load(f"{bedrock}/models/0385_jirachi/{model}.json")["minecraft:geometry"]
        bones = {bone["name"]: bone for bone in geometry["bones"]}
        assert geometry["description"]["identifier"].islower()
        assert bones["middle"]["parent"] == "head"
        assert bones["middle"]["rotation"] == [22.5, 0, 0], "Incorrect middle bone rest rotation"
        assert all(name == name.lower() for name in bones)
        assert all(name == name.lower() for bone in bones.values() for name in bone.get("locators", {}))
        assert all(bone.get("parent") in bones or "parent" not in bone for bone in bones.values())
        assert any("third_eye" in bone.get("locators", {}) for bone in bones.values())
        atlas = geometry["description"]["texture_width"], geometry["description"]["texture_height"]
        assert dimensions(asset(variation["texture"])) == atlas
        for layer in variation["layers"]:
            assert layer["emissive"] and dimensions(asset(layer["texture"])) == atlas
        assert not variation.get("sprites"), "Astral Jirachi must use native 3D portraits"
        sprite_name = model.removesuffix(".nimmergeo") + "_sprite.png"
        assert dimensions(f"{assets}/textures/pokemon/0385_jirachi/{sprite_name}") == (32, 32)
        assert any(isinstance(cube["uv"], dict) for bone in bones.values() for cube in bone.get("cubes", []))
        for clip in animations.values():
            assert clip["bones"].keys() <= bones.keys()
            assert "particle_effects" not in clip
        # Both exports must give each animated bone the same rest transform.
        transforms = {key: (bone.get("parent"), bone["pivot"], bone.get("rotation", [0, 0, 0]))
                      for key, bone in bones.items()}
        if rig is not None:
            assert transforms == rig, "Different Astral and Lucid rigs"
        rig = transforms

    # Check the retained move timelines can fall back to a real Jirachi action.
    timelines = [path for path in files if path.startswith("data/nimmermore/action_effects/moves/third_eye_")
                 and path.endswith(".json")]
    assert len(timelines) >= 46
    for path in timelines:
        actions = [frame["animation"] for frame in load(path)["timeline"] if frame["type"] == "animation"]
        assert actions and all(set(keys) & poser["animations"].keys() for keys in actions), path

    particles = {
        load(path)["particle_effect"]["description"]["identifier"]: load(path)["particle_effect"]
        for path in files
        if path.startswith(f"{assets}/bedrock/particles/") and path.endswith(".particle.json")
    }
    for effect in particles.values():
        texture = effect["description"]["basic_render_parameters"]["texture"]
        if texture.startswith("textures/particles/astral_jirachi"):
            assert f"assets/cobblemon/{texture}.png" in files
    assert "nimmermore:third_eye_glitch" in particles
    print(f"Validated {PurePosixPath(sys.argv[1]).name}")
