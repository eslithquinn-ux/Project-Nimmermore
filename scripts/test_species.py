"""Mutation and workflow checks. All writes are confined to temporary copies."""
import json
import shutil
import tempfile
import unittest
from pathlib import Path
from zipfile import ZipFile

from create import generate
from validate import LANG, ROOT, PROJECT, add_draft, overlay, read, validate


class SpeciesChecks(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.cob = ZipFile(PROJECT / "libs/cobblemon.jar")
        cls.addClassCleanup(cls.cob.close)

    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = shutil.copytree(ROOT, Path(tmp.name) / "copy")
        self.draft = Path(tmp.name) / "draft"
        self.data = self.root / "data/nimmermore"
        self.species = self.data / "species/dreambond_test.json"
        self.astral = self.data / "species_additions/astral_jirachi.json"

    def errors(self):
        return "\n".join(validate(self.root, self.cob)[0])

    def test_bad_json(self):
        for text in ('{"bad":1, "bad":2}', '{', '{"a":NaN}'):
            with self.subTest(text=text):
                self.species.write_text(text)
                self.assertIn(self.species.name, self.errors())

    def test_ability_and_move(self):
        doc = read(self.species)
        doc.update(abilities=["h:missingability"], moves=["1:missingmove"])
        self.species.write_text(json.dumps(doc))
        errors = self.errors()
        self.assertIn("unknown move", errors)
        self.assertIn("unknown ability", errors)

    def test_bad_target(self):
        doc = read(self.astral)
        doc["target"] = "cobblemon:missing"
        self.astral.write_text(json.dumps(doc))
        self.assertIn("unknown species", self.errors())

    def test_reference_learnset(self):
        native = json.loads(self.cob.read("data/cobblemon/species/generation3/jirachi.json"))
        self.assertEqual(read(self.astral)["forms"][0]["moves"], native["moves"])

    def test_broken_spawn(self):
        generate("species", "example", self.draft, number=20001)
        spawn = next(self.draft.rglob("spawn_pool_world/*.json"))
        obj = read(spawn)
        obj["spawns"][0]["pokemon"] = "nimmermore:missing"
        spawn.write_text(json.dumps(obj))
        overlay(self.root, self.draft)
        self.assertIn("unknown species nimmermore:missing", self.errors())

    def test_illegal_types(self):
        doc = read(self.astral)
        doc["forms"][0]["labels"].append("astral_third_type_soul")
        self.astral.write_text(json.dumps(doc))
        self.assertIn("third type requires", self.errors())

    def test_ambiguous_mapping(self):
        doc = read(self.species)
        doc["forms"] *= 2
        self.species.write_text(json.dumps(doc))
        self.assertIn("duplicate form mapping", self.errors())

    def test_broken_evolution(self):
        doc = read(self.species)
        doc["evolutions"].append(read(PROJECT / "templates/level_evolution.json"))
        self.species.write_text(json.dumps(doc))
        self.assertIn("unknown species nimmermore:next", self.errors())

    def test_malformed_dreambound(self):
        doc = read(self.species)
        doc["forms"][0]["abilities"] = ["runaway"]
        self.species.write_text(json.dumps(doc))
        self.assertIn("invalid Dreambound", self.errors())

    def test_duplicate_species(self):
        duplicate = self.species.parent / "other" / self.species.name
        duplicate.parent.mkdir()
        shutil.copyfile(self.species, duplicate)
        self.assertIn("duplicate species", self.errors())

    def test_missing_art(self):
        for kind in ("astral", "mega"):
            folder = self.draft / kind
            rows = generate(kind, "flygon", folder)
            self.assertEqual(len(rows), 2)
            overlay(self.root, folder)
            self.assertIn("missing model", self.errors())

    def test_collision_and_invalid_path(self):
        with self.assertRaises(ValueError):
            generate("species", "../invalid", self.draft, number=20001)
        generate("species", "dreambond_test", self.draft, number=20001)
        with self.assertRaises(FileExistsError):
            generate("species", "test", self.draft, number=20002)
        with self.assertRaisesRegex(ValueError, "Existing translation|overwrite"):
            overlay(self.root, self.draft)

    def test_complete_draft_with_test_only_native_references(self):
        generate("species", "test_star", self.draft, number=20001, dreambond=True, soulbond=True)
        resolver = next(self.draft.rglob("resolvers/*/*.json"))
        native = read(self.root / "assets/nimmermore/bedrock/pokemon/resolvers/dreambond_test.json")
        native["species"] = "nimmermore:test_star"
        resolver.write_text(json.dumps(native))
        old = (self.root / LANG).read_bytes()
        copy = shutil.copytree(self.root, self.root.parent / "merged")
        overlay(copy, self.draft)
        self.assertEqual(validate(copy, self.cob)[0], [])
        add_draft(self.root, copy, self.draft, old)
        self.assertEqual(self.errors(), "")
        self.assertEqual(read(self.root / LANG)["nimmermore.species.teststar.name"], "Test Star")
        self.assertFalse(read(self.data / "spawn_pool_world/test_star.json")["enabled"])
        self.assertEqual(read(self.species), read(ROOT / self.species.relative_to(self.root)))
