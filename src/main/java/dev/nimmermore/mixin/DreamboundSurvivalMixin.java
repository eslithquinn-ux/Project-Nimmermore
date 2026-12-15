package dev.nimmermore.mixin;

import com.cobblemon.mod.common.api.battles.interpreter.Effect;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.ShowdownInterpreter;
import com.cobblemon.mod.common.battles.interpreter.instructions.AbilityInstruction;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.net.messages.client.battle.BattleMessagePacket;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.nimmermore.DreamboundSurvival;
import java.util.LinkedHashSet;
import kotlin.Unit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = AbilityInstruction.class, remap = false)
public abstract class DreamboundSurvivalMixin {
    // Replace just the generic announcement. The rest of the instruction still records the ability.
    @WrapOperation(method = "invoke", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/battles/ShowdownInterpreter;broadcastAbility(" +
            "Lcom/cobblemon/mod/common/api/battles/model/PokemonBattle;" +
            "Lcom/cobblemon/mod/common/api/battles/interpreter/Effect;" +
            "Lcom/cobblemon/mod/common/battles/pokemon/BattlePokemon;)V"))
    private void nimmermore$announceSurvival(ShowdownInterpreter interpreter, PokemonBattle battle,
                                            Effect effect, BattlePokemon target, Operation<Void> original) {
        var instruction = (AbilityInstruction) (Object) this;
        if (!DreamboundSurvival.matches(instruction.getMessage())) {
            original.call(interpreter, battle, effect, target);
            return;
        }

        // Match Cobblemon 1.8.4's broadcastAbility delay. One instruction per save, even in doubles.
        battle.dispatchWaiting(0.5f, () -> {
            var name = target.getEffectedPokemon().getDisplayName(false);
            var packet = new BattleMessagePacket(DreamboundSurvival.notification(name));
            packet.sendToPlayers(new LinkedHashSet<>(battle.getPlayers()));
            return Unit.INSTANCE;
        });
    }
}
