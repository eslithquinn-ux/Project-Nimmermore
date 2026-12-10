package dev.nimmermore.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.api.types.ElementalTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MoveTemplate.class, remap = false)
public abstract class AstralRuptureTypeMixin {
    @Shadow @Final private String name;
    @Shadow @Final @Mutable private ElementalType elementalType;

    // Correct the actual move metadata, not just a single GUI icon.
    // Leave all other moves and dummy templates untouched.
    @Inject(method = "<init>", at = @At("RETURN"))
    private void nimmermore$restoreGlitchType(CallbackInfo ci) {
        if (!"astralrupture".equalsIgnoreCase(name)) return;
        if (((Object) this) instanceof MoveTemplate.Dummy) return;
        ElementalType glitch = ElementalTypes.get("glitch");
        if (glitch != null) elementalType = glitch;
    }
}
