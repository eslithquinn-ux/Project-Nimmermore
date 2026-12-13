# Model asset conventions

Use lowercase snake_case for editable .bbmodel filenames, model and texture filenames, resource paths, geometry identifiers, bones, groups, locators, and animation identifiers. Update all references together when renaming. Preserve Cobblemon schema keys and case-sensitive enum values (e.g. rootBone, poseTypes, STAND, PORTRAIT). Do not rename native bones incompatibly with native animations. The packaged asset validator checks lowercase paths and Astral Jirachi identifiers. Reference: Cobblemon 1.8.4 NeoForge JAR, assets/cobblemon/bedrock/pokemon/.

## Animation policy

Use the original species’ animations for an Astral rig when bone names, parent relationships, pivots, rest rotations and required locators are compatible. Lucid shares its Astral counterpart’s animation group and normally its poser. A separate poser may select a different particle palette while keeping all motion and attachment points identical. A custom clip for a regional variant is optional future work. Original Nimmermore creatures with custom rigs need their own animation sets. Check each idle, movement and attack in isolation before enabling quirks.

For the supplied Jirachi sources, extract each ZIP and run the following from the project folder. Substitute your actual file paths. The order is Astral first and Lucid second.

```sh
python3 scripts/export_jirachi.py "astral_jirachi/astral_jirachi.bbmodel" "astral_jirachi_shiny/astral_jirachi_shiny.bbmodel"
```

This checks both texture layers, the current motion tracks and the compiled geometry. Add `--write` to refresh the two geometry files, the shared decorative loop and both particle bindings after checking your backups. The tool leaves artwork and standard actions intact. It stops if the decorative motion differs between the two uploads or if standard motion or pixels differ from the shared assets.

When reusing another species’ animation, a warning about a bone absent from the upstream rig means the same reference is missing in the original. Inspect that animation in the game. A missing bone introduced by your model is an error. See the [creator guide](CREATOR-GUIDE.md).
