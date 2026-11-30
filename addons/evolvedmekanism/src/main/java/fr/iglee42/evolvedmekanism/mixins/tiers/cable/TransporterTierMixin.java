package fr.iglee42.evolvedmekanism.mixins.tiers.cable;


import fr.iglee42.evolvedmekanism.interfaces.InitializableEnum;
import fr.iglee42.evolvedmekanism.tiers.EMBaseTier;
import fr.iglee42.evolvedmekanism.tiers.cable.EMTransporterTier;
import mekanism.api.tier.BaseTier;
import mekanism.common.tier.TransporterTier;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Arrays;

@Mixin(value = TransporterTier.class,remap = false)
public class TransporterTierMixin implements InitializableEnum {
    @Shadow
    @Final
    @Mutable
    private static TransporterTier[] $VALUES;

    @Shadow @Final @Mutable
    public static java.util.List<TransporterTier> VALUES;
    @Shadow @Final @Mutable
    public static java.util.function.IntFunction<TransporterTier> BY_ID;
    @Shadow @Final @Mutable
    public static net.minecraft.network.codec.StreamCodec<io.netty.buffer.ByteBuf, TransporterTier> STREAM_CODEC;
    @Shadow @Final @Mutable
    public static com.mojang.serialization.Codec<TransporterTier> CODEC;

    /** The cached lookups were built from the vanilla constants in the enum clinit, rebuild them once we added ours. */
    @Unique
    private static void evolvedmekanism$refreshLookups() {
        VALUES = java.util.List.of($VALUES);
        BY_ID = net.minecraft.util.ByIdMap.continuous(TransporterTier::ordinal, $VALUES, net.minecraft.util.ByIdMap.OutOfBoundsStrategy.ZERO);
        STREAM_CODEC = net.minecraft.network.codec.ByteBufCodecs.idMapper(BY_ID, TransporterTier::ordinal);
        CODEC = net.minecraft.util.StringRepresentable.fromEnum(TransporterTier::values);
    }

    @Invoker("<init>")
    public static TransporterTier evolvedmekanism$initInvoker(String internalName, int internalId,BaseTier tier, int pull,int s){
        throw new AssertionError();
    }

    @Unique
    private static TransporterTier evolvedmekanism$addVariant(String internalName, BaseTier tier, int pull,int s) {
        ArrayList<TransporterTier> variants = new ArrayList<>(Arrays.asList($VALUES));
        TransporterTier casing = evolvedmekanism$initInvoker(internalName,
                variants.get(variants.size() - 1).ordinal() + 1,
                tier,pull,s);
        variants.add(casing);
        TransporterTierMixin.$VALUES = variants.toArray(new TransporterTier[0]);
        evolvedmekanism$refreshLookups();
        return casing;
    }

    @Override
    public void evolvedmekanism$initNewValues() {
        if (EMTransporterTier.OVERCLOCKED != null)return;
        EMTransporterTier.OVERCLOCKED = evolvedmekanism$addVariant("OVERCLOCKED", EMBaseTier.OVERCLOCKED, 128,75);
        EMTransporterTier.QUANTUM = evolvedmekanism$addVariant("QUANTUM",  EMBaseTier.QUANTUM,256,100);
        EMTransporterTier.DENSE = evolvedmekanism$addVariant("DENSE", EMBaseTier.DENSE,512,150);
        EMTransporterTier.MULTIVERSAL = evolvedmekanism$addVariant("MULTIVERSAL", EMBaseTier.MULTIVERSAL,1024,200);
        EMTransporterTier.CREATIVE = evolvedmekanism$addVariant("CREATIVE", BaseTier.CREATIVE,Integer.MAX_VALUE,Integer.MAX_VALUE);
    }
}