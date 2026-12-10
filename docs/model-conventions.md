# Model asset conventions

Use lowercase snake_case for editable .bbmodel filenames, model and texture filenames, resource paths, geometry identifiers, bones, groups, locators, and animation identifiers. Update all references together when renaming. Preserve Cobblemon schema keys and case-sensitive enum values (e.g. rootBone, poseTypes, STAND, PORTRAIT). Do not rename native bones incompatibly with native animations. The packaged asset validator checks lowercase paths and Astral Jirachi identifiers. Reference: Cobblemon 1.8.4 NeoForge JAR, assets/cobblemon/bedrock/pokemon/.
