# Dreambond behavior and limits

Dreambond is the transformation. Dreambound is its form and temporary ability. The bundled example is `nimmermore:dreambond_test`. New Nimmermore species can opt in using the `dreambond` label and one compatible form. See [the creator guide](docs/CREATOR-GUIDE.md). The species data gives it 325 base stat points before awakening and 435 afterward (+110). The form uses the shiny Eevee placeholder texture, so appearance alone cannot distinguish a shiny test Pokémon from an awakened one.

## Intended behavior

- **Manual use.** The interaction wheel sends the same party-slot command as `/dreambond <slot>`. The server validates ownership, species, health and deployment. Awakening requires 255 friendship. Manual toggles are unavailable during battle.
- **Battle opening.** At the start of Showdown setup, evaluate the player's opening slot in singles or two opening slots in doubles. Apply the form and ability to the stored Pokémon and its battle representation before Showdown reads the team. An overlapping manual request should produce one awakening. Later switches do not trigger this check.
- **Persistence.** A completed awakening should survive battle end and relog. Reverting should restore the saved original ability, including hidden status.
- **Faint and trade.** Fainting should revert the Pokémon once and leave HP at zero. A completed trade should revert it and reset friendship to zero. Friendship protection at 255 is separate from permission to transform.

## Missing ability data

Manual reversion requires a readable original ability. A forced reversion on faint or trade removes the awakening aspect even if that backup is unreadable. If Dreambound remains on the test species, the server tries an ordinary base ability. This fallback cannot recover a lost hidden ability. Check server warnings and preserve any unreadable backup for diagnosis. An orphaned backup blocks a new awakening.

## Limits to verify

Dreambound is intended to protect against a lethal move hit at full HP, one-hit knockout moves, major status, confusion, flinching, forced switching and opposing stat drops. Check self-inflicted status and ally stat reductions separately. The ability script checks the source of a stat drop against the affected Pokémon, without distinguishing allies from opponents. Physical overworld knockback protection and blanket immunity to ability changes are outside this update.

A successful build cannot establish Showdown's turn-one state, client synchronization or save integrity. Use the [test checklist](DREAMBOND-TEST.md) in a disposable environment before considering deployment.
