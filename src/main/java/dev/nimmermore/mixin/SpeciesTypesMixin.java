package dev.nimmermore.mixin;
import com.cobblemon.mod.common.pokemon.Species;
import com.cobblemon.mod.common.api.types.ElementalType;
import dev.nimmermore.SoulbondTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Species.class, remap = false)
public abstract class SpeciesTypesMixin {
    @Inject(method = "getTypes", at = @At("RETURN"), cancellable = true, remap = false)
    private void nimmermore$appendSoul(CallbackInfoReturnable<Iterable<ElementalType>> cir) {
        cir.setReturnValue(SoulbondTypes.append((Species)(Object)this, cir.getReturnValue()));
    }
}
