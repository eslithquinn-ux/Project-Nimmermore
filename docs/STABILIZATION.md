# Nimmermore 0.4.0-alpha · test report

**Use in a disposable test instance only.** Local branch `dev/framework-stabilization` is based on `cd376244b60878ca25121bfe3d3cb169e21d384e`. Use identical builds on client and server. No SMP, remote branch or release changes.

The delivered file `nimmermore-0.4.0-alpha.jar` has SHA-256 `4c3f0fca609410f5cadc13930b45e6f57e70a52289391fcbb8d07e4812f74ff9`. Rebuilding may change archive timestamps. See the [changelog](../CHANGELOG.md), [creator guide](CREATOR-GUIDE.md) and [file inventory](CHANGED-FILES.md).

## Checks performed

| Check | Result and boundary |
| --- | --- |
| Source and history | Examined main and available branches. Adapted Dreambond work from 0c15f18 without merging or changing the pinned plugin. Compared runtime signatures and bytecode in the dependency JARs. |
| Build | Clean build passed on JDK 21, Gradle 8.12.1, ModDev 2.0.107 and NeoForge 21.1.265. Gradle reports features deprecated for 9.0. |
| Java rules | Both JavaExec suites passed, covering 30 Dreambond assertions, seven effectiveness scenarios and four Max slot positions. Includes roster order, interrupted requests, opt-in and trade reset rules. |
| Data and assets | 26 Python tests passed, including mutations, collisions and a temporary species addition. Source and packaged validation with Mega Showdown reported zero errors and zero warnings. JAR integrity and packaged model, stat, move, mixin and atlas assertions passed. |
| Simulator | Ran packaged scripts and charts in Cobblemon's embedded Showdown under Node with and without Mega Showdown patches. Triple types, neutral matchups, immunities, 1.5× and 2× STAB, 20% and 40% stat-drop chance, status, confusion, flinch, Yawn, forced switching, stat drops, lethal damage and a second hit passed. A generated Mega draft transformed with its stone and stayed ordinary without it in the patched simulator. Species registration was simulated. |
| Dedicated server | NeoForge development launch with `--initSettings --nogui` discovered the mods and initialized settings. This does not start a playable server or exercise remote networking. No EULA was accepted on the owner's behalf. |
| Client | Ran a NeoForge development client under a virtual display in a new local creative world. Used compiled classes and resources. Checked the assembled JAR separately with validators and simulator tests. |

### In-game observations

The test set included Minecraft 1.21.1, Cobblemon 1.8.4, Mega Showdown 1.4, Lost Lore 3.2.0, Kotlin for Forge 5.13.0, Architectury 13.0.12, Accessories 1.1.0-beta.54 and owo-lib 0.12.15.6-beta.1. No Cobbreeding or Battle Extras. Cobblemon reported 1,029 species and 957 moves.

- Both level-100 Jirachi variants displayed Steel/Fairy/Glitch with three icons and distinct portraits.
- The Dreambond example showed Normal/Fairy/Soul and Run Away. An undeployed request failed. The wheel and command activated and reverted at 255 friendship. A fresh 254 test failed as expected. A repeat request during the animation was refused. Recall interrupted an awakening without applying the transformation. A subsequent wheel activation succeeded.
- Saved and exited fully while awakened, restarted the client and reopened the same test world. Dreambound and the transformed appearance persisted. Manual reversion restored Run Away. Both Jirachi variants remained in the party.
- Starting singles with Jirachi left the eligible reserve unchanged. Starting with the test Pokémon announced awakening and showed the transformed portrait on turn one. A manual battle toggle failed. The form persisted after fleeing. Against a level-55 Bidoof, Superpower left the level-1 test Pokémon at 1 of 12 HP. The next damaging hit caused fainting, one reversion notification and a fainted base form with Run Away. Switching to Lucid Jirachi worked. The final session saved, disconnected and exited normally.

## Technical decisions and risks

1. **Keep native data.** Species, additions, features, moves, abilities, resolvers and spawns remain native files. The generator creates reviewable drafts with disabled spawns. No new canon, wild spawn rates or balance rules were selected. New mechanics may still need code.
2. **Preserve the shipped numbers.** The old Dreambond description said +100, but the data totals 325 and 435. Documentation now says +110. Jirachi retains its 777 total, 3 Special Attack EVs, original ability choices and native learnset. No Dreambond or Mega form was assigned to Jirachi.
3. **Synchronize only necessary state.** Cobblemon omits species labels and egg groups from its packets. A flag byte carries Soulbond and Dreambond eligibility. Astral forms also send a breeding eligibility bit. An old peer can misread subsequent data. Verify exact JARs before connecting. Each Astral form keeps a distinct learnset because Cobblemon writes evolution moves through the getter.
4. **Protect ability recovery.** Preserve ability codec data before changing form. Refuse an unsafe manual change. On forced recovery from malformed data, attempt an ordinary form ability and preserve unreadable data for investigation. See [Dreambond notes](../DREAMBOND-UPDATE.md).
5. **Repair incomplete battle requests.** An early test froze on turn one. Mega Showdown skipped the Glitch Max attack in its response, and Cobblemon indexed four moves against three entries. A positional empty slot now preserves the other moves. Complete lists pass through untouched. The patched simulator reproduces the short list. In-game rematches passed. Actual Dynamax/Z use of a custom attack remains unsupported until specified and tested.
6. **Preserve art and model priority.** The exported rigs have 72 bones and 19 clips each. Both sets of approved art were retained. Two identical copies supply the particle atlas's singular directory. When spawning, Minecraft briefly requested a Jirachi poser before aspects arrived. The pinned archives contain no ordinary Jirachi resolver. A low-order reference uses Cobblemon's Substitute until a more specific pack resolves it. Ordinary Jirachi still needs a compatible pack for its own art. Dreambond Test deliberately references Eevee as placeholder art. New drafts require their own models, animations and textures. The Blockbench MCP endpoint was unavailable, so editable source rigs were not inspected.
7. **Investigate remaining warnings.** During exit after the earlier stalled battle, the integrated server crashed in Minecraft's entity removal iterator. The same world reopened, the battle fixes were retested and final shutdown succeeded. The cause of the exit crash is unconfirmed. A removed-entity warning followed one faint. The switch screen briefly displayed 0/0 on the fainted slot. Check disconnects and revival again. The local environment also reported unavailable authentication services, sound device and optional integration targets. The new world logged missing backup files on first join, and subsequent loads restored the party.
8. **Stay within defined canon.** Custom Max/Z effects, Tera crowns, shards, Soul stat scaling and universal Alpha eligibility need specifications or further compatibility work. Temporary type changes, form changes after Tera assignment and nonstandard Tera Blast impact particles need testing. No permanent Mega stone item, recipe or owner-approved Mega design was supplied. The draft's component carrier needs a Minecraft trial. Mod metadata still says All Rights Reserved while LICENSE and LICENSING.md describe separate grants. Both files are bundled. Owner review of metadata is needed before distribution.

## Manual release checklist

- [ ] Back up a separate test world. Install the same JAR and required dependencies on a dedicated test server and two clients. Confirm initial sync, reload, reconnect, PC storage, trade, restart and disconnect during animation. Repeat a disconnect with deployed Pokémon after a wild battle and check the server log for entity removal errors.
- [ ] Follow the [Dreambond checklist](../DREAMBOND-TEST.md) including doubles, hidden abilities, revival, canceled starts and clone battles. Record both clients' observations.
- [ ] Check ordinary Jirachi with the intended base art pack. Inspect Astral and Lucid portraits, PC, trade, dex, shoulder poses, blinking, per-face UVs, glow, colors, sound and the third-eye beam in singles, doubles and misses. Verify all three ability choices, TM recipes, egg group exclusions and Cobbreeding compatibility.
- [ ] Try a generated species with completed assets, its evolution, a controlled spawn and its dex entry. Test a separately approved Mega form, stone, key, trigger and reversion in the actual game.
- [ ] Check other installed packs for identifier collisions, confirm movesets have no mismapped Max slots and test Tera, third-type immunity, STAB previews, status immunity and repeated save cycles. Record FPS and server tick time under load.

## Rollback

The local branch `rollback/nimmermore-cd37624` points to the untouched starting snapshot. The development edits are uncommitted. Switching branches alone can carry local edits across. From the repository create a second clean checkout with `git worktree add --detach ../Nimmermore-baseline cd376244b60878ca25121bfe3d3cb169e21d384e`. This preserves the new work. Apply the supplied patch only to a clean baseline with `git apply --check nimmermore.patch` followed by `git apply nimmermore.patch`.

For game rollback, stop the test instances, preserve a copy of the current test save and restore the pre-test world backup together with its original mod set, configs and matching client builds. Never open a modified save in a downgraded setup without a separate backup.

## Suggested commits

- `fix: synchronize Nimmermore traits and preserve Astral battle slots and learnsets`
- `fix: stabilize Dreambond entry, interruption and ability recovery`
- `fix: resolve Jirachi spawn fallback and particle atlas references`
- `feat: scaffold and validate native species, forms and assets`
- `test: run packaged Showdown and Java regressions and document owner workflow`
