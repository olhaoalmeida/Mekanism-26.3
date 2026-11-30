package fr.iglee42.evolvedmekanism.mixins.tiers.cable;


import fr.iglee42.evolvedmekanism.interfaces.InitializableEnum;
import fr.iglee42.evolvedmekanism.tiers.EMBaseTier;
import fr.iglee42.evolvedmekanism.tiers.cable.EMPipeTier;
import mekanism.api.tier.BaseTier;
import mekanism.common.tier.PipeTier;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Arrays;

@Mixin(value = PipeTier.class,remap = false)
public class PipeTierMixin implements InitializableEnum {
    @Shadow
    @Final
    @Mutable
    private static PipeTier[] $VALUES;

    @Shadow @Final @Mutable
    public static java.util.List<PipeTier> VALUES;
    @Shadow @Final @Mutable
    public static java.util.function.IntFunction<PipeTier> BY_ID;
    @Shadow @Final @Mutable
    public static net.minecraft.network.codec.StreamCodec<io.netty.buffer.ByteBuf, PipeTier> STREAM_CODEC;
    @Shadow @Final @Mutable
    public static com.mojang.serialization.Codec<PipeTier> CODEC;

    /** The cached lookups were built from the vanilla constants in the enum clinit, rebuild them once we added ours. */
    @Unique
    private static void evolvedmekanism$refreshLookups() {
        VALUES = java.util.List.of($VALUES);
        BY_ID = net.minecraft.util.ByIdMap.continuous(PipeTier::ordinal, $VALUES, net.minecraft.util.ByIdMap.OutOfBoundsStrategy.ZERO);
        STREAM_CODEC = net.minecraft.network.codec.ByteBufCodecs.idMapper(BY_ID, PipeTier::ordinal);
        CODEC = net.minecraft.util.StringRepresentable.fromEnum(PipeTier::values);
    }

    @Invoker("<init>")
    public static PipeTier evolvedmekanism$initInvoker(String internalName, int internalId,BaseTier tier, long capacity,int pull){
        throw new AssertionError();
    }

    @Unique
    private static PipeTier evolvedmekanism$addVariant(String internalName, BaseTier tier, long storage,int pull) {
        ArrayList<PipeTier> variants = new ArrayList<>(Arrays.asList($VALUES));
        PipeTier casing = evolvedmekanism$initInvoker(internalName,
                variants.get(variants.size() - 1).ordinal() + 1,
                tier,storage,pull);
        variants.add(casing);
        PipeTierMixin.$VALUES = variants.toArray(new PipeTier[0]);
        evolvedmekanism$refreshLookups();
        return casing;
    }

    @Override
    public void evolvedmekanism$initNewValues() {
        if (EMPipeTier.OVERCLOCKED != null) return;
        EMPipeTier.OVERCLOCKED = evolvedmekanism$addVariant("OVERCLOCKED", EMBaseTier.OVERCLOCKED, 1_024_000,256_000);
        EMPipeTier.QUANTUM = evolvedmekanism$addVariant("QUANTUM",  EMBaseTier.QUANTUM,8_192_000,2_048_000);
        EMPipeTier.DENSE = evolvedmekanism$addVariant("DENSE", EMBaseTier.DENSE,65_536_000,16_384_000);
        EMPipeTier.MULTIVERSAL = evolvedmekanism$addVariant("MULTIVERSAL", EMBaseTier.MULTIVERSAL,524_288_000,131_072_000);
        EMPipeTier.CREATIVE = evolvedmekanism$addVariant("CREATIVE", BaseTier.CREATIVE,Integer.MAX_VALUE,Integer.MAX_VALUE);
    }

}