package fr.iglee42.evolvedmekanism.registries;

import com.mojang.serialization.MapCodec;
import fr.iglee42.evolvedmekanism.EvolvedMekanism;
import fr.iglee42.evolvedmekanism.world.EMConfigurableConstantInt;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.IntProvider;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EMIntProviderTypes {

    private EMIntProviderTypes() {
    }

    public static final DeferredRegister<MapCodec<? extends IntProvider>> INT_PROVIDER_TYPES = DeferredRegister.create(Registries.INT_PROVIDER_TYPE, EvolvedMekanism.MODID);

    public static final DeferredHolder<MapCodec<? extends IntProvider>, MapCodec<EMConfigurableConstantInt>> CONFIGURABLE_CONSTANT = INT_PROVIDER_TYPES.register("configurable_constant", () -> EMConfigurableConstantInt.CODEC);
}
