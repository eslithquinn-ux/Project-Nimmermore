package dev.nimmermore.mixin;

import com.cobblemon.mod.common.client.gui.TypeIcon;
import com.cobblemon.mod.common.client.gui.summary.Summary;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.api.types.ElementalType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = Summary.class, remap = false)
public abstract class SummarySoulIconMixin {
    @Shadow private Pokemon selectedPokemon;

    @Redirect(method = "render", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/client/gui/TypeIcon;render(Lnet/minecraft/client/gui/GuiGraphics;)V"), remap = false)
    private void nimmermore$renderSoulTypes(TypeIcon original, GuiGraphics graphics) {
        java.util.List<ElementalType> types = new java.util.ArrayList<>();
        for (ElementalType type : selectedPokemon.getTypes()) types.add(type);
        if (types.size() != 3) {
            original.render(graphics);
            return;
        }
        float x = original.getX().floatValue();
        float y = original.getY().floatValue();
        boolean dual = original.getSecondaryType() != null;
        new TypeIcon(x - (dual ? 16f : 8f), y, original.getType(), null,
            true, false, 15f, 7.5f, original.getOpacity()).render(graphics);
        if (dual) {
            new TypeIcon(x, y, original.getSecondaryType(), null,
                true, false, 15f, 7.5f, original.getOpacity()).render(graphics);
        }
        new TypeIcon(x + 16f, y, types.get(2), null,
            true, false, 15f, 7.5f, original.getOpacity()).render(graphics);
    }
}
