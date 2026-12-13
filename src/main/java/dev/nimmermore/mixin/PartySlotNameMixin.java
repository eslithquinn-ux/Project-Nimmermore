package dev.nimmermore.mixin;

import com.cobblemon.mod.common.client.gui.interact.partyselect.PartySlotButton;
import com.cobblemon.mod.common.pokemon.RenderablePokemon;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.nimmermore.DisplayNames;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = PartySlotButton.class, remap = false)
public abstract class PartySlotNameMixin {
    @Shadow @Final private RenderablePokemon renderablePokemon;

    // This picker only has a renderable snapshot and checks nicknames before this call.
    @ModifyExpressionValue(method = "renderWidget", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/pokemon/Species;getTranslatedName()Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent nimmermore$partyName(MutableComponent base) {
        return DisplayNames.fromAspects(base, renderablePokemon.getSpecies().getName(), renderablePokemon.getAspects());
    }
}
