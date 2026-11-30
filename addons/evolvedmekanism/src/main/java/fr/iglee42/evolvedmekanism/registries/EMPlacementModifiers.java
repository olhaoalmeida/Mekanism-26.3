package fr.iglee42.evolvedmekanism.registries;

import fr.iglee42.evolvedmekanism.EvolvedMekanism;
import fr.iglee42.evolvedmekanism.world.EMDisableableFeaturePlacement;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;

public class EMPlacementModifiers {

    private EMPlacementModifiers() {
    }

    public static final DeferredMapCodecRegister<PlacementModifier> PLACEMENT_MODIFIERS = new DeferredMapCodecRegister<>(Registries.PLACEMENT_MODIFIER_TYPE, EvolvedMekanism.MODID);

    public static final DeferredMapCodecHolder<PlacementModifier, EMDisableableFeaturePlacement> DISABLEABLE = PLACEMENT_MODIFIERS.registerCodec("disableable", () -> EMDisableableFeaturePlacement.CODEC);
}