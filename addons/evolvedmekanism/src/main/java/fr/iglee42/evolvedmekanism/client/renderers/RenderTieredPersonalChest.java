package fr.iglee42.evolvedmekanism.client.renderers;

import fr.iglee42.evolvedmekanism.EvolvedMekanism;
import fr.iglee42.evolvedmekanism.tiles.TileEntityTieredPersonalChest;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.resources.model.sprite.SpriteId;
import org.jspecify.annotations.Nullable;

/**
 * Same approach as Mekanism's RenderPersonalChest: reuse vanilla's chest renderer with a custom sprite.
 * TODO(port): the texture {@code evolvedmekanism:models/<tier>_personal_chest} has to be in the blocks atlas (assets/evolvedmekanism/textures/block/models/),
 * and be stitched (Mekanism relies on the item model using it); verify in game.
 */
public class RenderTieredPersonalChest extends ChestRenderer<TileEntityTieredPersonalChest> {

    public RenderTieredPersonalChest(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Nullable
    @Override
    protected SpriteId getCustomSprite(TileEntityTieredPersonalChest chest, ChestRenderState state) {
        return Sheets.BLOCKS_MAPPER.apply(EvolvedMekanism.rl("models/" + chest.getTier().getBaseTier().getSerializedName() + "_personal_chest"));
    }
}
