<div align="center">

# Project Nimmermore

**A Cobblemon expansion for Nimmerland SMP**

*One World. One Community. Endless Stories.*

[![Version](https://img.shields.io/badge/version-0.4.4--alpha-orange)](https://github.com/eslithquinn-ux/Project-Nimmermore/releases)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A)](https://www.minecraft.net/)
[![NeoForge](https://img.shields.io/badge/NeoForge-21.1.265-E46B38)](https://neoforged.net/)
[![Cobblemon](https://img.shields.io/badge/Cobblemon-1.8.4-6481CF)](https://cobblemon.com/)
[![Build](https://github.com/eslithquinn-ux/Project-Nimmermore/actions/workflows/build.yml/badge.svg)](https://github.com/eslithquinn-ux/Project-Nimmermore/actions/workflows/build.yml)

[**Releases**](https://github.com/eslithquinn-ux/Project-Nimmermore/releases) · [**Installation**](#installation) · [**Documentation**](#documentation) · [**Changelog**](CHANGELOG.md) · [**Report an Issue**](https://github.com/eslithquinn-ux/Project-Nimmermore/issues)

</div>

---

## Overview

**Project Nimmermore** is an independent, community-developed expansion for [Cobblemon](https://cobblemon.com/) on [NeoForge](https://neoforged.net/), created by **Esmae** for **Nimmerland SMP**. It introduces unique regional forms and establishes the foundation for future original Pokémon and gameplay mechanics.

> [!IMPORTANT]
> **Available Pokémon in v0.4.4-alpha:** **Astral Jirachi** and **Lucid Jirachi** only. Lucid Jirachi is Astral Jirachi's shiny variant, not a separate species. Other Astral Pokémon and original Soulbond Pokémon are not part of this release. Development-only test entities and unfinished systems may still be present in the mod.

## Featured Pokémon: Astral Jirachi

Nimmermore's first playable regional form is a genderless Mythical Pokémon with **Steel / Fairy / Glitch** typing. Its **Lucid** form uses the same gameplay data with an exclusive shiny appearance.

| Attribute | Details |
| :-- | :-- |
| Forms | Astral Jirachi; Lucid Jirachi (shiny) |
| Typing | Steel / Fairy / Glitch |
| Abilities | Serene Grace, Magic Guard |
| Hidden Ability | Adaptability |
| Gender | Genderless |
| Base stat total | **777** |
| EV yield | 3 Special Attack |

| HP | Attack | Defense | Sp. Attack | Sp. Defense | Speed |
| --: | --: | --: | --: | --: | --: |
| 127 | 77 | 117 | 177 | 147 | 132 |

### Included features

- Dedicated Astral and Lucid models, textures, emissive details and particles.
- Native Jirachi animation integration, shared halo and Glitch motion, and form-specific visual effects.
- Automatic regional-form naming: Astral for the regular regional form and Lucid for its shiny variant. Player nicknames take precedence.
- An additional natural Glitch type.
- **Astral Move Affinity:** matching registered Steel, Fairy and Glitch moves become eligible through Cobblemon's TM system. Existing TMs take priority; Nimmermore can provide recipes for eligible moves without TM definitions. Original Jirachi moves remain available. Specific battle-side move restrictions still apply.

For rendering, animations and resource-pack integration, see the [Astral Jirachi technical documentation](docs/ASTRAL-JIRACHI-INTEGRATION.md).

## Compatibility and requirements

| Component | Version | Requirement |
| :-- | :-- | :-- |
| [Minecraft](https://www.minecraft.net/) | 1.21.1 | Required |
| [NeoForge](https://neoforged.net/) | 21.1.265 | Target loader |
| [Java](https://adoptium.net/temurin/releases/?version=21) | 21 | Required |
| [Cobblemon](https://cobblemon.com/) | 1.8.4 | Required |
| [Mega Showdown](https://modrinth.com/mod/mega-showdown) | 1.4 | Required |
| [Lost Lore](https://modrinth.com/mod/lost-lore) | 3.2.0 | Required |
| [Kotlin for Forge](https://modrinth.com/mod/kotlin-for-forge) | Compatible 1.21.1 release | Required |
| [Architectury API](https://modrinth.com/mod/architectury-api) | Compatible NeoForge 1.21.1 release | Required |
| [Accessories](https://modrinth.com/mod/accessories) | Compatible NeoForge 1.21.1 release | Required, including its dependencies |
| [Cobbreeding](https://modrinth.com/mod/cobbreeding) | 2.4.1 | Optional |
| [Sodium](https://modrinth.com/mod/sodium) | Compatible 1.21.1 release | Optional |

**Sodium:** v0.4.4-alpha fixes per-face texture rendering issues with Sodium enabled. A previous temporary workaround using `mixin.features.render.entity=false` is no longer needed *solely for Nimmermore*. See [Sodium compatibility notes](docs/SODIUM.md).

## Installation

1. Download the matching `.jar` from [Releases](https://github.com/eslithquinn-ux/Project-Nimmermore/releases), or obtain a test build from [GitHub Actions](https://github.com/eslithquinn-ux/Project-Nimmermore/actions/workflows/build.yml).
2. Install the required dependencies listed above.
3. Place the Nimmermore JAR in the `mods` directory on **both the server and every client**.
4. Ensure the **same Nimmermore build** is installed on both sides.
5. Back up your world and test on a separate server or instance before deploying to a production world.

> [!WARNING]
> **Alpha software:** this version changes Cobblemon species/form synchronization and contains experimental gameplay systems. Successful automated tests do not guarantee runtime or multiplayer stability. Do not mix versions between client and server.

### Administrator commands

Give yourself the included forms (requires the necessary command permissions):

```mcfunction
/pokegive @s jirachi astral level=100
/pokegive @s jirachi astral shiny level=100
```

## Current development status

The following systems exist as development work or future plans and **must not be treated as production-ready features** of the public alpha:

| Area | Status |
| :-- | :-- |
| Astral / Lucid Jirachi | Included; runtime regression testing continues |
| Astral third typing and TM Move Affinity | Implemented; testing continues |
| Dreambond transformations and Dreambound ability | Experimental test implementation; not a released Pokémon feature |
| Soul type and Soulbond species | Experimental foundations; original species not yet released |
| Custom Terastallization and additional battle integrations | Planned or incomplete |
| Universal Alpha compatibility | Planned |

See [DREAMBOND-TEST.md](DREAMBOND-TEST.md) for experimental test coverage and the [creator guide](docs/CREATOR-GUIDE.md) for species data workflows.

## Documentation

- [Changelog](CHANGELOG.md)
- [Astral Jirachi: models, effects and integration](docs/ASTRAL-JIRACHI-INTEGRATION.md)
- [Creating new Pokémon](docs/CREATOR-GUIDE.md)
- [Naming and model update notes](docs/NAMING-UPDATE.md)
- [Sodium rendering compatibility](docs/SODIUM.md)
- [Wild battle fixes and rollback](docs/WILD-BATTLES.md)
- [Dreambond testing checklist](DREAMBOND-TEST.md)
- [Licensing and attribution](LICENSING.md)

## Development and reporting issues

Automated builds run through [GitHub Actions](https://github.com/eslithquinn-ux/Project-Nimmermore/actions/workflows/build.yml). The workflow builds the mod, runs regression checks, validates resources, and uploads a test artifact.

Please use [GitHub Issues](https://github.com/eslithquinn-ux/Project-Nimmermore/issues) for bug reports. Include the Nimmermore version, Minecraft/NeoForge and Cobblemon versions, relevant logs, and steps to reproduce the issue.

## Credits and licensing

Created by **Esmae** ([eslithquinn-ux](https://github.com/eslithquinn-ux)) for **Nimmerland SMP**.

Original source code is licensed under the [MIT License](LICENSE). Original artwork and assets owned by Esmae are licensed under [Creative Commons Attribution 4.0](https://creativecommons.org/licenses/by/4.0/). See [LICENSING.md](LICENSING.md) for scope, exclusions and attribution conditions.

Project Nimmermore is an independent fan project. Pokémon and third-party project names and assets remain the property of their respective owners; no affiliation or endorsement is implied.
