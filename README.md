# Project: Nimmermore

> One World. One Community. Endless Stories.

An independent Cobblemon expansion by **Esmae**, developed for Nimmerland SMP.

**Version:** 0.2.0-alpha · Active development · Not a stable release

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
| Dreambond test species | In-game tested |
| Manual awakening and reversion via interaction wheel | In-game tested |
| Custom Dreambond effects and icon | Implemented; visual regression testing ongoing |
| Automatic battle awakening and fainting reversion | Implemented; regression testing ongoing |
| Friendship lock and trade reset | Implemented; edge-case testing ongoing |
| Dreambound ability | Implemented; battle behavior needs further validation |
| Soul and Glitch type registration and assets | Experimental; Soul recognized in summary |
| Soul as additional species/form type | In-game summary confirmed Normal/Fairy/Soul |
| Third summary type icon and test name localization | Experimental build #18 passed; visual testing pending |
| Astral-only Glitch eligibility | Design documented; enforcement pending |
| Custom Tera mechanics, crowns, shards and Z/Max integration | Planned / incomplete |
| Universal Alpha eligibility | Planned; native compatibility to be verified |

A successful compilation is not proof of correct runtime behavior. Experimental features are tested locally before release.

## Dreambond

Dreambond is intended for eligible Nimmermore Pokémon with maximum friendship (255). It requires no held item, Mega Stone or Key Stone. The current development species supports manual awakening and reversion using the interaction wheel, automatic awakening on battle entry and reversion on fainting. The Dreambound ability replaces the original ability while awakened and the original ability is restored on reversion.

The current test form adds 100 base stat points. Dreambound is intended to provide full-HP survival and protection against status conditions, flinching, forced switching and opposing stat reductions. Complete battle and ability-replacement coverage remains under testing.

## Custom typings

| Category | Soul | Glitch |
| --- | --- | --- |
| Regular Pokémon | No | No |
| Astral Beasts | No | Optional elemental slot |
| Soulbonds | Permanent additional type | No |

Soul is appended to the normal elemental types for Nimmermore species labeled `soulbond`. Glitch is intended to occupy a primary or secondary type slot on selected Astral forms only. Both are designed to be neutral offensively and defensively, with normal STAB. Battle effectiveness, temporary type changes and Tera eligibility still need verification or enforcement.

Example Soulbond species fields:

```json
{
  "primaryType": "fairy",
  "secondaryType": "ghost",
  "labels": ["soulbond"]
}
```

Preserve other existing species labels when adding this classification. The current test species uses Normal/Fairy/Soul on the experimental branch. A proposed 1.4× Soul base-stat multiplier is not implemented.

## Compatibility

| Component | Development target |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.265 |
| Java | 21 |
| Cobblemon | 1.8.4 |
| Mega Showdown | 1.4 (integration target) |
| Lost Lore | 3.2.0 (experimental type bridge; verify runtime registration) |

Cobblemon is a required dependency. Additional integrations are experimental; use the matching Nimmerland test environment.

## Build and installation

1. Open [GitHub Actions](https://github.com/eslithquinn-ux/Project-Nimmermore/actions).
2. Select a successful **Build Nimmermore** run for the desired branch.
3. Download the `nimmermore-alpha` artifact and extract the JAR.
4. Replace the previous Nimmermore JAR in a local test instance. Do not install experimental builds on the live SMP without testing.

Latest verified experimental compilation: [Build #18](https://github.com/eslithquinn-ux/Project-Nimmermore/actions/runs/48616515036).

## Development testing

```mcfunction
/pokegive @s nimmermore:dreambond_test friendship=255
/dreambond 1
```

The second command toggles the eligible Pokémon in party slot 1 when conditions allow. Test summary icons, awakening, reversion, battles, fainting, PC storage, trading and shiny preservation. Custom Tera commands and Alpha properties remain experimental.

## Roadmap

- Complete Astral and Soulbond species assets and gameplay data.
- Verify Soul battle behavior, permanent typing and all relevant UI screens.
- Enforce Glitch and Soul eligibility, including Tera assignment.
- Implement and balance custom moves, Tera crowns, shards and Z/Max mechanics.
- Evaluate the proposed Soul stat multiplier.
- Extend native Alpha compatibility to all Pokémon categories.
- Continue friendship, Dreambond and multiplayer regression testing.

## Development workflow

`main` is protected and requires pull requests and successful build checks. Experimental work is developed on separate branches, including `soul-glitch-alpha`. All branches are protected against deletion and force pushes.

## Credits

Created by Esmae for Nimmerland SMP. Built for Cobblemon and NeoForge, with planned and experimental Mega Showdown integrations. Pokémon and third-party project names belong to their respective owners. Nimmermore is an independent fan project.
