package dev.nimmermore.mixin;

import com.cobblemon.mod.common.api.moves.Moves;
import dev.nimmermore.AstralForms;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Moves.class, remap = false)
public abstract class MovesMixin {
    @Inject(method = {"reload", "receiveSyncPacket$common"}, at = @At("TAIL"))
    private void nimmermore$invalidateAffinity(CallbackInfo ci) {
        AstralForms.invalidateAffinity();
    }
}
