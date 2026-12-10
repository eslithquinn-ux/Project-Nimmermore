package dev.nimmermore.client;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.client.gui.TypeIcon;
import net.minecraft.client.gui.GuiGraphics;

public final class NaturalTypeIcons {
    private NaturalTypeIcons() {}

    public static ElementalType thirdType(Iterable<ElementalType> types) {
        var iterator = types.iterator();
        if (!iterator.hasNext()) return null;
        iterator.next();
        if (!iterator.hasNext()) return null;
        iterator.next();
        return iterator.hasNext() ? iterator.next() : null;
    }

    public static void render(TypeIcon original, GuiGraphics graphics, ElementalType third) {
        if (third == null || original.getSecondaryType() == null) {
            original.render(graphics);
            return;
        }

        float x = original.getX().floatValue();
        float y = original.getY().floatValue();
        if (original.getCenteredX()) x -= 9;
        if (!original.getSmall()) y += 4.5f;
        ElementalType[] types = {original.getType(), original.getSecondaryType(), third};
        for (int i = 0; i < types.length; i++) {
            new TypeIcon(x + 9 * i, y, types[i], null, original.getCenteredX(), true,
                9, 4.5f, original.getOpacity()).render(graphics);
        }
    }
}
