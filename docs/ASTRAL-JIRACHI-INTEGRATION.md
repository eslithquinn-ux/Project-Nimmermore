# Astral Jirachi development integration

The regional form uses Cobblemon's species additions for Jirachi. The resolver selects normal and
Lucid textures, emissive layers, models and posers from the same Astral form. The runtime
assets come from the revised normal and Lucid Blockbench models. Both retain the corrected
middle-bone rest rotation, per-face UVs, the third-eye locator, and permanent glitch effects.
The exporter converts Blockbench rotations to Bedrock coordinates and samples Bézier curves
into Bedrock keyframes. Step holds, Catmull–Rom interpolation and MoLang expressions stay in
the exported animations.

The Astral posers bind to the native Jirachi motion edited into each source model. This keeps
idle, walking, sleep, battle actions, blinking and shoulder poses available on clients without
a separate Jirachi resource pack. Both forms use live 3D portraits.

The move timelines use Cobblemon's battle target locators. The `astral_third_eye_beams` label selects
the Astral timelines. An existing native beam retains its elemental particle effects and sounds, with
the source locator moved to the third eye. Other mapped moves use elemental beam particles.
Astral Rupture has its own charge, beam and fracture timeline with a dedicated Astral Jirachi clip.
Cobblemon resolves the single opponent and controls impact effects on missed attacks.

The custom form and TM registry support data pack additions, including moves introduced by other mods.
Specify one `astral_third_type_<type>` label on a dual-typed Astral form to add a third type. Other forms
can use one or two natural slots. The third type is part of the synchronized form data.

Use `/pokespawn jirachi astral` and `/pokespawn jirachi astral shiny` in a matching client and server to
check model orientation, eye and ribbon movement, additive particles, PC and summary rendering, and
the third-eye beam in singles and doubles.
