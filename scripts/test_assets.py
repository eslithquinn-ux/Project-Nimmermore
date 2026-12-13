"""Mutation tests for the shipped Astral/Lucid reference. Never write into src/."""

import json
import shutil
import tempfile
import unittest
from io import BytesIO
from pathlib import Path
from zipfile import ZipFile

from assets import validate_assets
from export_jirachi import motion_channel


class AssetChecks(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        source = Path(__file__).resolve().parents[1] / "src/main/resources"
        self.root = shutil.copytree(source, Path(temp.name) / "resources")
        self.pokemon = self.root / "assets/nimmermore/bedrock/pokemon"
        self.resolver = self.pokemon / "resolvers/0385_jirachi/1_astral_jirachi.json"
        self.model = self.pokemon / "models/0385_jirachi/astral_jirachi.nimmergeo.json"
        self.clips = self.pokemon / "animations/0385_jirachi/astral_jirachi.animation.json"

    def edit(self, path, mutate):
        doc = json.loads(path.read_bytes())
        mutate(doc)
        path.write_text(json.dumps(doc), encoding="utf-8")

    def errors(self):
        errors = []
        validate_assets(self.root, errors, [])
        return "\n".join(errors)

    def test_reference(self):
        self.assertEqual(self.errors(), "")

    def test_jirachi_spawn_before_aspects(self):
        path = self.resolver.with_name("jirachi_substitute_fallback.json")
        fallback = json.loads(path.read_bytes())
        self.assertLess(fallback["order"], 0)
        self.assertEqual(fallback["variations"][0]["aspects"], [])
        self.assertEqual(fallback["variations"][0]["poser"], "cobblemon:substitute")
        path.unlink()
        errors = []
        # A dependency with no native base resolver reproduces the 1.8.4 gap.
        with ZipFile(BytesIO(), "w") as empty:
            validate_assets(self.root, errors, [], empty)
        self.assertIn("cobblemon:jirachi: missing empty-aspect fallback", "\n".join(errors))

    def test_astral_may_not_inherit_substitute(self):
        self.edit(self.resolver, lambda d: d["variations"][0].pop("poser"))
        self.assertIn("Astral form inherits Substitute", self.errors())

    def test_missing_lucid(self):
        self.edit(self.resolver, lambda d: d["variations"].pop())
        self.assertIn("missing resolver ['astral', 'shiny']", self.errors())

    def test_wrong_order(self):
        self.edit(self.resolver, lambda d: d["variations"].reverse())
        self.assertIn("place general mappings before", self.errors())

    def test_missing_clip(self):
        self.edit(self.clips, lambda d: d["animations"].pop("animation.astral_jirachi.blink"))
        self.assertIn("missing animation animation.astral_jirachi.blink", self.errors())

    def test_bad_rig(self):
        self.edit(self.clips, lambda d: d["animations"]["animation.astral_jirachi.cry"]
                  ["bones"].update({"ghost_bone": {}}))
        self.assertIn("missing bone ghost_bone", self.errors())

    def test_lucid_shares_astral_motion(self):
        self.edit(self.resolver, lambda d: d["variations"][1].update(poser="cobblemon:eevee"))
        self.assertIn("Lucid must share the Astral poser", self.errors())

    def test_lucid_cannot_replace_motion_with_an_effect(self):
        path = self.pokemon / "posers/0385_jirachi/astral_jirachi_lucid.json"
        self.edit(path, lambda d: d["poses"]["standing"]["animations"].remove(
            "q.bedrock('astral_jirachi', 'astral_glitch_idle')"))
        self.assertIn("Lucid must share the Astral poser", self.errors())

    def test_duplicate_overlay(self):
        path = self.pokemon / "posers/0385_jirachi/astral_jirachi.json"
        self.edit(path, lambda d: d["poses"]["walking"]["animations"].append(
            "q.bedrock('astral_jirachi', 'astral_glitch_idle')"))
        self.assertIn("duplicate pose animation", self.errors())

    def test_missing_lucid_enchant(self):
        (self.root / "assets/nimmermore/bedrock/particles/astral_jirachi_shiny_astral_enchant.particle.json").unlink()
        self.assertIn("missing particle effect nimmermore:astral_jirachi_shiny_astral_enchant", self.errors())

    def test_glitch_switch_is_abrupt(self):
        def frame(t, width):
            return {"channel": "scale", "time": t, "interpolation": "step",
                    "data_points": [{"x": width, "y": 1, "z": 1}]}

        timeline = motion_channel([frame(0, 0.001), frame(0.0833, 1.7)])
        self.assertEqual(timeline["0.0833"], {"pre": [0.001, 1, 1], "post": [1.7, 1, 1]})

    def test_lucid_cannot_move_a_particle_anchor(self):
        def move_anchor(doc):
            clip = doc["animations"]["animation.astral_jirachi.lucid_particles"]
            clip["particle_effects"]["0.0"][0]["locator"] = "root"

        self.edit(self.clips, move_anchor)
        self.assertIn("Lucid must share the Astral poser", self.errors())

    def test_bad_pivot(self):
        self.edit(self.model, lambda d: d["minecraft:geometry"][0]["bones"][0]
                  .update(pivot=[0, "up", 1]))
        self.assertIn("invalid pivot", self.errors())

    def test_native_poser_checks_local_rig(self):
        def use_native(doc):
            for row in doc["variations"]:
                row["poser"] = "cobblemon:fixture"

        self.edit(self.resolver, use_native)
        prefix = "assets/cobblemon/bedrock/pokemon/"
        poser = {"rootBone": "jirachi", "poses": {"walking": {"animations": [
            "q.biped_walk(1, 1, 'left_foot', 'right_foot')",
            "q.bedrock('fixture', 'walk')",
        ], "quirks": ["q.bedrock_quirk('fixture', q.array('blink', 'hop'))"]}}}
        animations = {"animations": {"animation.fixture.walk": {"bones": {"tail": {}}},
                                     "animation.fixture.blink": {"bones": {}}}}
        errors = []
        with ZipFile(BytesIO(), "w") as archive:
            archive.writestr(prefix + "posers/fixture.json", json.dumps(poser))
            archive.writestr(prefix + "animations/fixture.animation.json", json.dumps(animations))
            validate_assets(self.root, errors, [], archive)
        messages = "\n".join(errors)
        self.assertIn("missing bone left_foot", messages)
        self.assertIn("missing bone tail", messages)
        self.assertIn("missing animation animation.fixture.hop", messages)
        self.assertNotIn("missing animation animation.fixture.blink", messages)

    def test_only_preexisting_native_track_gaps_warn(self):
        def use_native(doc):
            for row in doc["variations"]:
                row["poser"] = "cobblemon:fixture"

        self.edit(self.resolver, use_native)
        prefix = "assets/cobblemon/bedrock/pokemon/"
        # The base and draft both lack jaw. Only the draft lacks tail.
        base = {"species": "cobblemon:jirachi", "variations": [{
            "aspects": [], "poser": "cobblemon:fixture", "model": "cobblemon:base.geo",
            "texture": "cobblemon:textures/base.png",
        }]}
        geometry = {"minecraft:geometry": [{"bones": [{"name": "jirachi"}, {"name": "tail"}]}]}
        poser = {"rootBone": "missing_root", "poses": {"walking": {"animations": [
            "q.look('missing_head')", "q.biped_walk(1, 1, 'left_foot', 'right_foot')",
            "q.bedrock('fixture', 'walk')", "q.bedrock('astral_jirachi', 'cry')",
        ]}}}
        names = ("jaw", "tail", "missing_root", "missing_head", "left_foot", "local_bone")
        clips = {"animations": {"animation.fixture.walk": {"bones": {key: {} for key in names}}}}
        self.edit(self.clips, lambda d: d["animations"]["animation.astral_jirachi.cry"]
                  ["bones"].update({"local_bone": {}}))

        errors, warnings = [], []
        with ZipFile(BytesIO(), "w") as archive:
            archive.writestr(prefix + "resolvers/base.json", json.dumps(base))
            archive.writestr(prefix + "models/base.geo.json", json.dumps(geometry))
            archive.writestr(prefix + "posers/fixture.json", json.dumps(poser))
            archive.writestr(prefix + "animations/fixture.animation.json", json.dumps(clips))
            validate_assets(self.root, errors, warnings, archive)
        messages = "\n".join(errors)
        self.assertNotIn("missing bone jaw", messages)
        self.assertTrue(any("cobblemon:base.geo: jaw" in line for line in warnings))
        for key in names[1:]:
            self.assertIn(f"missing bone {key}", messages)

    def test_cycle(self):
        self.edit(self.model, lambda d: d["minecraft:geometry"][0]["bones"][0]
                  .update(parent="jirachi"))
        self.assertIn("bone parent cycle", self.errors())

    def test_missing_atlas(self):
        (self.root / "assets/cobblemon/textures/particle/astral_jirachi_particles.png").unlink()
        self.assertIn("missing particle atlas texture", self.errors())

    def test_missing_effect(self):
        (self.root / "assets/nimmermore/bedrock/particles/third_eye_fire.particle.json").unlink()
        self.assertIn("missing particle effect nimmermore:third_eye_fire", self.errors())

    def test_duplicate_clip(self):
        shutil.copyfile(self.clips, self.clips.with_name("second.animation.json"))
        self.assertIn("duplicate identifier animation.", self.errors())

    def test_malformed_png(self):
        next(self.root.rglob("astral_jirachi_base.png")).write_bytes(b"bad")
        self.assertIn("invalid PNG signature", self.errors())

    def test_missing_texture(self):
        next(self.root.rglob("astral_jirachi_lucid_base.png")).unlink()
        self.assertIn("missing texture nimmermore:", self.errors())


if __name__ == "__main__":
    unittest.main()
