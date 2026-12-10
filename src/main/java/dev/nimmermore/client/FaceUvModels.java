package dev.nimmermore.client;

import com.cobblemon.mod.common.client.render.models.blockbench.TexturedModel;
import com.cobblemon.mod.common.client.render.models.blockbench.pose.Bone;
import com.cobblemon.mod.common.client.render.models.blockbench.repository.VaryingModelRepository;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import kotlin.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

public final class FaceUvModels {
    private static final String SUFFIX = ".nimmergeo.json";
    private static final int CUBE_MARKER = 65536;
    private static final ThreadLocal<List<CubeTexture>> BAKING = new ThreadLocal<>();

    private FaceUvModels() {}

    public static void register() {
        VaryingModelRepository.INSTANCE.registerFactory(SUFFIX, FaceUvModels::load);
    }

    private static Pair<ResourceLocation, Bone> load(ResourceLocation id, Resource resource) {
        try (var reader = resource.openAsReader()) {
            var json = JsonParser.parseReader(reader).getAsJsonObject();
            var geometry = json.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            var description = geometry.getAsJsonObject("description");
            float width = description.get("texture_width").getAsFloat();
            float height = description.get("texture_height").getAsFloat();

            var faceTextures = new ArrayList<CubeTexture>();
            for (var entry : geometry.getAsJsonArray("bones")) {
                var cubes = entry.getAsJsonObject().getAsJsonArray("cubes");
                if (cubes == null) continue;
                for (var value : cubes) {
                    var cube = value.getAsJsonObject();
                    var uv = cube.get("uv");
                    if (!uv.isJsonObject()) continue;
                    var marker = new JsonArray(2);
                    marker.add(CUBE_MARKER + faceTextures.size());
                    marker.add(0);
                    faceTextures.add(new CubeTexture(uv.getAsJsonObject(), width, height));
                    cube.add("uv", marker);
                }
            }

            var model = TexturedModel.Companion.from(json.toString());
            if (model == null) throw new IllegalStateException("Invalid Nimmermore geometry " + id);

            // The native baker still creates bones, locators, poses and cube geometry.
            BAKING.set(faceTextures);
            try {
                String path = id.getPath();
                String key = path.substring(path.lastIndexOf('/') + 1, path.length() - ".json".length());
                return new Pair<>(ResourceLocation.fromNamespaceAndPath(id.getNamespace(), key),
                    (Bone) (Object) model.create().bakeRoot());
            } finally {
                BAKING.remove();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to read Nimmermore geometry " + id, e);
        }
    }

    public static CubeTexture textureFor(int textureU) {
        var textures = BAKING.get();
        int index = textureU - CUBE_MARKER;
        return textures != null && index >= 0 && index < textures.size() ? textures.get(index) : null;
    }

    public record CubeTexture(JsonObject faces, float width, float height) {}
}
