package dev.nimmermore.mixin;

import com.cobblemon.mod.common.api.pokemon.moves.Learnset;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.api.types.ElementalTypes;
import com.cobblemon.mod.common.pokemon.FormData;
import dev.nimmermore.AstralForms;
import dev.nimmermore.SoulbondTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = FormData.class, remap = false)
public abstract class FormDataTypesMixin {
    @Unique private String nimmermore$syncedThirdType;

    @Inject(method = "encode", at = @At("TAIL"))
    private void nimmermore$encodeThirdType(RegistryFriendlyByteBuf buffer, CallbackInfo ci) {
        var form = (FormData) (Object) this;
        if (AstralForms.isAstral(form)) {
            buffer.writeUtf(AstralForms.configuredThirdType(form));
        }
    }

    @Inject(method = "decode", at = @At("TAIL"))
    private void nimmermore$decodeThirdType(RegistryFriendlyByteBuf buffer, CallbackInfo ci) {
        var form = (FormData) (Object) this;
        nimmermore$syncedThirdType = AstralForms.isAstral(form) ? buffer.readUtf() : null;
    }

    @Inject(method = "getTypes", at = @At("RETURN"), cancellable = true)
    private void nimmermore$appendNaturalType(CallbackInfoReturnable<Iterable<ElementalType>> cir) {
        var form = (FormData) (Object) this;
        if (!AstralForms.isAstral(form)) {
            cir.setReturnValue(SoulbondTypes.append(form.getSpecies(), cir.getReturnValue()));
            return;
        }

        String name = nimmermore$syncedThirdType == null
            ? AstralForms.configuredThirdType(form) : nimmermore$syncedThirdType;
        if (name.isEmpty() || name.equals("soul")) return;
        ElementalType thirdType = ElementalTypes.get(name);
        if (thirdType == null) return;

        var types = new ArrayList<ElementalType>(3);
        cir.getReturnValue().forEach(types::add);
        if (types.size() == 2 && !types.contains(thirdType)) {
            types.add(thirdType);
            cir.setReturnValue(List.copyOf(types));
        }
    }

    @Inject(method = "getMoves", at = @At("RETURN"), cancellable = true)
    private void nimmermore$applyAffinity(CallbackInfoReturnable<Learnset> cir) {
        var form = (FormData) (Object) this;
        if (AstralForms.isAstral(form)) {
            cir.setReturnValue(AstralForms.withAffinity(form, cir.getReturnValue()));
        }
    }
}
