# Project: Nimmermore

> One World. One Community. Endless Stories.

An independent Cobblemon expansion by **Esmae**, developed for Nimmerland SMP.

**Version:** 0.4.4-alpha · Active development · Not a stable release

**Start here** · [Jirachi effects](docs/ASTRAL-JIRACHI-INTEGRATION.md) · [Create a Pokémon](docs/CREATOR-GUIDE.md) · [Wild battle fix and rollback](docs/WILD-BATTLES.md) · [Naming and models](docs/NAMING-UPDATE.md) · [Dreambond checklist](DREAMBOND-TEST.md)

This build changes the Cobblemon species and form packets. Install exactly the same build on both sides. Back up your world and test on a separate instance before deploying to a live server.

## Currently included Pokémon

**Astral Jirachi and Lucid Jirachi are the only playable custom Pokémon forms included in this alpha.** Lucid Jirachi is the shiny version of Astral Jirachi, not a separate species. No other Astral forms or original Soulbond Fakémon are available as finished content yet. The bundled Dreambond test species is a development placeholder, not a released Pokémon.

## Project vision (planned expansion)

- **Astral Beasts:** exclusive regional forms of existing Pokémon, with custom models, textures, compatible original-species animations and selected new typings.
- **Soulbonds:** original community-created Fakémon with unique identities and legendary-tier ambitions.
- **Dreambond:** a friendship-driven awakening mechanic.
- **Soul & Glitch:** custom elemental typings with distinct eligibility rules.
- **Lucid:** the shiny designation for Astral Beasts.

## Development status

| Feature | Status |
| --- | --- |
| NeoForge mod foundation and automated builds | Compiled and startup tested |
| Dreambond test species | In-game tested |
| Manual awakening and reversion via interaction wheel | In-game tested |
| Custom Dreambond effects and icon | Implemented; visual regression testing ongoing |
| Automatic battle awakening and fainting reversion | Implemented; regression testing ongoing |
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

Dreambond is intended for eligible Nimmermore Pokémon with maximum friendship (255). It requires no held item, Mega Stone or Key Stone. The current development species supports manual awakening and reversion using the interaction wheel, automatic awakening on battle entry and reversion on fainting. The Dreambound ability replaces the original ability while awakened and the original ability is restored on reversion.

The test form has 435 base stat points, up from 325 (+110). Dreambound is intended to provide full-HP survival and protection against status conditions, flinching, forced switching and opposing stat reductions. Complete battle and ability-replacement coverage remains under testing.

## Astral Jirachi

The `astral` aspect now names any regional form automatically. Shiny Astral Pokémon display as Lucid. Player nicknames take priority. Ordinary species and their shinies keep their usual names. See [model and naming details](docs/ASTRAL-JIRACHI-INTEGRATION.md).

Nimmermore’s mascot is a genderless Mythical regional form with Steel, Fairy and Glitch typing.
Its base stats are **127 HP / 77 Attack / 117 Defense / 177 Special Attack / 147 Special Defense / 132 Speed**
for an exclusive **777 BST**. Its abilities are Serene Grace, Magic Guard, and hidden Adaptability.
It retains standard Jirachi’s learnset and yields 3 Special Attack EVs. Lucid Jirachi uses the standard shiny flag and shares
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

**Sodium is optional.** Version 0.4.4-alpha handles Nimmermore’s per-face textures with Sodium’s defaults. If you added `mixin.features.render.entity=false` solely for the earlier Jirachi workaround, you can remove that line and restart Minecraft to restore Sodium’s entity optimizations. Keep any unrelated settings. See [the rendering notes and checks](docs/SODIUM.md).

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
