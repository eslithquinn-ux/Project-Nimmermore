# Wild battle freeze · 0.4.2-alpha

On 0.4.1-alpha, challenging a newly spawned wild Pokémon could leave the battle on “Go! Astral Jirachi!” with no opposing nameplate and no move buttons. The player could still move the camera. The encounter never reached turn 1.

## What went wrong

Cobblemon 1.8.4 normally links a wild Pokémon to its world entity on the entity’s first server tick. A challenge can arrive sooner, particularly when an area has just loaded. The wild battle actor reads that link during construction. Without it, the opponent’s active slot can start empty and the player's send-out can remain pending. A later world tick does not rebuild the slot.

The server trace captured the empty slot and pending send-out. Inspection of Cobblemon’s battle initialization and send-out code explains how a missing opponent can interrupt the animation sequence. The logs did not capture an exception from that sequence. The original observation in the [0.4.1 report](NAMING-UPDATE.md) had no trace, so its exact cause cannot be established retrospectively.

## What changed

At entry to the shared wild battle builder, the new mixin sets Cobblemon’s usual `SentOutState` for the live, unowned wild Pokémon if it is still inactive. It checks the server thread, world, entity identity, health and battle ID first. It leaves already linked Pokémon alone. The check runs once per battle attempt. No polling, timeout, forced turn advance or save migration is involved. No moves, models, names, effects or battle simulator data changed.

The hook depends on Cobblemon 1.8.4 internals. Recheck the method signature and first-tick behavior before upgrading Cobblemon.

## Local game tests

Tested with Minecraft 1.21.1, NeoForge 21.1.265 and Cobblemon 1.8.4 in isolated copies of a pre-update single-player world. The lead retained Doom Desire, Last Resort and Cosmic Power. A temporary observer sampled battle state in two development builds. No spawn events were cancelled.

| Test | Before | With fix |
| --- | --- | --- |
| Teleport, immediately spawn a level 5 Magikarp and press R | Still on turn 0 at 17 seconds. Both sides had requests, 10 instructions remained queued, the wild slot was empty and one send-out was pending. | The target was linked at age zero. By the 4-second sample, turn 1 was playable with no pending send-outs or queued instructions. Doom Desire and two uses of Cosmic Power led to a knockout. |
| Pause ticks before spawning, challenge, then resume ticks | Still on turn 0 at the 22-second sample, after ticks resumed. | The target was linked at age zero. Turn 1 opened after ticks resumed. Switching to Lucid Jirachi advanced to turn 2. The tester then ended the trial manually. |

On the old build, retrying the same opponent without changing moves reached turn 1 by the 2.4-second sample. With the lead already out, the next attempt reached it by the first sample. These controls helped separate the timing issue from the older save’s empty fourth move slot.

## Packaged JAR

A fresh process loaded the 0.4.2-alpha JAR from the mods folder in the NeoForge development launcher, with no diagnostic observer. In another copy of the old save, the paused-tick challenge reached turn 1 after ticking resumed. Jirachi used Doom Desire and Cosmic Power and the opponent fainted. A second challenge against a Magikarp given four seconds to tick normally also played through to a knockout. Neither encounter needed a recovery command. The game saved all dimensions on exit.

The offline instance logged an unavailable Mojang authentication service and an empty Cobblemon wild battle music event. Neither prevented the local encounters from completing. Online authentication remains unverified.

## Automated checks

The clean Gradle build and the Dreambond, naming and type preview checks passed. All 34 Python tests passed. Resource and JAR validation reported zero errors and zero warnings. Both model exports and the shared animations matched. Showdown checks passed with and without Mega Showdown patches, including a separate Mega activation control. All 40 additional simulated wild battles passed, 20 per regional variant. Those simulations exercise move resolution only. They cannot reproduce a Minecraft entity timing issue.

## How to repeat the game check

1. Back up the world and use a separate single-player copy with commands enabled. Close the game, replace the previous Nimmermore JAR with 0.4.2-alpha and leave the other dependencies unchanged.
2. With the lead recalled, teleport to a new area with clear, level ground. Spawn a weak opponent directly in front of you and immediately press **R** while aiming at it. Verify both nameplates, the turn 1 controls, a move, a switch and a normal battle ending. Repeat with an opponent that has already been moving around.
3. For the timing test, use **only a disposable local world**. Face clear ground just ahead of you. Run `/tick freeze`, then `/pokespawnat ~ ~ ~2 magikarp level=5`. Aim at the opponent and press **R**. Press **R** again to move freely if the battle screen is open. Always run `/tick unfreeze` to resume the world. Return to the battle controls with **R** if prompted. Turn 1 should become playable after the send-out.
4. If an encounter stalls after ticks resume, note both nameplates, the last message and the time. Save a copy of the log. In the disposable world, use `/stopbattle @s` to recover.

## Scope and rollback

Dedicated multiplayer, concurrent challenges, reconnects and synchronization have not been tested for this change. Keep the build off the live SMP pending those checks. This fix covers the reproduced pre-turn stall. Other causes of a stuck battle remain possible.

Close the test instance. Replace 0.4.2-alpha with the previous 0.4.1-alpha JAR and restore the backed-up world if needed. Keep only one Nimmermore JAR installed. For source rollback from an unchanged 0.4.2-alpha tree, run `git apply --check rollback.patch` and then `git apply rollback.patch` using the patch in the kit. The kit’s `CHANGES.txt` lists all files changed since 0.4.1-alpha.

Suggested commit message — `Fix wild battle send-out before the opponent's first server tick`
