# Changelog

## 0.4.5-alpha

- When Dreambound prevents a knockout, both battle participants see one localized lavender message with the Pokémon’s nickname or species name. The message replaces the generic ability announcement for that activation. Dreambound’s trigger conditions and damage calculation are unchanged.

## 0.4.4-alpha · local test build

- Fixed missing halos, tags and incorrect textures on models with per-face UVs when Sodium is enabled. The fix is client-side and requires no configuration override. Added [renderer checks](docs/SODIUM.md).

## 0.4.3-alpha · local test build

- Restored the shared Jirachi glitch and halo movement from both supplied models. Astral and Lucid each use their own portal and enchantment colors. Added [export and overlap checks](docs/ASTRAL-JIRACHI-INTEGRATION.md).

## 0.4.2-alpha · local test build

- Fixed a wild battle stall before turn 1 when a challenge arrives before the opponent’s first world tick. The battle now uses the existing live Pokémon entity. See [reproduction, test results and rollback](docs/WILD-BATTLES.md).

## 0.4.1-alpha · local test build

- Added localized Astral and Lucid display names based on existing form and shiny state. Kept nicknames, titles and the original species identity. Protected the summary editor from writing generated names into saves.
- Integrated the two owner-supplied Jirachi models and shared their 14 standard actions and poser. Removed custom action clips, overlapping decoration tracks and duplicate particle triggers.
- Removed the custom level-100 attack, its code, localization and exclusive effects. The original Jirachi learnset remains. Preserved shared move effects under `third_eye_` resource names. Packs referencing the earlier internal paths need the same rename.
- Updated Astral drafts to share a verified base poser when available. Added naming, model and animation checks. See [test results and upgrade instructions](docs/NAMING-UPDATE.md).

## 0.4.0-alpha · local test build

- Added a native-data workflow for original species, Astral/Lucid additions and Mega drafts. Includes starter templates, disabled spawn examples, level evolution, dex entries, translated names, resolvers, posers and optional Soulbond and Dreambond flags. Validated drafts can add files and merge new language keys.
- Added SHA-512 verification for existing dependency versions, data and Bedrock validation, packaged reference assertions, Java rule checks, Python mutation tests and repeatable Showdown simulations. Updated CI and included the existing license and attribution files in the JAR.
- Adapted the existing Dreambond stabilization work. Moved battle checks to roster serialization, selected opening slots, canceled stale animation callbacks, handled battle copies separately, guarded server state, and preserved original ability metadata. Replaced the hard-coded wheel restriction with the shared opt-in rule. Added localized feedback, recovery checks and test coverage. Corrected the documented stat increase to +110 without changing stats.
- Added species label and Astral breeding eligibility sync. Requires matching versions on both ends. Retained the original test ID compatibility rule. Reused the per-form learnset through evolution resolution and invalidated it on move reload or client sync.
- Fixed the missing middle defender type in the Mega Showdown preview, neutral custom matchups, and the extra Soul icon for a species with one base type. Restored omitted Max Move slots for custom damaging types without inventing custom Max attacks.
- Added unchanged copies of the Jirachi particle sheets at the singular atlas path. Added a low-priority native Substitute reference for the empty-aspect spawn interval. Preserved Astral and Lucid artwork, stats, abilities, learnset, lore, palette and effects.
- Replaced outdated prototype notes and added a creator guide, runtime findings, limitations, manual checklist and rollback procedure.

## 0.3.0-alpha

- Use native 3D Astral and Lucid Jirachi portraits/profiles instead of sprite overrides; retain sprite assets.

- Added Astral Jirachi and its Lucid shiny palette with Bedrock models, emissive layers, particles, sprites, and battle animations.
- Added targeted third-eye beam effects.
- Synchronized configurable third types and added Astral Move Affinity for native TMs and eligible egg moves.
- Added packaged resource validation to CI.

## 0.1.0-alpha
- Initial mod foundation and CI build workflow.

## 0.2.0-alpha (prototype)
- Dreambond command, friendship and ownership validation, pre-battle hook, test species.
