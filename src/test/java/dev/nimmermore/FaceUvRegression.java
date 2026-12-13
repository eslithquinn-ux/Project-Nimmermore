package dev.nimmermore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nimmermore.client.FaceUvRenderer;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import org.joml.Quaternionf;

/** Compare the complete ordered vertex stream to Minecraft's unmodified cube renderer. */
public final class FaceUvRegression {
    private static final int LIGHT = 0x00A00070, OVERLAY = 0x00030005, COLOR = 0x7F123456;

    private static VertexConsumer recorder(List<List<Object>> vertices) {
        return (VertexConsumer) Proxy.newProxyInstance(VertexConsumer.class.getClassLoader(),
                new Class<?>[]{VertexConsumer.class}, (proxy, method, args) -> {
                    if (!method.getName().equals("addVertex") || method.getParameterCount() != 11) {
                        throw new AssertionError("Unexpected vertex operation " + method);
                    }
                    vertices.add(List.of(args));
                    return null;
                });
    }

    private static void compare(PoseStack.Pose pose, boolean mirror, Set<Direction> directions)
            throws ReflectiveOperationException {
        var cube = new ModelPart.Cube(0, 0, -4, 2, 1, 7, 5, directions.size() == 1 ? 0 : 3,
                0, 0, 0, mirror, 256, 64, directions);
        var field = ModelPart.Cube.class.getDeclaredField("polygons");
        field.setAccessible(true);
        var faces = (ModelPart.Polygon[]) field.get(cube);
        // Use non-box coordinates on both halves of the atlas after construction.
        for (int i = 0; i < faces.length; i++) {
            var corners = faces[i].vertices;
            for (int j = 0; j < corners.length; j++) {
                corners[j] = corners[j].remap((i + 33 * j + 64) / 256F, (2 * i + j) / 64F);
            }
        }
        var expected = new ArrayList<List<Object>>();
        var actual = new ArrayList<List<Object>>();
        cube.compile(pose, recorder(expected), LIGHT, OVERLAY, COLOR);
        FaceUvRenderer.draw(faces, pose, recorder(actual), LIGHT, OVERLAY, COLOR);
        if (actual.size() != directions.size() * 4 || !actual.equals(expected)) {
            throw new AssertionError("Vertex mismatch, mirror=" + mirror + ", faces=" + directions);
        }
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        var stack = new PoseStack();
        for (boolean mirror : List.of(false, true)) {
            compare(stack.last(), mirror, EnumSet.allOf(Direction.class));
            stack.pushPose();
            stack.translate(1.75, -0.5, 6);
            stack.mulPose(new Quaternionf().rotateXYZ(0.3F, 0.9F, -0.4F));
            stack.scale(-2, 3, 0.25F);
            compare(stack.last(), mirror, EnumSet.allOf(Direction.class));
            compare(stack.last(), mirror, EnumSet.of(Direction.NORTH));
            stack.popPose();
        }
        System.out.println("Per-face rendering matches Minecraft for 6 normal, mirrored and flat cases.");
    }
}
