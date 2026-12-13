# Nimmermore 0.4.1-alpha · test guide and results

**Use a separate test profile and a backed-up world.** Replace the old Nimmermore JAR with `nimmermore-0.4.1-alpha.jar`. Keep just one copy in `mods`. Clients and test servers need matching builds because the previous version changed form and species synchronization. This update adds no packets or dependencies.

The tested setup used Minecraft 1.21.1, NeoForge 21.1.265, Cobblemon 1.8.4, Mega Showdown 1.4 and Lost Lore 3.2.0. It also included Kotlin for Forge 5.13.0, Architectury 13.0.12, Accessories 1.1.0-beta.54 and owo-lib 0.12.15.6-beta.1.

## What to expect

- Automatic names follow the existing Astral aspect and shiny state. Player nicknames win. Clear the nickname to see the automatic name again. The name box is blank while editing an unnamed Astral Pokémon.
- Both revised Jirachi models use one set of standard actions from the supplied projects. The base JAR lacks separate Jirachi motion files. No additional animation was created. See the [integration notes](ASTRAL-JIRACHI-INTEGRATION.md) for what was compared.
- The retired level-100 attack leaves an empty move slot on the two legacy Pokémon tested. The other three moves remained in order. Choose another available move in the summary if desired. No replacement was installed.
- All existing gameplay data for Jirachi except that one move entry is unchanged. The two appearances still share the same 777 stat total, Steel/Fairy/Glitch typing, abilities, owner data and National #0385. No Dreambond or Mega Evolution rules changed.

The [creator guide](CREATOR-GUIDE.md) covers future variants. [Source export checks](model-conventions.md) describe how to verify the two supplied models again.

## Evidence

| Check | Result |
| --- | --- |
| Clean build | Passed with JDK 21, Gradle 8.12.1 and ModDev 2.0.107. The Gradle 9 deprecation warning remains. |
| Java regression checks | Three suites passed. They cover Minecraft naming components and fallbacks, type previews and missing move slots, and Dreambond rules. The name checks include Absol and an arbitrary future species without registering them. |
| Python | 34 tests passed. These include template generation, native rig compatibility, asset failures and the exact native Jirachi move list. |
| Assets | Both source files matched the compiled geometry, all texture pixels and 1,554 keyframes each. Both 72-bone hierarchies matched. All 46 shared timelines and 20 elemental effect definitions matched the pre-update files after the identifier change. |
| Package | Source and JAR validators reported zero errors and zero warnings. JAR structure and JSON checks passed. The removed identifiers were absent from file paths, file contents and unpacked JAR entries. |
| Simulated battles | Both packaged Showdown runs passed with the embedded engine, with and without Mega Showdown patches. These use a synthetic species bridge. Flash Cannon exercised STAB, Adaptability and Serene Grace. Dreambound and a temporary Mega draft also passed their checks. |
| Server | The NeoForge development server initialized settings successfully with `--initSettings --nogui`. A playable dedicated session and remote client handshake were not exercised. |
| Static review | Inspected the installed Cobblemon bytecode for nickname selection, title formatting, party, PC, trade, battle, tooltip and Pokédex paths. The species registry and saved naming fields remain under Cobblemon’s control. |

### In-game observations

The NeoForge development client used the compiled project classes and resources. The packaged JAR was checked separately. A copy of the previous test world contained two level-100 regional Jirachi with the retired move equipped.

- Both loaded with three retained moves and one free slot. Checking the party save after testing showed the same identifiers, original trainers and species. The updated move sets and battle EV gains were expected. Neither Jirachi acquired an automatic nickname in its save.
- The party, summary, PC preview and battle switch screen showed the regional names. Standard Jirachi and standard shiny Jirachi both showed Jirachi. The base art appeared as Substitute because the test installation lacks a standard Jirachi model pack.
- The nickname `nova` replaced Lucid Jirachi. Clearing it restored Lucid Jirachi. Toggling shiny on the original Astral switched the label and palette, and toggling back restored both.
- A Pokédex search returned one Jirachi entry. The form selector showed Astral and the shiny button changed the caption to Lucid at #0385.
- The first wild encounter stalled during the send-out. There was no matching battle exception in the log. The tester ended it with `/stopbattle @s`. Two subsequent encounters advanced. Astral used Doom Desire and Flash Cannon. Switching to Lucid displayed its correct name and allowed Doom Desire and Cosmic Power. Both encounters ended and the client saved and exited cleanly.

After a clean rebuild and full process restart, the same world loaded again. On the final build I reopened the summary, assigned and cleared `star`, verified both regional names and all three Pokédex views, and completed a further wild battle with Flash Cannon. The base caption no longer showed an untranslated key. The first stall did not recur in these follow-up encounters. Its cause is still unknown. Both sessions saved and exited cleanly.

### Remaining checks

Remote multiplayer, trades, reconnects, simultaneous edits under latency, non-English in-game UI, item tooltips, special titles, disguises and every transformation combination require additional playtesting. Inspect flight, sleep, shoulder poses, effect alignment, audio and long translated names visually. Authentication services were unavailable during the local test. An empty battle sound event was logged. The earlier framework test’s shutdown crash has no confirmed cause. Keep a backup.

## Five-minute checklist

1. Open a creative test world with commands enabled and four free party slots. Run each line separately.

   ```mcfunction
   /pokegive @s jirachi level=10
   /pokegive @s jirachi shiny level=10
   /pokegive @s jirachi astral level=100
   /pokegive @s jirachi astral shiny level=100
   ```

2. Press **M**. Expect Jirachi, Jirachi, Astral Jirachi and Lucid Jirachi. Check the two regional portraits, shiny icon, three types, species row and #0385.
3. Click the regional name, type a nickname and press Enter. Reopen the summary. Delete the nickname and press Enter. Confirm the full automatic label returns. Toggle shiny with `/pokeedit 3 shiny=true` and `/pokeedit 3 shiny=false` if slot 3 is the Astral.
4. Send out each regional Pokémon with **R**. Check hovering and moving, then battle a nearby wild Pokémon. Read the nameplate, party switch menu and battle log. Watch a special attack for overlapping motion. Confirm a second turn is possible.
5. Open `/pc`, hover each Pokémon, store one, retrieve it, then save and reopen the world. Check the name and trainer again. Search Jirachi in a Pokédex with the forms unlocked. Use the arrows and shiny toggle within the same entry.
6. On a private test server, repeat with a second player. Check trade preview, completed trade, relog and server restart. Try different client languages, a long species name, nickname clearing, a marked Pokémon and existing transformations. The nickname should remain unchanged and no automatic prefix should repeat.

## Rollback and review

Close the test instance. Restore the previous JAR on every test client and server, then restore the world backup taken before testing. A JAR swap alone cannot restore move slots already saved without the retired move.

Development stayed on local `main`. The updated source archive includes the earlier uncommitted framework work. In the kit, `CHANGES.txt` lists paths for this update and `FULL-DIFF.txt` lists the cumulative changes from `cd37624`. Apply only one patch to a matching copy. Use `update-only.patch` for the pre-task 0.4.0-alpha working copy or `nimmermore.patch` for a clean `cd37624` checkout. Run `git apply --check FILE` before `git apply FILE`. To undo only this task on the delivered tree, check and apply `rollback.patch`. Save any newer edits first.

Suggested commit message

```text
Refresh Jirachi assets, retire the custom attack and localize Astral and Lucid names
```
