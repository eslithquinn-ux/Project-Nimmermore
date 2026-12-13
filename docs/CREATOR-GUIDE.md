# Create a Pokémon for Nimmermore

Work on a local copy. Keep editable Blockbench projects and original artwork outside the mod. This workflow creates ordinary Cobblemon JSON and lets you edit it directly. All examples below are temporary design exercises. They do not add canon or wild spawns to the shipped mod.

## 1. Prepare the tools

Install a Java 21 JDK, Gradle 8.12.1, Python 3.11 or newer and Node.js 20 or newer. Open a terminal in the folder containing `build.gradle`. On Windows replace `python3` with `py -3` if needed.

```sh
python3 scripts/dependencies.py
python3 scripts/validate.py --mega libs/mega.jar
```

The first command downloads Cobblemon 1.8.4 and Mega Showdown 1.4 from Modrinth into the ignored `libs` folder and checks SHA-512. If you already have the exact NeoForge builds you can copy them there as `cobblemon.jar` and `mega.jar`. The script verifies existing files and stops on a mismatch. Only use trusted scripts and JARs.

## 2. Choose one draft

```sh
python3 scripts/create.py species test_star --name "Test Star" --number 20001 --dreambond --soulbond --out drafts/test_star
python3 scripts/create.py astral eevee --out drafts/astral_eevee
python3 scripts/create.py mega flygon --out drafts/mega_flygon
```

Each command creates a new folder. It refuses to overwrite an existing folder. Omit either or both flags on a new species. Choose an unused number and a short lowercase ID. Do not change the ID after saves exist. The Astral and Mega commands look up an existing species in Cobblemon's JAR. Use its file name without the extension. Check installed packs for an existing form or stone first.

## 3. Edit gameplay in the draft

Open `data/nimmermore/species/test_star.json` in a text editor. For an existing species edit the form under `species_additions` instead. Review every sample value, including scale, hitbox, catch rate, gender ratio, EVs, breeding and drops. Put display names and descriptions in `assets/nimmermore/lang/en_us.json`. Keep translation keys in the species file.

| What to edit | How |
| --- | --- |
| Types | Use lowercase `primaryType` and optional `secondaryType`. An Astral form can add one label such as `astral_third_type_glitch` alongside two distinct types. |
| Stats | Give all six positive integers. Use `defence`, `special_attack` and `special_defence`. |
| Abilities | Use registry IDs such as `serenegrace`. Prefix the hidden slot with `h:`. |
| Moves | Use entries such as `1:tackle`, `tm:protect`, `egg:wish` or `tutor:swift`. Omitting the form's list inherits the parent. An explicit list replaces it. |
| Evolution | Copy the object in `templates/level_evolution.json` into the `evolutions` array. Use a unique ID, an existing result and the desired level. A bare result name defaults to Cobblemon. |
| Spawns | In `spawn_pool_world` set biome, bucket, level range, condition and weight. Leave `enabled` false for initial tests. No Mega spawns are generated. |
| Pokédex | A new species includes a standalone simple dex and entry. An existing species gets a form entry addition. Review placement before release. |

A new move or ability with original behavior still needs a Showdown script under `data/nimmermore/moves` or `abilities` and a translation. Reusing an existing move or ability needs only its ID. Advanced scripted moves require battle tests.

### Variants and transformations

- **Astral** is a regional form with the `astral` aspect and flag feature. **Lucid** uses the same gameplay with `shiny`. Use only blacks, reds, whites and their shades, including emissive textures. Review the palette by eye. For separate geometry and glow layers, see `assets/nimmermore/bedrock/pokemon/resolvers/0385_jirachi/1_astral_jirachi.json`. Prefer one shared poser for both looks.
- **Soulbond** appends Soul to the elemental types of a Nimmermore species. Leave Soul out of the type fields. Glitch is exclusive to Astral forms.
- **Dreambond** requires the species label `dreambond`, one non-battle-only form whose only aspect is `nimmermore-dreambound`, and the sole ability `dreambound` on that form. Set its six stats yourself. The starter values equal the base values. Deployment, ownership, 255 friendship and positive HP are required for manual awakening. See [recovery and timing](../DREAMBOND-UPDATE.md).
- **Mega** starts with a battle-only form, `mega_evolution` feature, `mega` aspect, Mega Showdown registry JSON and a held-item script. Set original stats, abilities, scale, name and art. Keep the stone ID identical across JSON, JS basename and item component. Keep the species display name exact. The registry sets `mega_evolution=mega` and reverts with `mega_evolution=none`. Test with the pack's usual Key Stone rules. The draft supplies no permanent Minecraft item, recipe or distribution. A possible test-only carrier in a disposable world is `/give @s minecraft:amethyst_shard[mega_showdown:registry_type_component="mega",mega_showdown:registry_location_component="nimmermore:flygonite"]`. This is an unverified integration test, not a released item. Confirm the stone, UI, transformation, expiry and reversion in the target pack. Do not combine transformation mechanics on one form without a design decision.

### Display names and the Pokédex

Use the original localized species name. Leave prefixes out of the species and nickname fields. Cobblemon supplies the base name and Nimmermore formats the display name from the current form and shiny flag.

| Active variant | Example with no nickname |
| --- | --- |
| Standard or standard shiny | Jirachi |
| Astral | Astral Jirachi |
| Astral with `shiny` | Lucid Jirachi |

A player nickname wins for every row. Removing it restores the current automatic name. Changing shiny status switches the Astral or Lucid label without renaming the stored Pokémon. All three examples still belong to `cobblemon:jirachi` at #0385. Keep the one Astral form on the existing species. Never add a Lucid form, aspect, Pokédex number or species entry for the name.

## 4. Supply art

**Choose the animation source first.** A poser tells Cobblemon when to play each animation and how to frame the model. The resolver selects the model, poser and textures.

- For an **Astral** draft, reuse the original species animations wherever the rig allows. The generator combines `templates/astral_resolver.json` with the original species’ base resolver in Cobblemon. For Eevee, both rows use `cobblemon:eevee`. The generator leaves out the local poser and animation folders. Keep the original root, bone names, parent relationships, rest rotations, pivot positions and required locators. Test idle, walking or flight, blinking, sleep, cry, attacks and the portrait. Adjust the rig mapping if limbs twist or move twice. Avoid layering a second idle or walk track over the same bones.
- **Lucid** shares Astral’s motion. When the particle colors differ, a separate poser may change only the particle bindings. See the [Jirachi example](ASTRAL-JIRACHI-INTEGRATION.md). Supply a separate `_lucid.png`. If the geometry differs, keep both rigs compatible with the same clips. Custom animation work for regional variants is optional future polish.
- For an **original Nimmermore creature** with a custom rig, export custom animations. The generator creates a poser for that rig from `templates/poser.json`. Match its clip names or edit the generated poser. A separate Dreambound rig has its own poser.

If the command reports **no unique base JSON poser**, the draft still contains species data and artwork paths. The two missing `poser` fields prevent import. Some species use code for posing, and others lack art in the base JAR. Obtain a compatible, authorized source for the original animations. Supply the verified poser ID in both rows and make the required assets available to the validator and client. A local mapping may call the original animation group while adapting portrait framing. Keep the draft separate until validation passes. The Substitute fallback only covers loading before the form is known.

Read the generated resolver for the exact filenames. For each rig, replace RIG and FOLDER below with the generated names. FOLDER starts with the dex number. The draft creates the export folders needed for your chosen kind.

| Location under `assets/nimmermore/` | Contents |
| --- | --- |
| `bedrock/pokemon/models/FOLDER/RIG.geo.json` | Bedrock geometry with box UVs. For per-face UVs use `.nimmergeo.json` and change the resolver's model suffix to `.nimmergeo`. |
| `textures/pokemon/FOLDER/` | Base RGBA PNG and a separate `_shiny.png` or `_lucid.png`. Dimensions must match the model atlas. |
| `bedrock/pokemon/animations/FOLDER/RIG.animation.json` | Custom rigs only. Exported animation group. Use `animation.RIG.ground_idle`, `ground_walk`, `sleep` and `cry` with the same prefix. |
| `bedrock/pokemon/posers/FOLDER/RIG.json` | For a local poser, set `rootBone` to an actual bone. Update clip calls, pose categories, portrait scale and offsets to suit your export. |
| `bedrock/pokemon/resolvers/FOLDER/` | Maps ordered aspects to model, poser, texture and optional layers. Put general rows before specific ones. |

Use lowercase names in Blockbench. Save the editable .bbmodel separately. Export Bedrock geometry and textures individually. Only export animations for rigs that need custom clips. If a parent species has no base model in any pack, follow the low-priority Jirachi Substitute fallback for the brief empty-aspect spawn state. The fallback is a technical placeholder. Never replace an approved design with it.

## 5. Check and add

```sh
python3 scripts/validate.py --draft drafts/test_star --mega libs/mega.jar
python3 scripts/validate.py --draft drafts/test_star --mega libs/mega.jar --add
```

Missing model and texture errors are expected before export. Custom rigs also need their animation files. The first command checks a temporary combined copy. The second repeats the checks, adds new files only and merges new English translation keys. Run it once per completed draft. Edit installed files under `src/main/resources` afterward. Keep the draft and originals as backups. A draft error leaves the existing project unchanged.

The validator covers the generated formats, literal animation references and the included registries. It cannot infer dynamic MoLang, arbitrary JavaScript, unrelated mod registries or all custom evolution conditions. Verify those in-game.

## 6. Build and play locally

```sh
python3 -m unittest discover -s scripts
gradle clean build
python3 scripts/verify_jar.py build/libs/nimmermore-0.4.3-alpha.jar
python3 scripts/validate.py --mega libs/mega.jar --jar build/libs/nimmermore-0.4.3-alpha.jar
python3 scripts/run_showdown.py --mega libs/mega.jar --mod build/libs/nimmermore-0.4.3-alpha.jar
```

Use a fresh Minecraft 1.21.1 / NeoForge 21.1.265 test profile with the [required mods](../README.md#compatibility). Put one Nimmermore JAR in `mods` on each side. Enable commands in a disposable world and try the applicable commands.

```mcfunction
/pokegive @s nimmermore:test_star friendship=255
/pokegive @s eevee astral shiny
/pokegive @s jirachi astral level=100
/pokegive @s jirachi astral shiny level=100
```

For a naming check, try standard, shiny, Astral and shiny Astral variants of one species. Assign a nickname, toggle shiny, then clear the nickname. Compare the nameplate, party, summary, PC, trade, tooltips and battle displays. Confirm one species entry in the Pokédex.

Use M to inspect types, ability and moves. Select the party slot with arrow keys, aim at nearby ground and press R. For Dreambond use the wheel or `/dreambond 1` with the actual slot number. Repeat after the animation to revert. Follow the [manual checklist](STABILIZATION.md).

**If something fails**, start with the first file and field in the validator output. Check commas, double quotes, case and path suffixes. A missing pose usually means a mismatched clip group or root bone. A purple texture usually means a path or atlas problem. If the species command fails, check `logs/latest.log` for species or feature errors. For disconnects, compare exact JARs and installed dependencies first. Record the command, version, world state and first exception. Redact personal information before sharing logs.
