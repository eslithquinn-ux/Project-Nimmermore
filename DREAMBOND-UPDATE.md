# Experimental Dreambond update
Replace/add the files under src in the existing working repository. Keep the working build workflow and Gradle configuration. Install on both client and server.

Provisional Sturdy-style full-HP protection, +100 BST (existing test form), major status/confusion/flinch/forced-switch/stat-drop protection. Physical overworld knockback and absolute ability replacement immunity are not implemented. Menu uses the existing Mega icon and sends the existing validated command. Test battle sync, ability restoration after relog, and GUI ordering. No compilation or runtime test performed. Do not deploy to production.

Fainting: subscribe to Cobblemon Pokemon and battle faint events, revert original and battle copy, preserve zero HP, announce to owner in lavender. Test event ordering, duplicate messages and revival in battle; Showdown synchronization is not verified.
