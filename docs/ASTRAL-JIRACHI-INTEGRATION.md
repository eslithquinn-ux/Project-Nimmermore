# Astral and Lucid Jirachi

One species, one regional form, two appearances. Both use `cobblemon:jirachi` at National #0385. The existing `astral` aspect selects the Astral form. Cobblemon’s `shiny` flag on that form selects Lucid. Ordinary shiny Jirachi keeps the standard name.

## Source and rig

The owner supplied `astral_jirachi.zip` and `astral_jirachi_shiny.zip`. These contain `astral_jirachi.bbmodel` and `astral_jirachi_shiny.bbmodel` without download counters. Each file has 72 bones, 420 cubes, three authored locators and two 128 × 64 texture layers. The runtime keeps the base and emissive UV regions separate. The atlas moves the glow shells horizontally by one texture width so that glowing pixels only light the intended shells.

The resolver in `assets/nimmermore/bedrock/pokemon/resolvers/0385_jirachi/` keeps separate models, palettes and emissive layers. Both rows select `nimmermore:astral_jirachi` as their poser. Keep the existing Bedrock conversion of X and Y rotations, including the middle bone’s 22.5° rest rotation. Applying a second correction in a pose would tilt the model twice.

## Shared animation

The installed Cobblemon 1.8.4 JAR contains Jirachi species data, dex data and sounds. It has no separate Jirachi animation group or poser. For this build the source of the standard Jirachi motion is the matching set of tracks embedded in **both** supplied models. No independent upstream file was available for a byte comparison. The low-priority Substitute resolver still handles ordinary Jirachi without a compatible art pack.

The shared group retains ground and battle idle, ground walk, sleep, cry, recoil, faint, blink, physical, special, status, signature and both shoulders. Each of the 1,554 keys matches the source after coordinate conversion, including timings and interpolation. The special attack has a spin authored in both files. The poser plays one locomotion track at a time. It does not layer the editor poses, the separate custom idle, the repeated tracks on 22 decorative bones or duplicate particle triggers. The supplied decorative particle files and sheets remain available. No custom motion was authored for this update.

Other moves still use 46 shared third-eye timelines and 20 elemental effects. The form label `astral_third_eye_beams` opts into them. Existing moves retain their targeting, particles and sounds, with a standard action as the animation fallback. The level, TM, tutor and special entries in the addition now exactly match the base Jirachi list. The existing type-affinity rule still applies at runtime.

## Names and identity

Cobblemon chooses the nickname first. On the fallback path, Nimmermore wraps the translated species component and lets Cobblemon apply any title. The client resolves `nimmermore.name.astral` and `nimmermore.name.lucid` with a single species argument. Translators can reorder the words using `%s`. Short form captions use `nimmermore.form.astral` and `nimmermore.form.lucid`. Fallbacks use the default prefix and the species data name when a language key is missing.

The party, PC, trade display and battle packets already use the central name. Small hooks handle screens that read a species or an aspect snapshot directly. The summary nickname field stays empty while editing an unnamed Astral Pokémon so its 12-character limit cannot save a truncated automatic name. The summary’s species row and Pokédex heading intentionally stay canonical. The form caption follows the shiny selector. Nickname visibility and marks retain their usual rules.

There is no new ticker, save field, species, dex entry or network packet. For future variants, see the [creator guide](CREATOR-GUIDE.md). For version requirements and in-game checks, see the [test report](NAMING-UPDATE.md).
