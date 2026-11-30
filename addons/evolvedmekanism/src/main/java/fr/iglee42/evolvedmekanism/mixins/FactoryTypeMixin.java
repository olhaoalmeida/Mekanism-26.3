package fr.iglee42.evolvedmekanism.mixins;


import fr.iglee42.evolvedmekanism.EvolvedMekanismLang;
import fr.iglee42.evolvedmekanism.interfaces.InitializableEnum;
import fr.iglee42.evolvedmekanism.registries.EMBlockTypes;
import fr.iglee42.evolvedmekanism.registries.EMBlocks;
import fr.iglee42.evolvedmekanism.registries.EMFactoryType;
import mekanism.api.text.ILangEntry;
import mekanism.common.MekanismLang;
import mekanism.common.content.blocktype.FactoryType;
import mekanism.common.content.blocktype.Machine;
import mekanism.common.registration.impl.BlockRegistryObject;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Supplier;

@Mixin(value = FactoryType.class,remap = false)
public class FactoryTypeMixin implements InitializableEnum {
    @Shadow
    @Final
    @Mutable
    private static FactoryType[] $VALUES;

    @Shadow @Final @Mutable
    public static java.util.List<FactoryType> VALUES;
    @Shadow @Final @Mutable
    public static java.util.function.IntFunction<FactoryType> BY_ID;
    @Shadow @Final @Mutable
    public static net.minecraft.network.codec.StreamCodec<io.netty.buffer.ByteBuf, FactoryType> STREAM_CODEC;
    @Shadow @Final @Mutable
    public static com.mojang.serialization.Codec<FactoryType> CODEC;

    /** The cached lookups were built from the vanilla constants in the enum clinit, rebuild them once we added ours. */
    @Unique
    private static void evolvedmekanism$refreshLookups() {
        VALUES = java.util.List.of($VALUES);
        BY_ID = net.minecraft.util.ByIdMap.continuous(FactoryType::ordinal, $VALUES, net.minecraft.util.ByIdMap.OutOfBoundsStrategy.WRAP);
        STREAM_CODEC = net.minecraft.network.codec.ByteBufCodecs.idMapper(BY_ID, FactoryType::ordinal);
        CODEC = net.minecraft.util.StringRepresentable.fromEnum(FactoryType::values);
    }

    @Invoker("<init>")
    public static FactoryType evolvedmekanism$initInvoker(String internalName, int internalId, String registryNameComponent, ILangEntry langEntry, Supplier<Machine.FactoryMachine<?>> baseMachine, Supplier<BlockRegistryObject<?, ?>> baseBlock){
        throw new AssertionError();
    }

    @Unique
    private static FactoryType evolvedmekanism$addVariant(String internalName, String registryNameComponent, ILangEntry langEntry, Supplier<Machine.FactoryMachine<?>> baseMachine, Supplier<BlockRegistryObject<?, ?>> baseBlock) {
        ArrayList<FactoryType> variants = new ArrayList<>(Arrays.asList($VALUES));
        FactoryType casing = evolvedmekanism$initInvoker(internalName,
                variants.get(variants.size() - 1).ordinal() + 1,
                registryNameComponent,langEntry,baseMachine,baseBlock);
        variants.add(casing);
        FactoryTypeMixin.$VALUES = variants.toArray(new FactoryType[0]);
        evolvedmekanism$refreshLookups();
        return casing;
    }

    @Override
    public void evolvedmekanism$initNewValues() {
        if (EMFactoryType.ALLOYING != null) return;
        EMFactoryType.ALLOYING = evolvedmekanism$addVariant("ALLOYING", "alloying", EvolvedMekanismLang.ALLOYING,()-> EMBlockTypes.ALLOYER,()-> EMBlocks.ALLOYER);
        EMFactoryType.FLUID_ALLOYING = evolvedmekanism$addVariant("FLUID_ALLOYING", "fluid_alloying", EvolvedMekanismLang.FLUID_ALLOYING, () -> EMBlockTypes.FLUID_ALLOYER, () -> EMBlocks.FLUID_ALLOYER);
        EMFactoryType.FLUID_COMBINING = evolvedmekanism$addVariant("FLUID_COMBINING", "fluid_combining", EvolvedMekanismLang.FLUID_COMBINING, () -> EMBlockTypes.FLUID_COMBINER, () -> EMBlocks.FLUID_COMBINER);
    }
}