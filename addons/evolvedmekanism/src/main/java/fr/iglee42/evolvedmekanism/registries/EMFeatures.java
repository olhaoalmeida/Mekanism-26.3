package fr.iglee42.evolvedmekanism.registries;

import fr.iglee42.evolvedmekanism.EvolvedMekanism;
import fr.iglee42.evolvedmekanism.world.EMResizableOreFeature;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;

public class EMFeatures {

    private EMFeatures() {
    }

    public static final DeferredMapCodecRegister<Feature> FEATURES = new DeferredMapCodecRegister<>(Registries.FEATURE_TYPE, EvolvedMekanism.MODID);

    public static final DeferredMapCodecHolder<Feature, EMResizableOreFeature> ORE = FEATURES.registerCodec("ore", () -> EMResizableOreFeature.CODEC);
}
