package dev.nimmermore.mixin;

import com.cobblemon.mod.common.api.types.tera.TeraType;
import com.cobblemon.mod.common.api.types.tera.elemental.ElementalTypeTeraType;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.nimmermore.AstralForms;
import dev.nimmermore.SoulbondTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Pokemon.class, remap = false)
public abstract class PokemonTeraTypeMixin {
    @Inject(method = "setTeraType", at = @At("HEAD"), cancellable = true)
    private void nimmermore$restrictCustomTeraTypes(TeraType teraType, CallbackInfo ci) {
        if (!(teraType instanceof ElementalTypeTeraType elemental)) return;

        var pokemon = (Pokemon) (Object) this;
        switch (elemental.getType().getShowdownId()) {
            case "glitch" -> {
                if (!AstralForms.isAstral(pokemon.getForm())) ci.cancel();
            }
            case "soul" -> {
                if (!SoulbondTypes.eligible(pokemon.getSpecies())) ci.cancel();
            }
        }
    }
}
