package fr.iglee42.evolvedmekanism.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.IntSupplier;

import fr.iglee42.evolvedmekanism.config.EMConfig;
import mekanism.api.SerializationConstants;
import mekanism.api.functions.FloatSupplier;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import fr.iglee42.evolvedmekanism.registries.EMOreType.OreVeinType;
import fr.iglee42.evolvedmekanism.config.EMWorldConfig.OreVeinConfig;

//TODO(port): no longer a FeatureConfiguration in MC 26.3 (features carry their own config); kept as a plain data holder.
public record EMResizableOreFeatureConfig(List<BlockReplacement> targetStates, OreVeinType oreVeinType, IntSupplier size,
                                          FloatSupplier discardChanceOnAirExposure) {

    public static final Codec<EMResizableOreFeatureConfig> CODEC = RecordCodecBuilder.create(builder -> builder.group(
          Codec.list(BlockReplacement.CODEC).fieldOf(SerializationConstants.TARGETS).forGetter(config -> config.targetStates),
          OreVeinType.CODEC.fieldOf(SerializationConstants.ORE_TYPE).forGetter(config -> config.oreVeinType)
    ).apply(builder, (targetStates, oreVeinType) -> {
        OreVeinConfig veinConfig = EMConfig.world.getVeinConfig(oreVeinType);
        return new EMResizableOreFeatureConfig(targetStates, oreVeinType, veinConfig.maxVeinSize(), veinConfig.discardChanceOnAirExposure());
    }));
}
