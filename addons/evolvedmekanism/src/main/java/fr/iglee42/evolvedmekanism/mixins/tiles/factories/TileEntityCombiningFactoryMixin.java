package fr.iglee42.evolvedmekanism.mixins.tiles.factories;

import fr.iglee42.evolvedmekanism.EvolvedMekanism;
import fr.iglee42.evolvedmekanism.tiers.EMFactoryTier;
import java.util.List;
import java.util.Set;
import mekanism.api.IContentsListener;
import mekanism.api.inventory.IInventorySlot;
import mekanism.api.recipes.CombinerRecipe;
import mekanism.api.recipes.book.CombiningBookCategory;
import mekanism.api.recipes.book.CombiningBookCategory.CombiningBookInfo;
import mekanism.api.recipes.cache.CachedRecipe.OperationTracker.RecipeError;
import mekanism.common.capabilities.holder.container.MekContainerHelper;
import mekanism.common.inventory.container.slot.ContainerSlotType;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.tile.factory.TileEntityCombiningFactory;
import mekanism.common.tile.factory.TileEntityItemToItemFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileEntityCombiningFactory.class, remap = false)
public abstract class TileEntityCombiningFactoryMixin extends TileEntityItemToItemFactory<CombiningBookCategory, CombiningBookInfo, CombinerRecipe> {

    @Shadow InputInventorySlot extraSlot;

    protected TileEntityCombiningFactoryMixin(Holder<Block> blockProvider, BlockPos pos, BlockState state, List<RecipeError> errorTypes, Set<RecipeError> globalErrorTypes) {
        super(blockProvider, pos, state, errorTypes, globalErrorTypes);
    }

    @Inject(method = "addSlots", at = @At(value = "INVOKE", target = "Lmekanism/common/tile/factory/TileEntityItemToItemFactory;addSlots(Lmekanism/common/capabilities/holder/container/MekContainerHelper;Lmekanism/api/IContentsListener;Lmekanism/api/IContentsListener;)V", shift = At.Shift.AFTER), cancellable = true)
    private void evolvedmekanism$moveSlot(MekContainerHelper<IInventorySlot> builder, IContentsListener listener, IContentsListener updateSortingListener, CallbackInfo ci) {
        TileEntityCombiningFactory be = (TileEntityCombiningFactory) ((Object) this);
        if (EvolvedMekanism.isEvolvedMekanismTier(be.tier.getBaseTier())) {
            int imageWidth = 176 + (38 * (be.tier.ordinal() - EMFactoryTier.OVERCLOCKED.ordinal() + 1)) + 9;
            int inventorySize = 9 * 20;
            int endInventory = (imageWidth / 2 + inventorySize / 2) - 10;
            builder.addContainer(extraSlot = InputInventorySlot.at(be::containsRecipeB, markAllMonitorsChanged(listener), endInventory + 4, 143));
            extraSlot.setSlotType(ContainerSlotType.EXTRA);
            ci.cancel();
        }
    }
}
