package dev.nimmermore.mixin;

import com.cobblemon.mod.common.api.types.ElementalType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "name.modid.client.CustomTooltipRenderer", remap = false)
public abstract class BattleExtrasTooltipMixin {
    @Inject(method = "renderTypeIcon", at = @At("HEAD"), cancellable = true)
    private static void nimmermore$icon(GuiGraphics g, int x, int y, ElementalType type, CallbackInfo ci) {
        if (nimmermore$draw(g, x, y, type, 9)) ci.cancel();
    }

    @Inject(method = "renderTypeIconSmall", at = @At("HEAD"), cancellable = true)
    private static void nimmermore$small(GuiGraphics g, int x, int y, ElementalType type, CallbackInfo ci) {
        if (nimmermore$draw(g, x, y, type, 6)) ci.cancel();
    }

    @Inject(method = "renderTypeIconLarge", at = @At("HEAD"), cancellable = true)
    private static void nimmermore$large(GuiGraphics g, int x, int y, ElementalType type, CallbackInfo ci) {
        if (nimmermore$draw(g, x, y, type, 18)) ci.cancel();
    }

    private static boolean nimmermore$draw(GuiGraphics g, int x, int y, ElementalType type, int size) {
        if (type == null) return false;
        String id = type.getName().toLowerCase(java.util.Locale.ROOT);
        if (!id.equals("glitch") && !id.equals("soul")) return false;
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath("mega_showdown",
            "textures/gui/types/" + id + (size == 18 ? "" : "_small") + ".png");
        int source = size == 18 ? 36 : 18;
        g.blit(texture, x, y, size, size, 0f, 0f, source, source, source, source);
        return true;
    }
}
