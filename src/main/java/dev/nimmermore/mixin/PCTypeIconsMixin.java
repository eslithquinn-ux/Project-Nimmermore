package dev.nimmermore.mixin;

import com.cobblemon.mod.common.client.gui.TypeIcon;
import com.cobblemon.mod.common.client.gui.pc.PCGUI;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.llamalad7.mixinextras.sugar.Local;
import dev.nimmermore.client.NaturalTypeIcons;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = PCGUI.class, remap = false)
public abstract class PCTypeIconsMixin {
    @Redirect(method = "render", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/client/gui/TypeIcon;render(Lnet/minecraft/client/gui/GuiGraphics;)V"))
    private void nimmermore$renderNaturalTypes(TypeIcon original, GuiGraphics graphics,
                                               @Local(index = 9) Pokemon pokemon) {
        NaturalTypeIcons.render(original, graphics, NaturalTypeIcons.additionalType(pokemon.getTypes()));
    }
}
