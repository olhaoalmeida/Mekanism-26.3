package fr.iglee42.evolvedmekanism.client;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.rendertype.RenderType;

public class EMRenderTypes {

    //TODO(port): the old type was translucent with depth test but without depth write. Mekanism 10.8 renders its multiblock contents with the vanilla translucent block sheet,
    // so reuse that. If sorting artifacts show up, build a dedicated RenderPipeline (RegisterRenderPipelinesEvent) with DepthStencilState write disabled.
    public static RenderType translucentNoDepth() {
        return Sheets.translucentBlockItemSheet();
    }
}
