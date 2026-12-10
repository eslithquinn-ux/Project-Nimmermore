# Soulbond type alpha
Mark each independent Nimmermore Soulbond species with the species label `soulbond`. Keep primaryType and secondaryType as elemental types. Species and FormData getTypes append registered Soul for marked Nimmermore species; Cobblemon's ShowdownSpecies constructor consumes these iterables. Test species: Normal/Fairy/Soul, including Dreambound form. Ordinary species and unmarked Astral variants are unchanged.

This patch does not yet enforce Soul through in-battle type replacement or Terastallization, alter UI layouts that read only primary/secondary type, restrict Soul Tera assignment, or implement the stat multiplier. Runtime testing is required.

## Custom typing eligibility
Soul is reserved for explicitly labeled Soulbond species and is appended as an additional type. Glitch is optional and reserved for explicitly designated Astral regional forms; it occupies a normal primary or secondary slot. Regular Pokémon and Soulbonds must not receive Glitch. Astral forms must not receive Soul. Runtime enforcement of Glitch eligibility, temporary type changes and Tera assignment is pending; this section defines policy, not implemented enforcement.
