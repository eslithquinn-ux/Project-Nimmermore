package dev.nimmermore.mixin;

import com.cobblemon.mod.common.pokemon.RenderablePokemon;
import com.cobblemon.mod.common.client.gui.TypeIcon;
import dev.nimmermore.client.NaturalTypeIcons;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.github.yajatkaul.mega_showdown.client.battle.storage.BattlePokemonMemory", remap = false)
public abstract class BattleInspectorTypesMixin {
    @Shadow private RenderablePokemon renderablePokemon;

    @Redirect(method = "render", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/client/gui/TypeIcon;render(Lnet/minecraft/client/gui/GuiGraphics;)V"))
    private void nimmermore$renderTypes(TypeIcon icon, GuiGraphics graphics) {
        NaturalTypeIcons.render(icon, graphics, renderablePokemon == null ? null :
            NaturalTypeIcons.additionalType(renderablePokemon.getForm().getTypes()));
    }
}
