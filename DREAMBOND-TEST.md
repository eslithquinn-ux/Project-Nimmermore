# Dreambond regression checklist

## Automated checks

With Java 21, Gradle 8.12.1 and the Cobblemon 1.8.4 NeoForge dependency in `libs/cobblemon.jar`, run `gradle dreambondRegression`. The task also runs during `gradle check`. It checks eligibility inputs, opening roster selection, callback invalidation and effect overlap without launching Minecraft.

## In-game setup

The checklist below describes expected outcomes. Record actual results separately.

Use a disposable world and a dedicated test server with two clients on the [same mod versions](README.md#compatibility). Keep a clean copy of the test save. Record the build, battle format, owner, party order, HP, friendship, original ability and hidden status. Capture both clients' views and server logs for failures.

Create a test Pokémon with `/pokegive @s nimmermore:dreambond_test friendship=255`. Put it in slot 1 and send it out. Repeat with a fresh 254-friendship Pokémon, a shiny one and one with hidden Anticipation. Check form, stats and ability directly because the awakened placeholder resembles a shiny Eevee.

## Manual and interrupted requests

- [ ] Try the wheel and `/dreambond 1`. Reject 254 friendship, empty slots, recalled or fainted Pokémon, another player's Pokémon and ordinary species including Jirachi. Verify that 255 friendship remains locked during ordinary friendship loss.
- [ ] At 255, repeat the command during the effect. Expect one transformation, one success message and one effect sequence. Check for the form near 6.3 seconds and cry near 7.9 seconds at normal tick rate. Verify the 325 → 435 base stat total and Dreambound ability.
- [ ] Revert after the animation lock. Check the original ability, hidden status, shiny flag and unrelated aspects. Repeat the cycle twice.
- [ ] During awakening, separately recall, faint, trade, disconnect and reconnect. Wait beyond the original animation. Check for stale messages, cries or transformations and confirm a later valid request works.
- [ ] On a disposable copy with a missing or unreadable ability backup, expect manual reversion to be refused. Test fainting and trading separately. Check for a warning, removal of Dreambound and preservation of any unreadable backup. A fallback ability cannot confirm recovery of the original.

## Battles and persistence

- [ ] Start singles with an eligible lead and eligible reserve. Repeat in doubles with two eligible leads, then one eligible lead. Check turn-one ability and stats in battle and on both clients. Reserves should stay unchanged on later switch-in. Manual toggles should fail during battle.
- [ ] Start battle during a manual awakening at roughly 1, 6.2 and 6.4 seconds in separate trials. Include an early battle exit, a pending request on a reserve and a cancelled start. Check for duplicate effects, messages, delayed callbacks and changes after cancellation.
- [ ] Test a lethal hit from full HP, a follow-up hit, an OHKO move, status, confusion, flinching, forced switching and enemy stat reductions. Record self-induced sleep, ally stat drops and ability replacement separately.
- [ ] Faint an awakened Pokémon in battle and in the world. Check zero HP, one owner notification and restored ability. Revive in battle and compare the battle copy with the stored Pokémon.
- [ ] In an isolated battle using a cloned team, faint the copy. Verify that the copy stays at zero HP, the stored Pokémon keeps its pre-faint HP and both revert without duplicate messages.
- [ ] End battle without fainting, store and retrieve from the PC, relog and restart the test server. Check that the awakened state persists, then revert and verify the exact original ability.
- [ ] Trade awakened test Pokémon in both directions. Check both owners, base forms, original abilities, zero friendship and rejection of immediate reawakening. Repeat after relog and trade-back.
