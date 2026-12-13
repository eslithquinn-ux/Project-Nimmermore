package dev.nimmermore.mixin;

import com.cobblemon.mod.common.client.gui.summary.widgets.NicknameEntryWidget;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.nimmermore.DisplayNames;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NicknameEntryWidget.class, remap = false)
public abstract class NicknameEntryMixin {
    // Cobblemon writes the editor's value back as a nickname, even on selection.
    // Keep an empty default in the 12-character editor. Render the full automatic
    // name only as a label so translations can never be truncated into saved data.
    @ModifyExpressionValue(method = "setSelectedPokemon", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/pokemon/Species;getTranslatedName()Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent nimmermore$emptyDefault(MutableComponent base, Pokemon pokemon) {
        return DisplayNames.astral(pokemon) ? Component.empty() : base;
    }

    @ModifyExpressionValue(method = "setSelectedPokemon", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/pokemon/Pokemon;getDisplayName$default(Lcom/cobblemon/mod/common/pokemon/Pokemon;ZILjava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent nimmermore$editNicknameOnly(MutableComponent value, Pokemon pokemon) {
        return DisplayNames.astral(pokemon) && DisplayNames.unnamed(pokemon) ? Component.empty() : value;
    }

    @ModifyExpressionValue(method = "renderWidget", at = @At(value = "INVOKE", ordinal = 0,
        target = "Lcom/cobblemon/mod/common/client/gui/summary/widgets/NicknameEntryWidget;getValue()Ljava/lang/String;"))
    private String nimmermore$label(String value) {
        var widget = (NicknameEntryWidget) (Object) this;
        var pokemon = widget.getPokemon();
        return value.isEmpty() && !widget.isFocused() && DisplayNames.astral(pokemon)
            ? pokemon.getDisplayName(false).getString() : value;
    }

    @Unique private boolean nimmermore$loadingName;

    // setValue immediately calls the responder. Suppress only this programmatic
    // write, never an actual edit (even before the server echoes the last key).
    @WrapOperation(method = "setSelectedPokemon", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/client/gui/summary/widgets/NicknameEntryWidget;setValue(Ljava/lang/String;)V"))
    private void nimmermore$loadText(NicknameEntryWidget widget, String value, Operation<Void> original) {
        nimmermore$loadingName = DisplayNames.astral(widget.getPokemon());
        try {
            original.call(widget, value);
        } finally {
            nimmermore$loadingName = false;
        }
    }

    @Inject(method = "updateNickname", at = @At("HEAD"), cancellable = true)
    private void nimmermore$skipInitialUpdate(String value, CallbackInfo ci) {
        if (nimmermore$loadingName) ci.cancel();
    }
}
