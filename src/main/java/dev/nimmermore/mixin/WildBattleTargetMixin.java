package dev.nimmermore.mixin;

import com.cobblemon.mod.common.api.storage.party.PartyStore;
import com.cobblemon.mod.common.battles.BattleBuilder;
import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.battles.BattleStartResult;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.activestate.InactivePokemonState;
import com.cobblemon.mod.common.pokemon.activestate.SentOutState;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BattleBuilder.class, remap = false)
public abstract class WildBattleTargetMixin {
    // All PvE overloads delegate here. The wild actor snapshots its position in
    // its constructor, which can run before PokemonServerDelegate's first tick.
    @Inject(method = "pve(Lnet/minecraft/server/level/ServerPlayer;"
        + "Lcom/cobblemon/mod/common/entity/pokemon/PokemonEntity;Ljava/util/UUID;"
        + "Lcom/cobblemon/mod/common/battles/BattleFormat;ZZF"
        + "Lcom/cobblemon/mod/common/api/storage/party/PartyStore;)"
        + "Lcom/cobblemon/mod/common/battles/BattleStartResult;", at = @At("HEAD"))
    private void nimmermore$bindWildTarget(ServerPlayer player, PokemonEntity target, UUID lead,
            BattleFormat format, boolean clone, boolean heal, float fleeDistance, PartyStore party,
            CallbackInfoReturnable<BattleStartResult> callback) {
        var level = player.serverLevel();
        if (target.level() != level || !level.getServer().isSameThread()) return;
        var pokemon = target.getPokemon();
        if (!(pokemon.getState() instanceof InactivePokemonState)) return;
        if (!pokemon.isWild() || target.getOwnerUUID() != null || target.getBattleId() != null) return;
        if (!target.isAlive() || target.isDeadOrDying() || pokemon.isFainted()
                || level.getEntity(target.getId()) != target) return;

        // Mirror the normal first tick on this exact live entity. Leaving the
        // wild slot empty can strand the lead's animation future before turn 1.
        pokemon.setState(new SentOutState(target));
    }
}
