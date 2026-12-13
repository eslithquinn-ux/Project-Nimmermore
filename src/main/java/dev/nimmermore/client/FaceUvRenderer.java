package dev.nimmermore.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Vector3f;

/** Draw the baked per-face mapping through the caller's vertex consumer, including shader wrappers. */
public final class FaceUvRenderer {
    private FaceUvRenderer() {}

    public static void draw(ModelPart.Polygon[] faces, PoseStack.Pose pose, VertexConsumer consumer,
                            int light, int overlay, int color) {
        var matrix = pose.pose();
        var scratch = new Vector3f();
        for (var face : faces) {
            pose.transformNormal(face.normal, scratch);
            float nx = scratch.x, ny = scratch.y, nz = scratch.z;
            for (var vertex : face.vertices) {
                var point = vertex.pos;
                matrix.transformPosition(point.x / 16F, point.y / 16F, point.z / 16F, scratch);
                consumer.addVertex(scratch.x, scratch.y, scratch.z, color, vertex.u, vertex.v,
                        overlay, light, nx, ny, nz);
            }
        }
    }
}
