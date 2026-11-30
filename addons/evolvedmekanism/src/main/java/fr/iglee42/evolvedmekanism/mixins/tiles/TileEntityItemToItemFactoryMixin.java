package fr.iglee42.evolvedmekanism.mixins.tiles;

import fr.iglee42.evolvedmekanism.EvolvedMekanism;
import java.util.List;
import java.util.Set;
import mekanism.api.IContentsListener;
import mekanism.api.inventory.IInventorySlot;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.book.MekanismBookCategory;
import mekanism.api.recipes.cache.CachedRecipe.OperationTracker.RecipeError;
import mekanism.api.recipes.inputs.IInputHandler;
import mekanism.api.recipes.inputs.InputHelper;
import mekanism.api.recipes.outputs.IOutputHandler;
import mekanism.api.recipes.outputs.OutputHelper;
import mekanism.common.capabilities.holder.container.MekContainerHelper;
import mekanism.common.inventory.slot.FactoryInputInventorySlot;
import mekanism.common.inventory.slot.OutputInventorySlot;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import mekanism.common.recipe.lookup.IRecipeLookupHandler.RecipeContainers;
import mekanism.common.recipe.lookup.monitor.FactoryRecipeCacheLookupMonitor;
import mekanism.common.tile.factory.TileEntityFactory;
import mekanism.common.tile.factory.TileEntityItemToItemFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileEntityItemToItemFactory.class, remap = false)
public abstract class TileEntityItemToItemFactoryMixin<BOOK_CATEGORY extends MekanismBookCategory, BOOK_INFO extends Recipe.BookInfo<BOOK_CATEGORY>,
      RECIPE extends MekanismRecipe<?, BOOK_CATEGORY, BOOK_INFO>> extends TileEntityFactory<RECIPE> {

    @Shadow @Final protected IInputHandler<Item, ItemStack>[] inputHandlers;
    @Shadow @Final protected IOutputHandler<ItemStackTemplate>[] outputHandlers;
    @Shadow @Final protected RecipeContainers[] recipeContainers;

    protected TileEntityItemToItemFactoryMixin(Holder<Block> blockProvider, BlockPos pos, BlockState state, List<RecipeError> errorTypes, Set<RecipeError> globalErrorTypes) {
        super(blockProvider, pos, state, errorTypes, globalErrorTypes);
    }

    @Inject(method = "addSlots", at = @At("HEAD"), cancellable = true)
    private void evolvedmekanism$moveSlot(MekContainerHelper<IInventorySlot> builder, IContentsListener listener, IContentsListener updateSortingListener, CallbackInfo ci) {
        if (EvolvedMekanism.isEvolvedMekanismTier(tier.getBaseTier())) {
            //Note: the arrays (inputHandlers, outputHandlers, processInfoSlots...) are already sized by tier.processes by the constructors
            int baseX = 9;
            int baseXMult = 19;
            for (int i = 0; i < tier.processes; i++) {
                int xPos = baseX + (i * baseXMult);
                FactoryRecipeCacheLookupMonitor<RECIPE> lookupMonitor = recipeCacheLookupMonitors[i];
                IContentsListener updateSortingAndUnpause = () -> {
                    updateSortingListener.onContentsChanged();
                    lookupMonitor.unpause();
                };
                OutputInventorySlot outputSlot = OutputInventorySlot.at(updateSortingAndUnpause, xPos, 57)
                      .setOnTakeCheck(lookupMonitor);
                FactoryInputInventorySlot inputSlot = FactoryInputInventorySlot.create(this, i, outputSlot, recipeCacheLookupMonitors[i], xPos, 13);
                int index = i;
                builder.addContainer(inputSlot).tracksWarnings(slot -> slot.warning(WarningType.NO_MATCHING_RECIPE, getWarningCheck(RecipeError.NOT_ENOUGH_INPUT, index)));
                builder.addContainer(outputSlot).tracksWarnings(slot -> slot.warning(WarningType.NO_SPACE_IN_OUTPUT, getWarningCheck(RecipeError.NOT_ENOUGH_OUTPUT_SPACE, index)));
                inputHandlers[i] = InputHelper.getInputHandler(inputSlot, RecipeError.NOT_ENOUGH_INPUT);
                outputHandlers[i] = OutputHelper.getOutputHandler(outputSlot, RecipeError.NOT_ENOUGH_OUTPUT_SPACE);
                recipeContainers[i] = new RecipeContainers(inputSlot, outputSlot);
                processInfoSlots[i] = new ProcessInfo(i, inputSlot, outputSlot, null);
            }
            ci.cancel();
        }
    }
}
