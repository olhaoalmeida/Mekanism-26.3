package fr.iglee42.emgenerators.tile;

import fr.iglee42.emgenerators.tiers.AdvancedWindGeneratorTier;
import mekanism.api.math.MathUtils;
import mekanism.generators.common.tile.TileEntityWindGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityTieredWindGenerator extends TileEntityWindGenerator {

    private final AdvancedWindGeneratorTier tier;

    //TODO: TileEntityWindGenerator only has the (pos, state) constructor that uses the base WIND_GENERATOR block holder,
    // so the energy storage (attribute based) of the tiered block is not applied until upstream exposes a (Holder<Block>, pos, state) constructor.
    public TileEntityTieredWindGenerator(BlockPos pos, BlockState state, AdvancedWindGeneratorTier tier) {
        super(pos, state);
        this.tier = tier;
    }

    public AdvancedWindGeneratorTier getTier() {
        return tier;
    }

    @Override
    public int getCurrentGeneration() {
        return MathUtils.clampToInt((long) super.getCurrentGeneration() * tier.getMultiplier());
    }
}
