# Sodium and per-face textures

## Installing 0.4.4-alpha

Close Minecraft and replace the old Nimmermore JAR in the test instance. Keep one copy. Players can keep their existing Sodium and Iris settings. A server update alone cannot change how the client draws a model.

If you added `mixin.features.render.entity=false` to `config/sodium-mixins.properties` solely for the earlier workaround, you can remove that one line and restart Minecraft to restore Sodium’s entity optimizations. Leave the default comments and any other settings alone.

## What broke

On 0.4.3-alpha, Sodium 0.6.13 reproduced the missing halos, wrong forehead tags and stray texture fragments in the summary, party and world even with Iris absent. The same models rendered correctly without Sodium and with Sodium’s entity optimization disabled.

Nimmermore uses a temporary number in the box texture coordinates while Cobblemon builds a `.nimmergeo.json` model. The number identifies the per-face texture data. Nimmermore replaces those temporary coordinates with each face’s real coordinates when Minecraft finishes constructing a cube. Sodium’s optimized cube renderer caches the original box mapping, so it can sample the wrong area of the atlas.

## How the fix works

The existing client mixin marks a cube only after it has applied per-face texture coordinates and found Sodium loaded. At draw time, marked cubes submit the final faces once to the vertex consumer supplied by the caller, including any Iris wrapper. This preserves face order, rotations, normals, lighting, tint and overlay. Ordinary cubes continue through their usual renderer. Without Sodium, Minecraft draws the mapped faces as before.

There is no dependency on Sodium internals, no global mixin disable and no config file access. The only changed JAR entries since 0.4.3-alpha are the mod metadata, the cube mixin and the new renderer. Textures, animation tracks, particle bindings, server rules and save formats are unchanged.

## Verification

The local clients loaded the packaged JAR on Minecraft 1.21.1, NeoForge 21.1.265 and Cobblemon 1.8.4 in disposable copies of a test world. Each check covers both summary portraits and both party icons. All three Sodium checks also cover Astral in the world.

| Client | Result |
| --- | --- |
| Without Sodium or Iris | Both portraits and party icons retained the expected colors. The world capture missed Astral, so that view is unverified. |
| Sodium 0.6.13, default settings | Mint and red halos and tags visible. Sodium reported zero overrides. |
| Sodium 0.6.13 and Iris 1.8.12 | Both palettes visible with a minimal entity shader. Astral also displayed correctly after shader reload. Iris supplied its own sky override. Entity rendering remained enabled. |
| Sodium 0.8.15, default settings | Both forms retained their colors and Astral’s mint halo rendered in the world. Sodium reported zero overrides. |

The Gradle build passed with four Java regression suites. Run `gradle faceUvRegression` to compare all 11 vertex arguments and submission order with Minecraft’s renderer over six cases including mirrored, flat and transformed geometry. All 39 Python tests passed. Source and packaged validators returned zero errors and zero warnings. Both supplied model exports passed their checks.

A local NeoForge dedicated server loaded the project with no renderer mods under `--initSettings --nogui`. It reported the missing initial `server.properties`, created the settings file and exited successfully before hosting a world.

The clients used software OpenGL. The offline test environment reported an unavailable Mojang public key service. The Iris test used a simple texture and tint shader. The owner’s specific shader pack, physical GPU performance, multiplayer synchronization and reconnects remain unverified. Check the same views again when upgrading Sodium in case the optimized renderer changes where it intercepts cube drawing.

## Multiplayer checklist

1. Back up the test world and install the matching build on two test clients and the test server.
2. Keep Sodium at defaults on one client. Use the intended Iris shader pack on the other.
3. Compare the mint Astral and red Lucid halos and forehead tags in the summary, party and PC. Check an ordinary Pokémon alongside them.
4. Send both forms out and watch them from both clients. Check movement, portal and enchantment effects, recall, then switch in battle.
5. Reload shaders and reconnect. Verify both forms still render correctly and retain names and party state.

## Rollback

Close the test instance and return to the saved 0.4.3-alpha JAR. That build has the original Sodium issue. For source rollback, apply the included `rollback.patch` to the clean 0.4.4-alpha source after checking it with `git apply --check rollback.patch`. It keeps the earlier animation and particle restoration.

Suggested commit message — `Render Nimmermore per-face UVs correctly with Sodium enabled`.
