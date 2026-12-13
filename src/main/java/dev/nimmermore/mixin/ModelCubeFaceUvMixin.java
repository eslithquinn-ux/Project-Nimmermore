package dev.nimmermore.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nimmermore.client.FaceUvModels;
import dev.nimmermore.client.FaceUvRenderer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Set;

@Mixin(ModelPart.Cube.class)
public abstract class ModelCubeFaceUvMixin {
    @Shadow @Final @Mutable private ModelPart.Polygon[] polygons;

    @Unique private boolean nimmermore$renderMappedFaces;

    // ModelPart creates polygons in this order, independent of the order of the direction set.
    @Unique private static final Direction[] nimmermore$polygonOrder = {
        Direction.DOWN, Direction.UP, Direction.WEST, Direction.NORTH, Direction.EAST, Direction.SOUTH
    };
    @Unique private static final String[] nimmermore$bedrockFaces = {
        "up", "down", "west", "north", "east", "south"
    };

    @Inject(method = "<init>", at = @At("RETURN"))
    private void nimmermore$applyFaceUvs(int textureU, int textureV, float x, float y, float z,
                                         float width, float height, float depth, float growX, float growY,
                                         float growZ, boolean mirror, float atlasWidth, float atlasHeight,
                                         Set<Direction> directions, CallbackInfo ci) {
        var texture = FaceUvModels.textureFor(textureU);
        if (texture == null) return;

        var textured = new ArrayList<ModelPart.Polygon>(polygons.length);
        int index = 0;
        for (int faceIndex = 0; faceIndex < nimmermore$polygonOrder.length; faceIndex++) {
            if (!directions.contains(nimmermore$polygonOrder[faceIndex])) continue;
            var polygon = polygons[index++];
            var face = texture.faces().getAsJsonObject(nimmermore$bedrockFaces[faceIndex]);
            if (face == null) continue;

            var origin = face.getAsJsonArray("uv");
            var size = face.getAsJsonArray("uv_size");
            float u0 = origin.get(0).getAsFloat() / texture.width();
            float v0 = origin.get(1).getAsFloat() / texture.height();
            float u1 = u0 + size.get(0).getAsFloat() / texture.width();
            float v1 = v0 + size.get(1).getAsFloat() / texture.height();

            if (faceIndex < 2) {
                float startV = v0;
                v0 = v1;
                v1 = startV;
            }
            float[] u = {u1, u0, u0, u1};
            float[] v = {v0, v0, v1, v1};
            int turns = face.has("uv_rotation") ? Math.floorMod(face.get("uv_rotation").getAsInt() / 90, 4) : 0;
            for (int vertex = 0; vertex < polygon.vertices.length; vertex++) {
                int corner = ((mirror ? 3 - vertex : vertex) + turns) % 4;
                polygon.vertices[vertex] = polygon.vertices[vertex].remap(u[corner], v[corner]);
            }
            textured.add(polygon);
        }
        polygons = textured.toArray(ModelPart.Polygon[]::new);
        // Decide once at bake time, only for a successfully remapped cube.
        nimmermore$renderMappedFaces = ModList.get().isLoaded("sodium");
    }

    // Sodium caches the constructor's box UVs, which are temporary lookup
    // markers for these cubes. Submit the mapped faces before that fast path.
    @Inject(method = "compile", at = @At("HEAD"), cancellable = true)
    private void nimmermore$compileMappedFaces(PoseStack.Pose pose, VertexConsumer consumer,
                                               int light, int overlay, int color, CallbackInfo ci) {
        if (!nimmermore$renderMappedFaces) return;
        FaceUvRenderer.draw(polygons, pose, consumer, light, overlay, color);
        ci.cancel();
    }
}
