# Astral Jirachi development integration

The regional form uses Cobblemon 1.8.4 species_additions, not a duplicate species, and keeps normal Jirachi unchanged.

## Current status

The **Astral feature, species addition, resolver and both posers** are staged in this branch. The Bedrock geometry, animations, base/emissive textures, and original Blockbench source projects are available in the separately prepared `Nimmermore_Astral_Jirachi_Mod_Assets.zip` bundle and **must be uploaded to the exact paths under src/main/resources before this branch is merged or installed**. Without these resource files, the form will have missing models or animations.

The exporter produced 420 cubes, 72 bones and 18 animations per form, including `astral_beam`, continuous glitching, ribbon fan, head and mouth concentration, and `third_eye` locator. These exports are structurally checked but not in-game tested.

The initial form retains Steel/Psychic, Jirachi's standard stats and abilities, and its normal moves. Glitch typing or other balance changes require separate approval. No spawning changes were added. Lucid is linked to the standard shiny aspect.

The poser maps several beam/projectile move IDs to the third-eye sequence. This **does not** create targeted projectiles, modify moves, or guarantee every move triggers the animation: verify Cobblemon's move animation hooks and implement VFX separately.

Test only after resources are uploaded: `/pokespawn jirachi astral` and `/pokespawn jirachi astral shiny` in a 1.8.4 test instance. Do not merge until the model renders, particle atlas/layers work, animation poses blend, and the world and PC retain correct form/shiny aspects.
