package dev.nimmermore.mixin;

import com.cobblemon.mod.common.api.pokedex.entry.PokedexForm;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.client.gui.TypeIcon;
import com.cobblemon.mod.common.client.gui.pokedex.widgets.MovesLearnsetWidget;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.pokemon.Species;
import dev.nimmermore.client.NaturalTypeIcons;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = MovesLearnsetWidget.class, remap = false)
public abstract class DexLearnsetTypeIconsMixin {
    @Unique private ElementalType nimmermore$thirdType;

    @Inject(method = "setLearnset", at = @At("TAIL"))
    private void nimmermore$updateThirdType(Species species, FormData form, List<PokedexForm> availableForms,
                                            PokedexForm dexForm, Function1<Boolean, Unit> onFormChange,
                                            CallbackInfo ci) {
        nimmermore$thirdType = NaturalTypeIcons.additionalType(form.getTypes());
    }

    @Redirect(method = "renderWidget", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/client/gui/TypeIcon;render(Lnet/minecraft/client/gui/GuiGraphics;)V"))
    private void nimmermore$renderNaturalTypes(TypeIcon original, GuiGraphics graphics) {
        NaturalTypeIcons.render(original, graphics, nimmermore$thirdType);
    }
}
