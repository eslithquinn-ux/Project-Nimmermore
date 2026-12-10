package dev.nimmermore.mixin;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.pokemon.Pokemon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.github.yajatkaul.mega_showdown.client.battle.hud.MovePreviewWidget", remap = false)
public abstract class MoveInspectorStabMixin {
    @Shadow private boolean isSTAB;

    @Inject(method = "setSTAB", at = @At("TAIL"))
    private void nimmermore$includeThirdType(Pokemon pokemon, ElementalType type, CallbackInfo ci) {
        if (pokemon == null || type == null) return;
        for (ElementalType natural : pokemon.getTypes()) {
            if (natural.equals(type)) { isSTAB = true; break; }
        }
    }
}
