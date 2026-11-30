package fr.iglee42.evolvedmekanism.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.BitSet;
import java.util.List;
import java.util.function.Function;
import java.util.function.IntSupplier;
import fr.iglee42.evolvedmekanism.config.EMConfig;
import fr.iglee42.evolvedmekanism.config.EMWorldConfig.OreVeinConfig;
import fr.iglee42.evolvedmekanism.registries.EMOreType.OreVeinType;
import mekanism.api.SerializationConstants;
import mekanism.api.functions.FloatSupplier;
import mekanism.common.config.value.CachedFloatValue;
import mekanism.common.config.value.CachedIntValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.AbstractOreFeature;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;

//Modified copy of mekanism's ResizableOreFeature (self-configured feature in MC 26.3)
public class EMResizableOreFeature extends AbstractOreFeature {

    public static final MapCodec<EMResizableOreFeature> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
          Codec.list(BlockReplacement.CODEC).fieldOf(SerializationConstants.TARGETS).forGetter(feature -> feature.targetStates),
          OreVeinType.CODEC.fieldOf(SerializationConstants.ORE_TYPE).forGetter(feature -> feature.oreVeinType)
    ).apply(builder, (targetStates, oreVeinType) -> {
        OreVeinConfig veinConfig = EMConfig.world.getVeinConfig(oreVeinType);
        return new EMResizableOreFeature(targetStates, oreVeinType, veinConfig.maxVeinSize(), veinConfig.discardChanceOnAirExposure());
    }));

    private final OreVeinType oreVeinType;
    private final IntSupplier size;
    private final FloatSupplier discardChanceOnAirExposure;

    public EMResizableOreFeature(List<BlockReplacement> targetStates, OreVeinType oreVeinType, IntSupplier size, FloatSupplier discardChanceOnAirExposure) {
        super(targetStates, size instanceof CachedIntValue cached ? cached.getOrDefault() : size.getAsInt(),
              discardChanceOnAirExposure instanceof CachedFloatValue cachedFloat ? cachedFloat.getOrDefault() : discardChanceOnAirExposure.getAsFloat());
        this.oreVeinType = oreVeinType;
        this.size = size;
        this.discardChanceOnAirExposure = discardChanceOnAirExposure;
    }

    protected Heightmap.Types getHeightmapType() {
        return Heightmap.Types.OCEAN_FLOOR_WG;
    }

    @Override
    public MapCodec<EMResizableOreFeature> codec() {
        //TODO(port): EMFeatures must register this CODEC as a Feature MapCodec (see MekanismFeatureTypes.ORE)
        return CODEC;
    }

    @Override
    public final int size() {
        return this.size.getAsInt();
    }

    @Override
    public final float discardChanceOnAirExposure() {
        return this.discardChanceOnAirExposure.getAsFloat();
    }

    @Override
    public boolean canPlaceOre(BlockState state, Function<BlockPos, BlockState> blockGetter, RandomSource random, BlockReplacement targetState, BlockPos.MutableBlockPos orePos) {
        if (!targetState.target().test(state, orePos, random)) {
            return false;
        }
        return shouldSkipAirCheck(random, discardChanceOnAirExposure()) || !isAdjacentToAir(blockGetter, orePos);
    }

    @Override
    public boolean place(WorldGenLevel world, ChunkGenerator chunkGenerator, RandomSource random, BlockPos pos) {
        float angle = random.nextFloat() * Mth.PI;
        float adjustedSize = size() / 8.0F;
        int i = Mth.ceil((adjustedSize + 1.0F) / 2.0F);
        double sin = Math.sin(angle) * adjustedSize;
        double cos = Math.cos(angle) * adjustedSize;
        double xMin = pos.getX() + sin;
        double xMax = pos.getX() - sin;
        double zMin = pos.getZ() + cos;
        double zMax = pos.getZ() - cos;
        double yMin = pos.getY() + random.nextInt(3) - 2;
        double yMax = pos.getY() + random.nextInt(3) - 2;
        int minXStart = pos.getX() - Mth.ceil(adjustedSize) - i;
        int minYStart = pos.getY() - 2 - i;
        int minZStart = pos.getZ() - Mth.ceil(adjustedSize) - i;
        int width = 2 * (Mth.ceil(adjustedSize) + i);
        int height = 2 * (2 + i);
        for (int x = minXStart; x <= minXStart + width; ++x) {
            for (int z = minZStart; z <= minZStart + width; ++z) {
                if (minYStart <= world.getHeight(getHeightmapType(), x, z)) {
                    return doPlace(world, random, xMin, xMax, zMin, zMax, yMin, yMax, minXStart, minYStart, minZStart, width, height);
                }
            }
        }
        return false;
    }

    protected boolean doPlace(WorldGenLevel world, RandomSource random, double xMin, double xMax, double zMin, double zMax, double yMin,
                              double yMax, int minXStart, int minYStart, int minZStart, int width, int height) {
        BitSet bitset = new BitSet(width * height * width);
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        int size = size();
        double[] adouble = new double[size * 4];
        for (int k = 0; k < size; ++k) {
            float f = k / (float) size;
            int k4 = k * 4;
            adouble[k4] = Mth.lerp(f, xMin, xMax);
            adouble[k4 + 1] = Mth.lerp(f, yMin, yMax);
            adouble[k4 + 2] = Mth.lerp(f, zMin, zMax);
            double d3 = random.nextDouble() * size / 16D;
            adouble[k4 + 3] = ((Mth.sin(Mth.PI * f) + 1) * d3 + 1) / 2D;
        }
        for (int i = 0; i < size - 1; ++i) {
            int i4 = i * 4;
            if (adouble[i4 + 3] > 0) {
                for (int j = i + 1; j < size; ++j) {
                    int j4 = j * 4;
                    if (adouble[j4 + 3] > 0) {
                        double d1 = adouble[i4] - adouble[j4];
                        double d2 = adouble[i4 + 1] - adouble[j4 + 1];
                        double d3 = adouble[i4 + 2] - adouble[j4 + 2];
                        double d4 = adouble[i4 + 3] - adouble[j4 + 3];
                        if (d4 * d4 > d1 * d1 + d2 * d2 + d3 * d3) {
                            if (d4 > 0) {
                                adouble[j4 + 3] = -1;
                            } else {
                                adouble[i4 + 3] = -1;
                            }
                        }
                    }
                }
            }
        }
        int i = 0;
        try (BulkSectionAccess bulkSectionAccess = new BulkSectionAccess(world)) {
            float discardChanceOnAirExposure = discardChanceOnAirExposure();
            for (int j = 0; j < size; ++j) {
                int j4 = j * 4;
                double d1 = adouble[j4 + 3];
                if (d1 >= 0) {
                    double d2 = adouble[j4];
                    double d3 = adouble[j4 + 1];
                    double d4 = adouble[j4 + 2];
                    int xStart = Math.max(Mth.floor(d2 - d1), minXStart);
                    int yStart = Math.max(Mth.floor(d3 - d1), minYStart);
                    int zStart = Math.max(Mth.floor(d4 - d1), minZStart);
                    int xEnd = Math.max(Mth.floor(d2 + d1), xStart);
                    int yEnd = Math.max(Mth.floor(d3 + d1), yStart);
                    int zEnd = Math.max(Mth.floor(d4 + d1), zStart);
                    for (int x = xStart; x <= xEnd; ++x) {
                        double d5 = (x + 0.5D - d2) / d1;
                        double d5_squared = d5 * d5;
                        if (d5_squared < 1) {
                            for (int y = yStart; y <= yEnd; ++y) {
                                double d6 = (y + 0.5D - d3) / d1;
                                double d6_squared = d6 * d6;
                                if (d5_squared + d6_squared < 1) {
                                    for (int z = zStart; z <= zEnd; ++z) {
                                        double d7 = (z + 0.5D - d4) / d1;
                                        if (d5_squared + d6_squared + d7 * d7 < 1.0D && !world.isOutsideBuildHeight(y)) {
                                            int l2 = x - minXStart + (y - minYStart) * width + (z - minZStart) * width * height;
                                            if (!bitset.get(l2)) {
                                                bitset.set(l2);
                                                mutablePos.set(x, y, z);
                                                if (world.ensureCanWrite(mutablePos)) {
                                                    LevelChunkSection section = bulkSectionAccess.getSection(mutablePos);
                                                    if (section != null) {
                                                        int sectionX = SectionPos.sectionRelative(x);
                                                        int sectionY = SectionPos.sectionRelative(y);
                                                        int sectionZ = SectionPos.sectionRelative(z);
                                                        BlockState state = section.getBlockState(sectionX, sectionY, sectionZ);
                                                        for (BlockReplacement targetState : this.targetStates) {
                                                            if (canPlaceOre(state, bulkSectionAccess::getBlockState, random, targetState, mutablePos)) {
                                                                section.setBlockState(sectionX, sectionY, sectionZ, targetState.state(), false);
                                                                ++i;
                                                                break;
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return i > 0;
    }
}
