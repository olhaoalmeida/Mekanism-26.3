package fr.iglee42.evolvedmekanism.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.iglee42.evolvedmekanism.client.EMRenderTypes;
import fr.iglee42.evolvedmekanism.client.renderers.datas.MultipleCustomRenderData;
import fr.iglee42.evolvedmekanism.multiblock.apt.APTMultiblockData;
import fr.iglee42.evolvedmekanism.multiblock.apt.TileEntityAPTCasing;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.ModelRenderer;
import mekanism.client.render.MultiblockContentsRenderState;
import mekanism.client.render.RenderResizableCuboid;
import mekanism.client.render.tileentity.MultiblockTileEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class RenderAPT extends MultiblockTileEntityRenderer<APTMultiblockData, TileEntityAPTCasing, RenderAPT.APTRenderState> {

    @Override
    public APTRenderState createRenderState() {
        return new APTRenderState();
    }

    @Override
    public void extractRenderState(TileEntityAPTCasing tile, APTMultiblockData multiblock, APTRenderState state, float partialTick, Vec3 cameraPosition,
          ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        state.renderData = null;
        if (multiblock.inputTank.isEmpty()) {
            return;
        }
        //The chemical glows, so skip looking up the light of the level
        state.calculateLightCoords(tile.getLevel(), multiblock, Level.MAX_BRIGHTNESS);
        float scale = multiblock.prevGasScale;
        float maxY = ModelRenderer.getMaxY(state.height, scale, false);
        RenderResizableCuboid.TexturePicker texture = MekanismRenderer.getSinglePicker(MekanismRenderer.getChemicalTexture(multiblock.inputTank.resource()));
        int color = MekanismRenderer.getColorARGB(multiblock.inputTank.resource(), 0.75F);
        MultipleCustomRenderData data = new MultipleCustomRenderData();
        //Note: the minZ/maxZ are shifted by 0.001 like the original renderer to avoid z-fighting with the casing
        data.add("middle", MultipleCustomRenderData.Cuboid.of(texture, color, 0.01F, 0.01F, 0.011F, state.length - 0.02F, maxY, state.width - 0.019F));
        state.renderData = data;
    }

    @Override
    public void submit(APTRenderState state, PoseStack poseStack, SubmitNodeCollector nodeCollector, CameraRenderState camera) {
        if (state.renderData != null) {
            //TODO(port): the original used a translucent render type without depth writes (EMRenderTypes), now this uses the vanilla translucent block sheet
            state.renderData.submitAll(camera.pos, poseStack, EMRenderTypes.translucentNoDepth(), nodeCollector, state.blockPos, state.renderLocation, state.length,
                  state.width, state.lightCoords);
        }
    }

    @Override
    protected boolean shouldRender(TileEntityAPTCasing tile, APTMultiblockData multiblock, Vec3 camera) {
        return super.shouldRender(tile, multiblock, camera) && !multiblock.inputTank.isEmpty();
    }

    public static class APTRenderState extends MultiblockContentsRenderState {

        @Nullable
        public MultipleCustomRenderData renderData;
    }
}
