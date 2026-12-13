package dev.nimmermore.mixin;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.client.gui.TypeIcon;
import com.cobblemon.mod.common.client.gui.pokedex.widgets.PokemonInfoWidget;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.pokemon.Species;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.nimmermore.DisplayNames;
import net.minecraft.network.chat.MutableComponent;
import dev.nimmermore.client.NaturalTypeIcons;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PokemonInfoWidget.class, remap = false)
public abstract class DexInfoTypeIconsMixin {
    @Unique private ElementalType nimmermore$thirdType;

    @Inject(method = "updateType", at = @At("TAIL"))
    private void nimmermore$updateThirdType(Species species, FormData form, CallbackInfo ci) {
        nimmermore$thirdType = NaturalTypeIcons.additionalType(form.getTypes());
    }

    // Display the shiny variant in the form caption without changing the dex lookup key.
    @ModifyExpressionValue(method = "renderWidget", at = @At(value = "INVOKE", ordinal = 0,
        target = "Lcom/cobblemon/mod/common/util/LocalizationUtilsKt;lang(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent nimmermore$formCaption(MutableComponent original) {
        var widget = (PokemonInfoWidget) (Object) this;
        var preview = widget.getRenderablePokemon();
        return preview != null && preview.getAspects().contains("astral")
            ? DisplayNames.formLabel(widget.getParent().getShiny()) : original;
    }

    @Redirect(method = "renderWidget", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/client/gui/TypeIcon;render(Lnet/minecraft/client/gui/GuiGraphics;)V"))
    private void nimmermore$renderNaturalTypes(TypeIcon original, GuiGraphics graphics) {
        NaturalTypeIcons.render(original, graphics, nimmermore$thirdType);
    }
}
