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
        if (form.getAspects().contains("astral") && form.getLabels().contains("astral_form")) {
            for (String label : form.getLabels()) {
                if (!label.startsWith("astral_third_type_")) continue;
                String name = label.substring("astral_third_type_".length());
                if (name.equals("soul")) continue;
                ElementalType extra = com.cobblemon.mod.common.api.types.ElementalTypes.get(name);
                if (extra == null) continue;
                java.util.List<ElementalType> result = new java.util.ArrayList<>();
                for (ElementalType type : types) if (!result.contains(type)) result.add(type);
                if (result.size() == 2 && !result.contains(extra)) result.add(extra);
                types = java.util.List.copyOf(result);
                break;
            }
        }
        cir.setReturnValue(types);
    }
}
