package dev.nimmermore.mixin;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.nimmermore.DisplayNames;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = Pokemon.class, remap = false)
public abstract class PokemonDisplayNameMixin {
    // Cobblemon only calls this fallback after rejecting an empty or absent nickname.
    // Its mark/title decoration still runs afterwards.
    @ModifyExpressionValue(method = "getDisplayName", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/pokemon/Species;getTranslatedName()Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent nimmermore$automaticName(MutableComponent base) {
        return DisplayNames.automatic((Pokemon) (Object) this, base);
    }
}
