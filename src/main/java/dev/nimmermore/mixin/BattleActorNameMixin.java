package dev.nimmermore.mixin;

import com.cobblemon.mod.common.battles.actor.PokemonBattleActor;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.nimmermore.DisplayNames;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = PokemonBattleActor.class, remap = false)
public abstract class BattleActorNameMixin {
    @ModifyExpressionValue(method = "getName", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/pokemon/Species;getTranslatedName()Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent nimmermore$wildName(MutableComponent base) {
        var pokemon = ((PokemonBattleActor) (Object) this).getPokemon().getEffectedPokemon();
        return DisplayNames.astral(pokemon) ? pokemon.getDisplayName(false) : base;
    }
}
