package fr.iglee42.evolvedmekanism.mixins;

import fr.iglee42.evolvedmekanism.EvolvedMekanism;
import fr.iglee42.evolvedmekanism.registries.EMBlocks;
import mekanism.api.tier.BaseTier;
import mekanism.api.tier.ITier;
import mekanism.common.block.prefab.BlockFactoryMachine;
import mekanism.common.content.blocktype.FactoryType;
import mekanism.common.item.block.MekanismBlockItem;
import mekanism.common.registration.impl.BlockRegistryObject;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.tier.FactoryTier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BiFunction;
import java.util.function.Function;

@Mixin(value = MekanismBlocks.class,remap = false)
public abstract class MekanismBlocksMixin {

    @Inject(method = "registerTieredBlock(Lmekanism/api/tier/ITier;Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/BiFunction;)Lmekanism/common/registration/impl/BlockRegistryObject;",at = @At(value = "RETURN",shift = At.Shift.BEFORE), cancellable = true)
    private static <BLOCK extends Block, ITEM extends BlockItem> void evolveddraconic$changeModid(ITier tier, String suffix, Function<BlockBehaviour.Properties, ? extends BLOCK> blockSupplier, BiFunction<BLOCK, Item.Properties, ITEM> itemCreator, CallbackInfoReturnable<BlockRegistryObject<BLOCK, ITEM>> cir){
        if (EvolvedMekanism.isEvolvedMekanismTier(tier.getBaseTier()) &&
                (!tier.getBaseTier().equals(BaseTier.CREATIVE) || !suffix.equals("_bin") && !suffix.equals("_energy_cube") && !suffix.equals("_fluid_tank") && !suffix.equals("_chemical_tank"))){
            cir.setReturnValue(EMBlocks.BLOCKS.register(tier.getBaseTier().getLowerName() + suffix, blockSupplier, itemCreator));
        }
    }

    @Inject(method = "getFactory", at = @At("HEAD"), cancellable = true)
    private static void evolvedmekanism$emFactories(FactoryTier tier, FactoryType type, CallbackInfoReturnable<BlockRegistryObject<BlockFactoryMachine.BlockFactory<?>, MekanismBlockItem>> cir) {
        // Custom factory tiers/types (alloying, and future EM machines) live in our registry, not Mekanism's (whose getFactory now throws when missing).
        // Vanilla tier + vanilla type: leave to Mekanism (avoids forcing EMBlocks.<clinit> during Mekanism's own construction).
        if (!EvolvedMekanism.isEvolvedMekanismTier(tier.getBaseTier()) && !(type == fr.iglee42.evolvedmekanism.registries.EMFactoryType.ALLOYING || type == fr.iglee42.evolvedmekanism.registries.EMFactoryType.FLUID_ALLOYING)) {
            return;
        }
        BlockRegistryObject<BlockFactoryMachine.BlockFactory<?>, MekanismBlockItem> factory = EMBlocks.getRegisteredFactory(tier, type);
        if (factory != null) {
            cir.setReturnValue(factory);
        }
    }
}
