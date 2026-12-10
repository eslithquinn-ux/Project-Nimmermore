package dev.nimmermore;

import java.util.Map;
import net.neoforged.fml.ModList;

/** Uses Lost Lore's existing custom-type rendering bridge when present. */
public final class NimmerTypes {
    private NimmerTypes() {}
    @SuppressWarnings("unchecked")
    public static void init() {
        if (!ModList.get().isLoaded("lost_lore")) {
            com.mojang.logging.LogUtils.getLogger().warn("Nimmermore custom types require Lost Lore 3.2.0 in this alpha.");
            return;
        }
        try {
            Class<?> registry = Class.forName("com.github.lvantic.lost_lore.cobblemon.CustomTypeRegistry");
            var create = registry.getMethod("createNewType", String.class, String.class, int.class, String.class, String.class, String.class);
            create.invoke(null, "Soul", "cobblemon.type.soul", 0x91F5DF, "soul", "Max Resonance", "Eternal Resonance");
            create.invoke(null, "Glitch", "cobblemon.type.glitch", 0xD946EF, "glitch", "Max Corruption", "Reality Override");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Nimmermore custom type registration failed", e);
        }
    }
}
