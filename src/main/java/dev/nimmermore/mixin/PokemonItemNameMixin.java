package dev.nimmermore.mixin;

import com.cobblemon.mod.common.item.PokemonItem;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.nimmermore.DisplayNames;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = PokemonItem.class, remap = false)
public abstract class PokemonItemNameMixin {
    @ModifyExpressionValue(method = "getName", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/pokemon/Species;getTranslatedName()Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent nimmermore$itemName(MutableComponent base, ItemStack stack) {
        var data = ((PokemonItem) (Object) this).getSpeciesAndAspects(stack);
        return data == null ? base : DisplayNames.fromAspects(base, data.getFirst().getName(), data.getSecond());
    }
}
