# Astral Jirachi development integration

The regional form uses Cobblemon's species additions for Jirachi. The resolver selects normal and
Lucid textures, emissive layers, models and posers from the same Astral form. The shipped Bedrock files
were exported from the normal and shiny ribbon-fan-focus Blockbench models. Both model exports include
the third-eye locator, permanent idle glitch animations and particle effects. The client’s geometry
loader uses Cobblemon’s model baker and retains the Blockbench UV coordinates for each face. The
resolver also registers the approved portrait and profile sprites for both palettes.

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
