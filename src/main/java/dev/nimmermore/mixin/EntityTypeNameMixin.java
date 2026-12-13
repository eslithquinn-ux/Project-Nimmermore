package dev.nimmermore.mixin;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.nimmermore.DisplayNames;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = PokemonEntity.class, remap = false)
public abstract class EntityTypeNameMixin {
    // Hidden nicknames bypass Pokemon.getDisplayName. Respect the visibility setting.
    @ModifyExpressionValue(method = "getTypeName", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/pokemon/Species;getTranslatedName()Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent nimmermore$typeName(MutableComponent base) {
        return DisplayNames.automatic(((PokemonEntity) (Object) this).getPokemon(), base);
    }
}
