package fr.iglee42.evolvedmekanism.loot;

import com.mojang.serialization.MapCodec;
import fr.iglee42.evolvedmekanism.inventory.personalstorage.AbstractTieredPersonalStorageItemInventory;
import fr.iglee42.evolvedmekanism.inventory.personalstorage.ClientSideTieredPersonalStorageInventory;
import fr.iglee42.evolvedmekanism.inventory.personalstorage.TieredPersonalStorageManager;
import fr.iglee42.evolvedmekanism.items.ItemBlockTieredPersonalStorage;
import java.util.List;
import java.util.Set;
import mekanism.api.inventory.IInventorySlot;
import mekanism.common.component.containers.type.ContainerType;
import mekanism.common.item.loot.MekanismLootFunctions;
import mekanism.common.lib.transaction.TransactionHelper;
import mekanism.common.tile.TileEntityPersonalStorage;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.fml.util.thread.EffectiveSide;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/// Loot function which copies the Personal Storage inventory to the saved data and adds an inv id to the stack
public class PersonalTieredStorageContentsLootFunction implements LootItemFunction {

    public static final PersonalTieredStorageContentsLootFunction INSTANCE = new PersonalTieredStorageContentsLootFunction();
    public static final MapCodec<PersonalTieredStorageContentsLootFunction> MAP_CODEC = MapCodec.unit(INSTANCE);

    private PersonalTieredStorageContentsLootFunction() {
    }

    public static LootItemFunction.Builder builder() {
        return () -> INSTANCE;
    }

    @Override
    public MapCodec<? extends LootItemFunction> codec() {
        return MAP_CODEC;
    }

    @Override
    public ItemStack apply(ItemStack itemStack, LootContext lootContext) {
        BlockEntity blockEntity = lootContext.getOptional(LootContextParams.BLOCK_ENTITY);
        if (blockEntity instanceof TileEntityPersonalStorage personalStorage) {
            List<IInventorySlot> tileSlots = personalStorage.getInventorySlots();
            if (!ContainerType.ITEM.areContainersEmpty(tileSlots)) {
                if (!(itemStack.getItem() instanceof ItemBlockTieredPersonalStorage item)) {
                    throw new IllegalStateException("Item isn't ItemBlockTieredPersonalStorage");
                }
                AbstractTieredPersonalStorageItemInventory destInv;
                if (EffectiveSide.get().isClient()) {
                    destInv = new ClientSideTieredPersonalStorageInventory(item.getTier());
                } else {
                    destInv = TieredPersonalStorageManager.getInventoryFor(itemStack).orElseThrow(() -> new IllegalStateException("Inventory not available?!"));
                }
                // Second loot pass (lag / bounding double-harvest) must not copy the tile into a new inventory again.
                if (!destInv.isInventoryEmpty()) {
                    return itemStack;
                }
                try (Transaction transaction = TransactionHelper.openTransactionSafe()) {
                    List<IInventorySlot> containers = destInv.getContainers();
                    //Best effort at copying if for some unknown reason the list sizes don't match
                    int size = Math.min(tileSlots.size(), containers.size());
                    for (int i = 0; i < size; i++) {
                        IInventorySlot tileSlot = tileSlots.get(i);
                        if (!tileSlot.isEmpty()) {
                            containers.get(i).copyContents(tileSlot, transaction);
                        }
                    }
                    transaction.commit();
                }
            }
        }
        return itemStack;
    }

    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return MekanismLootFunctions.BLOCK_ENTITY_LOOT_CONTEXT;
    }
}
