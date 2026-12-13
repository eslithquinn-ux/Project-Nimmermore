package dev.nimmermore.mixin;

import com.cobblemon.mod.common.client.gui.TypeIcon;
import com.cobblemon.mod.common.client.gui.summary.Summary;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.nimmermore.client.NaturalTypeIcons;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = Summary.class, remap = false)
public abstract class SummaryTypeIconsMixin {
    @Shadow private Pokemon selectedPokemon;

    @Redirect(method = "render", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/client/gui/TypeIcon;render(Lnet/minecraft/client/gui/GuiGraphics;)V"), remap = false)
    private void nimmermore$renderNaturalTypes(TypeIcon original, GuiGraphics graphics) {
        NaturalTypeIcons.render(original, graphics, NaturalTypeIcons.additionalType(selectedPokemon.getTypes()));
    }
}
