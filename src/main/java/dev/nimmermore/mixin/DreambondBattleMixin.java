package dev.nimmermore.mixin;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.BattleRegistry;
import dev.nimmermore.Dreambond;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BattleRegistry.class, remap = false)
public abstract class DreambondBattleMixin {
    // In 1.8.4 PRE may still be cancelled and POST runs after team serialization.
    @Inject(method = "startShowdown", at = @At("HEAD"))
    private void nimmermore$awakenLeads(PokemonBattle battle, CallbackInfo ci) {
        Dreambond.awakenLeads(battle);
    }
}
