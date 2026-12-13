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

    @Unique private boolean nimmermore$syncedBreedable;
    @Unique private AstralForms.Affinity nimmermore$affinity;

    @Inject(method = "encode", at = @At("TAIL"))
    private void nimmermore$encodeThirdType(RegistryFriendlyByteBuf buffer, CallbackInfo ci) {
        var form = (FormData) (Object) this;
        if (AstralForms.isAstral(form)) {
            buffer.writeUtf(AstralForms.configuredThirdType(form));
            // Egg groups are also omitted from species and form sync.
            buffer.writeBoolean(AstralForms.canBreed(form));
        }
    }

    @Inject(method = "decode", at = @At("TAIL"))
    private void nimmermore$decodeThirdType(RegistryFriendlyByteBuf buffer, CallbackInfo ci) {
        var form = (FormData) (Object) this;
        nimmermore$affinity = null;
        nimmermore$syncedThirdType = AstralForms.isAstral(form) ? buffer.readUtf() : null;
        nimmermore$syncedBreedable = nimmermore$syncedThirdType != null && buffer.readBoolean();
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
            if (nimmermore$affinity == null) nimmermore$affinity = new AstralForms.Affinity();
            boolean breedable = nimmermore$syncedThirdType == null
                ? AstralForms.canBreed(form) : nimmermore$syncedBreedable;
            cir.setReturnValue(nimmermore$affinity.resolve(form, cir.getReturnValue(), breedable));
        }
    }
}
