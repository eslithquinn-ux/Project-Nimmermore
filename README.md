# Project: Nimmermore

> One World. One Community. Endless Stories.

An independent Cobblemon expansion by **Esmae**, developed for Nimmerland SMP.

**Version:** 0.3.0-alpha · Active development · Not a stable release

## Project vision

- **Astral Beasts:** exclusive regional forms of existing Pokémon, with custom models, textures, animations and selected new typings.
- **Soulbonds:** original community-created Fakémon with unique identities and legendary-tier ambitions.
- **Dreambond:** a friendship-driven awakening mechanic.
- **Soul & Glitch:** custom elemental typings with distinct eligibility rules.
- **Lucid:** the shiny designation for Astral Beasts.

## Development status

| Feature | Status |
| --- | --- |
| NeoForge mod foundation and automated builds | Compiled and startup tested |
| Dreambond test species | Development fixture using Eevee assets |
| Manual awakening and reversion via interaction wheel | Multiplayer regression testing required |
| Custom Dreambond effects and icon | Implemented; visual regression testing ongoing |
| Automatic awakening for opening battlers and reversion on fainting | Showdown synchronization needs verification |
| Friendship lock and trade reset | Implemented; edge-case testing ongoing |
| Dreambound ability | Implemented; battle behavior needs further validation |
| Soul and Glitch type registration and assets | Experimental; Soul recognized in summary |
| Astral Jirachi and Lucid assets | Regional form, native move timelines and third-eye beams included |
| Third typing | Form-driven Astral typing and existing Soulbond support |
| Astral Move Affinity | Native TMs and Cobbreeding egg-move compatibility |
| Custom Tera mechanics, crowns, shards and Z/Max integration | Planned / incomplete |
| Universal Alpha eligibility | Planned; native compatibility to be verified |

A successful compilation is not proof of correct runtime behavior. Experimental features are tested locally before release.

## Dreambond

Only `nimmermore:dreambond_test` can awaken in this build. At 255 friendship, send out a healthy test Pokémon and choose Dreambond on the interaction wheel or use `/dreambond <slot>` (1–6). No held item, Mega Stone or Key Stone is required.

Automatic awakening targets the opening Pokémon in singles and both opening Pokémon in doubles. Bench members and later switch-ins receive no automatic awakening. The awakened form keeps its existing **+110 base stat points** (325 → 435) and uses Dreambound. Manual reversion, fainting and trading should restore the original ability, including its hidden status.

See the [Dreambond rules and limitations](DREAMBOND-UPDATE.md) and [multiplayer test checklist](DREAMBOND-TEST.md). Turn-one battle behavior and persistence still need in-game verification.

## Astral Jirachi

Nimmermore’s mascot is a genderless Mythical regional form with Steel, Fairy and Glitch typing.
Its base stats are **127 HP / 77 Attack / 117 Defense / 177 Special Attack / 147 Special Defense / 132 Speed**
for an exclusive **777 BST**. Its abilities are Serene Grace, Magic Guard, and hidden Adaptability.
It retains standard Jirachi’s learnset, adds **Astral Rupture** at level 100, and yields 3 Special Attack EVs.

Astral Rupture is a 120-power, 100%-accurate Glitch special attack with 5 PP. It targets one adjacent
opponent and has a 20% chance to lower Special Defense by one stage. Serene Grace doubles that chance.
Glitch receives STAB and works with Adaptability. Lucid Jirachi uses the standard shiny flag and shares
the Astral form’s gameplay data.

## Custom typings and Move Affinity

Add the `astral` aspect to a regional form. Set its primary and optional secondary type in the form data.
For a third type, add one `astral_third_type_<type>` form label. Use Glitch for Astral forms only.
Nimmermore species labeled `soulbond` retain their additional Soul type. Soul and Glitch are neutral
offensively and defensively.

Astral forms can learn any registered move matching one of their natural types through Cobblemon’s TM
system. When a matching move has no TM definition, Nimmermore adds a native TM Machine recipe using
eight amethyst shards and three glowstone dust. Existing recipes take priority. Cobbreeding can pass down
matching moves under its existing pairing and inheritance rules. Jirachi is in the Undiscovered egg group.
Temporary combat types and Terastallization do not change affinity. Individual moves still follow
Showdown’s conditions for their effects or availability in battle.

## Compatibility

| Component | Development target |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.265 |
| Java | 21 |
| Cobblemon | 1.8.4 |
| Mega Showdown | Required, 1.4 |
| Lost Lore | Required, 3.2.0 |
| Cobbreeding | Optional, 2.4.1 |

Install the JAR on both client and server alongside Cobblemon, Kotlin for Forge, Mega Showdown, Lost Lore, Architectury API, and Accessories with its required dependencies.

## Build and installation

1. Open [GitHub Actions](https://github.com/eslithquinn-ux/Project-Nimmermore/actions).
2. Select a successful **Build Nimmermore** run for the desired branch.
3. Download the `nimmermore-alpha` artifact and extract the JAR.
4. Replace the previous Nimmermore JAR in a local test instance. Do not install experimental builds on the live SMP without testing.

Install matching Nimmermore versions on both ends so the client can decode Astral form typing.

## Development testing

```mcfunction
/pokegive @s nimmermore:dreambond_test friendship=255
/dreambond 1
/pokegive @s jirachi astral level=100
/pokegive @s jirachi astral shiny level=100
```

The Dreambond command toggles the eligible Pokémon in party slot 1 when conditions allow. Test summary icons, awakening, reversion, battles, fainting, PC storage, trading and shiny preservation. Custom Tera commands and Alpha properties remain experimental.

## Roadmap

- Complete Astral and Soulbond species assets and gameplay data.
- Verify Soul battle behavior, permanent typing and all relevant UI screens.
- Enforce Glitch and Soul eligibility, including Tera assignment.
- Implement and balance custom moves, Tera crowns, shards and Z/Max mechanics.
- Evaluate the proposed Soul stat multiplier.
- Extend native Alpha compatibility to all Pokémon categories.
- Continue friendship, Dreambond and multiplayer regression testing.

## Development workflow

Builds for pushes to `main` appear in GitHub Actions. The workflow compiles the mod and validates the packaged Astral Jirachi resources.

## Credits

Created by Esmae for Nimmerland SMP. Built for Cobblemon and NeoForge, with planned and experimental Mega Showdown integrations. Pokémon and third-party project names belong to their respective owners. Nimmermore is an independent fan project.
