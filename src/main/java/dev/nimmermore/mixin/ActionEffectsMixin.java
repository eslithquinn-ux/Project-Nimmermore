package dev.nimmermore.mixin;

import com.cobblemon.mod.common.api.moves.animations.ActionEffectTimeline;
import com.cobblemon.mod.common.api.moves.animations.ActionEffects;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import dev.nimmermore.AstralForms;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ActionEffects.class, remap = false)
public abstract class ActionEffectsMixin {
    @Inject(method = "getEffectWithBattleContext", at = @At("HEAD"), cancellable = true)
    private void nimmermore$selectThirdEyeEffect(ResourceLocation move, BattlePokemon battler,
                                             CallbackInfoReturnable<ActionEffectTimeline> cir) {
        var form = battler.getEffectedPokemon().getForm();
        if (!AstralForms.isAstral(form) || !form.getLabels().contains("astral_third_eye_beams")) return;

        var key = ResourceLocation.fromNamespaceAndPath("nimmermore", "third_eye_" + move.getPath());
        var effect = ActionEffects.INSTANCE.getActionEffects().get(key);
        if (effect != null) cir.setReturnValue(effect);
    }
}
