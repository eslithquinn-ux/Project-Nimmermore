package dev.nimmermore.mixin;

import com.cobblemon.mod.common.pokemon.Species;
import com.cobblemon.mod.common.api.types.ElementalType;
import dev.nimmermore.SoulbondTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Species.class, remap = false)
public abstract class SpeciesTypesMixin {
    // Cobblemon 1.8.4 omits species labels. The resource ID is assigned outside
    // decode, so the byte must be consumed unconditionally on both sides.
    @Inject(method = "encode", at = @At("TAIL"))
    private void nimmermore$encodeLabels(RegistryFriendlyByteBuf buffer, CallbackInfo ci) {
        var labels = ((Species) (Object) this).getLabels();
        buffer.writeByte((labels.contains("soulbond") ? 1 : 0) | (labels.contains("dreambond") ? 2 : 0));
    }

    @Inject(method = "decode", at = @At("TAIL"))
    private void nimmermore$decodeLabels(RegistryFriendlyByteBuf buffer, CallbackInfo ci) {
        var labels = ((Species) (Object) this).getLabels();
        int flags = buffer.readUnsignedByte();
        if ((flags & 1) != 0) labels.add("soulbond"); else labels.remove("soulbond");
        if ((flags & 2) != 0) labels.add("dreambond"); else labels.remove("dreambond");
    }

    @Inject(method = "getTypes", at = @At("RETURN"), cancellable = true)
    private void nimmermore$appendSoul(CallbackInfoReturnable<Iterable<ElementalType>> cir) {
        cir.setReturnValue(SoulbondTypes.append((Species) (Object) this, cir.getReturnValue()));
    }
}
