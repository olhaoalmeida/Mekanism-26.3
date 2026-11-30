package fr.iglee42.evolvedmekanism.mixins.tiers;


import fr.iglee42.evolvedmekanism.interfaces.InitializableEnum;
import fr.iglee42.evolvedmekanism.tiers.EMBaseTier;
import mekanism.api.tier.BaseTier;
import mekanism.common.tier.FactoryTier;
import net.minecraft.world.level.material.MapColor;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Arrays;

@Mixin(value = BaseTier.class,remap = false)
public class BaseTierMixin implements InitializableEnum {
    @Shadow
    @Final
    @Mutable
    private static BaseTier[] $VALUES;

    @Shadow @Final @Mutable
    public static java.util.List<BaseTier> VALUES;
    @Shadow @Final @Mutable
    public static java.util.function.IntFunction<BaseTier> BY_ID;
    @Shadow @Final @Mutable
    public static net.minecraft.network.codec.StreamCodec<io.netty.buffer.ByteBuf, BaseTier> STREAM_CODEC;
    @Shadow @Final @Mutable
    public static com.mojang.serialization.Codec<BaseTier> CODEC;

    /** The cached lookups were built from the vanilla constants in the enum clinit, rebuild them once we added ours. */
    @Unique
    private static void evolvedmekanism$refreshLookups() {
        VALUES = java.util.List.of($VALUES);
        BY_ID = net.minecraft.util.ByIdMap.continuous(BaseTier::ordinal, $VALUES, net.minecraft.util.ByIdMap.OutOfBoundsStrategy.ZERO);
        STREAM_CODEC = net.minecraft.network.codec.ByteBufCodecs.idMapper(BY_ID, BaseTier::ordinal);
        CODEC = net.minecraft.util.StringRepresentable.fromEnum(BaseTier::values);
    }

    @Invoker("<init>")
    public static BaseTier evolvedmekanism$initInvoker(String internalName, int internalId,String name, int rgb, MapColor mapColor){
        throw new AssertionError();
    }

    @Unique
    private static String evolvedmekanism$upperName(String name) {
        StringBuilder sb = new StringBuilder();
        for (String part : name.split("_")) {
            if (part.isEmpty()) continue;
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return sb.toString();
    }

    @Unique
    private static BaseTier evolvedmekanism$addVariant(String internalName, int rgb,MapColor mapColor) {
        ArrayList<BaseTier> variants = new ArrayList<>(Arrays.asList($VALUES));
        BaseTier casing = evolvedmekanism$initInvoker(internalName,
                variants.get(variants.size() - 1).ordinal() + 1,
                evolvedmekanism$upperName(internalName.toLowerCase()),
                rgb,
                mapColor);
        variants.add(casing);
        BaseTierMixin.$VALUES = variants.toArray(new BaseTier[0]);
        evolvedmekanism$refreshLookups();
        return casing;
    }

    @Override
    public void evolvedmekanism$initNewValues() {
        if (EMBaseTier.OVERCLOCKED != null) return;
        EMBaseTier.OVERCLOCKED = evolvedmekanism$addVariant("OVERCLOCKED", 0x00DD00,MapColor.COLOR_LIGHT_GREEN);
        EMBaseTier.QUANTUM = evolvedmekanism$addVariant("QUANTUM", 0xFC9EFA,MapColor.COLOR_PURPLE);
        EMBaseTier.DENSE = evolvedmekanism$addVariant("DENSE", 0xFDF55F,MapColor.GOLD);
        EMBaseTier.MULTIVERSAL = evolvedmekanism$addVariant("MULTIVERSAL", 0x5A575A,MapColor.COLOR_BLACK);
    }

    @Inject(method = "<clinit>", at =@At("TAIL"))
    private static void evolvedmekanism$initNewValues(CallbackInfo ci) {
        if (EMBaseTier.OVERCLOCKED != null) return;
        EMBaseTier.OVERCLOCKED = evolvedmekanism$addVariant("OVERCLOCKED", 0x00DD00,MapColor.COLOR_LIGHT_GREEN);
        EMBaseTier.QUANTUM = evolvedmekanism$addVariant("QUANTUM", 0xFC9EFA,MapColor.COLOR_PURPLE);
        EMBaseTier.DENSE = evolvedmekanism$addVariant("DENSE", 0xFDF55F,MapColor.GOLD);
        EMBaseTier.MULTIVERSAL = evolvedmekanism$addVariant("MULTIVERSAL", 0x5A575A,MapColor.COLOR_BLACK);
    }

    @Inject(method = "getTier",at = @At("HEAD"),cancellable = true)
    private static void evolvedmekanism$getNewTier(int tier, CallbackInfoReturnable<BaseTier> cir){
        if (tier == 5) cir.setReturnValue(EMBaseTier.OVERCLOCKED);
        if (tier == 6) cir.setReturnValue(EMBaseTier.QUANTUM);
        if (tier == 7) cir.setReturnValue(EMBaseTier.DENSE);
        if (tier == 8) cir.setReturnValue(EMBaseTier.MULTIVERSAL);
    }

}