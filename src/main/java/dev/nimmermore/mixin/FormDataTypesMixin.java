package dev.nimmermore.mixin;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.api.types.ElementalType;
import dev.nimmermore.SoulbondTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FormData.class, remap = false)
public abstract class FormDataTypesMixin {
    @Inject(method = "getTypes", at = @At("RETURN"), cancellable = true, remap = false)
    private void nimmermore$appendSoul(CallbackInfoReturnable<Iterable<ElementalType>> cir) {
        FormData form = (FormData)(Object)this;
        Iterable<ElementalType> types = SoulbondTypes.append(form.getSpecies(), cir.getReturnValue());
        if (form.getAspects().contains("astral") && form.getLabels().contains("astral_form") && "cobblemon:jirachi".equals(form.getSpecies().getResourceIdentifier().toString())) {
            ElementalType glitch = com.cobblemon.mod.common.api.types.ElementalTypes.get("glitch");
            if (glitch != null) {
                java.util.List<ElementalType> result = new java.util.ArrayList<>();
                for (ElementalType type : types) if (type != glitch) result.add(type);
                result.add(glitch);
                types = java.util.List.copyOf(result);
            }
        }
        cir.setReturnValue(types);
    }
}
