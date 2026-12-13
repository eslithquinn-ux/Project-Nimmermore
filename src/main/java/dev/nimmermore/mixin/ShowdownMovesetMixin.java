package dev.nimmermore.mixin;

import com.cobblemon.mod.common.api.moves.Moves;
import com.cobblemon.mod.common.api.moves.categories.DamageCategories;
import com.cobblemon.mod.common.battles.ShowdownMoveset;
import dev.nimmermore.TypeMatchups;
import kotlin.Unit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ShowdownMoveset.class, remap = false)
public abstract class ShowdownMovesetMixin {
    // Mega Showdown 1.4 omits unregistered Max attacks entirely. Cobblemon's
    // mapper and wire codec require one nullable entry per ordinary move.
    @Inject(method = "setGimmickMapping", at = @At("HEAD"))
    private void nimmermore$alignMaxMoves(CallbackInfoReturnable<Unit> cir) {
        var set = (ShowdownMoveset) (Object) this;
        var max = set.getMaxMoves();
        if (max == null || max.size() >= set.getMoves().size()) return;
        var omitted = set.getMoves().stream().map(slot -> {
            var move = Moves.getByName(slot.getId());
            return move != null && move.getDamageCategory() != DamageCategories.INSTANCE.getSTATUS()
                && TypeMatchups.neutral(move.getElementalType().getShowdownId());
        }).toList();
        if (omitted.contains(true)) set.setMaxMoves(TypeMatchups.alignMaxMoves(max, omitted));
    }
}
