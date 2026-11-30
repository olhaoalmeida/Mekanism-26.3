package fr.iglee42.evolvedmekanism.mixins.tiers;


import fr.iglee42.evolvedmekanism.interfaces.InitializableEnum;
import fr.iglee42.evolvedmekanism.tiers.EMBaseTier;
import fr.iglee42.evolvedmekanism.tiers.EMFactoryTier;
import mekanism.api.tier.BaseTier;
import mekanism.common.tier.FactoryTier;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Arrays;

@Mixin(value = FactoryTier.class,remap = false)
public class FactoryTierMixin implements InitializableEnum {
    @Shadow
    @Final
    @Mutable
    private static FactoryTier[] $VALUES;


    @Shadow @Final @Mutable
    public static java.util.List<FactoryTier> VALUES;
    @Shadow @Final @Mutable
    public static java.util.function.IntFunction<FactoryTier> BY_ID;
    @Shadow @Final @Mutable
    public static net.minecraft.network.codec.StreamCodec<io.netty.buffer.ByteBuf, FactoryTier> STREAM_CODEC;
    @Shadow @Final @Mutable
    public static com.mojang.serialization.Codec<FactoryTier> CODEC;

    /** The cached lookups were built from the vanilla constants in the enum clinit, rebuild them once we added ours. */
    @Unique
    private static void evolvedmekanism$refreshLookups() {
        VALUES = java.util.List.of($VALUES);
        BY_ID = net.minecraft.util.ByIdMap.continuous(FactoryTier::ordinal, $VALUES, net.minecraft.util.ByIdMap.OutOfBoundsStrategy.ZERO);
        STREAM_CODEC = net.minecraft.network.codec.ByteBufCodecs.idMapper(BY_ID, FactoryTier::ordinal);
        CODEC = net.minecraft.util.StringRepresentable.fromEnum(FactoryTier::values);
    }

    @Invoker("<init>")
    public static FactoryTier evolvedmekanism$initInvoker(String internalName, int internalId,BaseTier tier, int process){
        throw new AssertionError();
    }

    @Unique
    private static FactoryTier evolvedmekanism$addVariant(String internalName, BaseTier tier, int process) {
        ArrayList<FactoryTier> variants = new ArrayList<>(Arrays.asList($VALUES));
        FactoryTier casing = evolvedmekanism$initInvoker(internalName,
                variants.get(variants.size() - 1).ordinal() + 1,
                tier,process);
        variants.add(casing);
        FactoryTierMixin.$VALUES = variants.toArray(new FactoryTier[0]);
        evolvedmekanism$refreshLookups();
        return casing;
    }

    @Override
    public void evolvedmekanism$initNewValues() {
        if (EMFactoryTier.OVERCLOCKED != null)return;
        EMFactoryTier.OVERCLOCKED = evolvedmekanism$addVariant("OVERCLOCKED", EMBaseTier.OVERCLOCKED,11);
        EMFactoryTier.QUANTUM = evolvedmekanism$addVariant("QUANTUM",  EMBaseTier.QUANTUM,13);
        EMFactoryTier.DENSE = evolvedmekanism$addVariant("DENSE", EMBaseTier.DENSE,15);
        EMFactoryTier.MULTIVERSAL = evolvedmekanism$addVariant("MULTIVERSAL", EMBaseTier.MULTIVERSAL,17);
        EMFactoryTier.CREATIVE = evolvedmekanism$addVariant("CREATIVE", BaseTier.CREATIVE,19);
    }
}