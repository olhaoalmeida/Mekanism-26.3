package fr.iglee42.evolvedmekanism.registries;

import com.mojang.serialization.MapCodec;
import fr.iglee42.evolvedmekanism.EvolvedMekanism;
import fr.iglee42.evolvedmekanism.loot.PersonalTieredStorageContentsLootFunction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EMLootFunctions {

    public static final DeferredRegister<MapCodec<? extends LootItemFunction>> REGISTER = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, EvolvedMekanism.MODID);

    public static final DeferredHolder<MapCodec<? extends LootItemFunction>, MapCodec<PersonalTieredStorageContentsLootFunction>> TIERED_PERSONAL_STORAGE_LOOT_FUNC = REGISTER.register("tiered_personal_storage_contents", () -> PersonalTieredStorageContentsLootFunction.MAP_CODEC);
}
