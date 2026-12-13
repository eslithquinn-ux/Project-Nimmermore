package dev.nimmermore.mixin;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.nimmermore.TypeMatchups;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.github.yajatkaul.mega_showdown.client.battle.hud.MovePreviewWidget", remap = false)
public abstract class MoveInspectorStabMixin {
    @Shadow private boolean isSTAB;

    // 1.4 passes only getFirst and getLast. Its three-argument overload accepts
    // null in the last slot for one chart lookup. Leave ordinary pairs alone.
    @WrapOperation(method = "renderWidget", at = @At(value = "INVOKE",
        target = "Lcom/github/yajatkaul/mega_showdown/utils/TypeEffectivenessUtils;getEffectiveness(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)D"))
    private double nimmermore$allTypes(String attack, String first, String last, Operation<Double> lookup,
                                       @Local(index = 11) List<ElementalType> types) {
        if (types.size() == 2 && !TypeMatchups.neutral(attack)
                && !TypeMatchups.neutral(first) && !TypeMatchups.neutral(last))
            return lookup.call(attack, first, last);
        return TypeMatchups.effectiveness(attack, types, ElementalType::getShowdownId,
            id -> lookup.call(attack, id, null));
    }

    @WrapOperation(method = "renderWidget", at = @At(value = "INVOKE",
        target = "Lcom/github/yajatkaul/mega_showdown/utils/TypeEffectivenessUtils;getEffectiveness(Ljava/lang/String;Ljava/lang/String;)D"))
    private double nimmermore$singleType(String attack, String defender, Operation<Double> lookup) {
        return TypeMatchups.neutral(attack) || TypeMatchups.neutral(defender) ? 1 : lookup.call(attack, defender);
    }

    @Inject(method = "setSTAB", at = @At("TAIL"))
    private void nimmermore$includeThirdType(Pokemon pokemon, ElementalType type, CallbackInfo ci) {
        if (pokemon == null || type == null) return;
        for (ElementalType natural : pokemon.getTypes()) {
            if (natural.equals(type)) { isSTAB = true; break; }
        }
    }
}
