package fr.iglee42.evolvedmekanism.mixins;

import mekanism.common.util.InventoryUtils;
import mekanism.common.util.InventoryUtils.ItemDropper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/// Mekanism splits oversized stacks into max-size item entities. Creative (and other EM)
/// transporters can hold millions of items in one stack, which freezes the world on break.
/// Keep the oversized stack as a single entity instead.
///
/// In Mekanism 10.8 the drop of a transporter's stacks is queued in the private `DroppedItems` journal of the transporter and
/// executed when the root transaction commits, so we redirect the call to [InventoryUtils#dropStack] done there.
@Mixin(targets = "mekanism.common.content.network.transmitter.LogisticalTransporterBase$DroppedItems", remap = false)
public class TransporterUtilsMixin {

    @Redirect(method = "onRootCommit", at = @At(value = "INVOKE", target = "Lmekanism/common/util/InventoryUtils;dropStack(Lnet/minecraft/world/level/Level;Ljava/lang/Object;Lnet/minecraft/core/Direction;Lnet/neoforged/neoforge/transfer/item/ItemResource;JLmekanism/common/util/InventoryUtils$ItemDropper;)V"))
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void evolvedmekanism$dropOversizedAsOne(Level level, Object pos, @Nullable Direction side, ItemResource itemType, long amount, ItemDropper dropper) {
        if (!itemType.isEmpty() && amount > itemType.getMaxStackSize() && amount <= Integer.MAX_VALUE && pos instanceof BlockPos blockPos) {
            Block.popResource(level, blockPos, itemType.toStack((int) amount));
            return;
        }
        InventoryUtils.dropStack(level, pos, side, itemType, amount, dropper);
    }
}
