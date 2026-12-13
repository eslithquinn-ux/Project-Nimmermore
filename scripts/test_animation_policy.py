"""Generate isolated drafts against the pinned Cobblemon archive."""
import json
import tempfile
import unittest
from pathlib import Path
from zipfile import ZipFile

from assets import validate_assets
from create import PROJECT, generate


class AnimationPolicy(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.draft = Path(temp.name) / "draft"

    def test_native_base_poser_and_one_regional_form(self):
        for key in ("eevee", "absol", "flygon"):
            with self.subTest(key=key):
                folder = self.draft / key
                astral, lucid = generate("astral", key, folder)
                self.assertEqual(astral["poser"], f"cobblemon:{key}")
                self.assertEqual(astral["poser"], lucid["poser"])
                self.assertEqual(astral["model"], lucid["model"])
                self.assertEqual(astral["aspects"], ["astral"])
                self.assertEqual(lucid["aspects"], ["astral", "shiny"])
                self.assertNotEqual(astral["texture"], lucid["texture"])
                self.assertTrue(lucid["texture"].endswith("_lucid.png"))
                self.assertFalse(list(folder.rglob("animations")))
                self.assertFalse(list(folder.rglob("posers")))
                data = folder / "data/nimmermore"
                self.assertFalse((data / "species").exists())
                self.assertFalse((data / "dex_entries").exists())
                addition = json.loads((data / f"species_additions/astral_{key}.json").read_bytes())
                self.assertEqual(addition["target"], "cobblemon:" + key)
                self.assertEqual([f["aspects"] for f in addition["forms"]], [["astral"]])
                dex = json.loads((data / f"dex_entry_additions/astral_{key}.json").read_bytes())
                self.assertEqual(dex["entryId"], addition["target"])
                self.assertEqual([f["displayForm"] for f in dex["forms"]], ["Astral"])

    def test_native_gender_resolver_cannot_replace_astral_rig(self):
        generate("astral", "eevee", self.draft)
        doc = json.loads(next(self.draft.rglob("resolvers/*/*.json")).read_bytes())
        self.assertGreater(doc["order"], 1)  # 1.8.4 uses order 1 for the female model.

    def test_unverified_poser_blocks_import(self):
        # Meowth has a native resolver but no JSON poser in the 1.8.4 JAR.
        rows = generate("astral", "meowth", self.draft)
        self.assertTrue(all("poser" not in row for row in rows))
        errors = []
        with ZipFile(PROJECT / "libs/cobblemon.jar") as archive:
            validate_assets(self.draft, errors, [], archive)
        self.assertIn("missing poser", "\n".join(errors))

    def test_original_rigs_still_receive_custom_posers(self):
        generate("species", "test_star", self.draft, number=20001, dreambond=True)
        for key in ("test_star", "test_star_dreambound"):
            path = next(self.draft.rglob(f"posers/*/{key}.json"))
            poser = json.loads(path.read_bytes())
            self.assertEqual(poser["rootBone"], key)
            self.assertEqual(poser["animations"]["cry"], f"q.bedrock_stateful('{key}', 'cry')")
        self.assertTrue(list(self.draft.rglob("animations")))
