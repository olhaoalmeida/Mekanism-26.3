package fr.iglee42.evolvedmekanism.client.renderers.datas;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.LinkedHashMap;
import java.util.Map;
import mekanism.client.render.RenderResizableCuboid;
import mekanism.client.render.RenderResizableCuboid.SideRender;
import mekanism.client.render.RenderResizableCuboid.TexturePicker;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/**
 * Holds a set of named cuboids that are all drawn relative to the same multiblock render location. Replaces the old Model3D based implementation.
 */
public class MultipleCustomRenderData {

    /**
     * A single textured cuboid, all coordinates are relative to the render location.
     */
    public record Cuboid(@SideRender.SideRenderFlags byte sides, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, TexturePicker texture, int color) {

        public static Cuboid of(TexturePicker texture, int color, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, Direction... ignoredFaces) {
            byte sides = SideRender.ALL_FACES;
            for (Direction ignored : ignoredFaces) {
                sides &= (byte) ~SideRender.of(ignored);
            }
            return new Cuboid(sides, minX, minY, minZ, maxX, maxY, maxZ, texture, color);
        }
    }

    private final Map<String, Cuboid> cuboids = new LinkedHashMap<>();

    public Map<String, Cuboid> getCuboids() {
        return cuboids;
    }

    public String add(String id, Cuboid cuboid) {
        this.cuboids.put(id, cuboid);
        return id;
    }

    public void submitAll(Vec3 camPos, PoseStack poseStack, RenderType renderType, SubmitNodeCollector nodeCollector, BlockPos terPos, BlockPos renderLocation,
          int length, int width, int light) {
        for (Cuboid c : cuboids.values()) {
            RenderResizableCuboid.renderObject(camPos, poseStack, renderType, nodeCollector, c.sides(), c.minX(), c.minY(), c.minZ(), c.maxX(), c.maxY(), c.maxZ(),
                  c.texture(), OverlayTexture.NO_OVERLAY, light, c.color(), terPos, renderLocation, length, width);
        }
    }

    public static void clearCaches() {
        //Nothing is cached anymore, kept so that callers do not need to care
    }
}
