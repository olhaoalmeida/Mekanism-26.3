package fr.iglee42.evolvedmekanism.mixins.tiles;

import java.util.List;
import mekanism.api.SerializationConstants;
import mekanism.api.inventory.IInventorySlot;
import mekanism.common.component.containers.type.IContainerType;
import mekanism.common.component.containers.type.ItemContainerType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueInput.ValueInputList;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueOutput.ValueOutputList;
import org.spongepowered.asm.mixin.Mixin;

/// Mekanism 10.8 serializes the container index of list based containers as a byte (see IListContainerType). Evolved Mekanism has storages with more than 127 slots,
/// so for item containers we override the default methods to use an int instead (reading stays compatible with data that was saved as a byte).
@Mixin(value = ItemContainerType.class, remap = false)
public class ContainerTypeMixin {

    public void saveTo(ValueOutput output, List<? extends IInventorySlot> containers) {
        if (containers.isEmpty()) {
            return;
        }
        String containerTag = ((IContainerType<?, ?>) (Object) this).getTag();
        ValueOutputList storedContainers = output.childrenList(containerTag);
        for (int container = 0, size = containers.size(); container < size; container++) {
            ValueOutput storedContainer = storedContainers.addChild();
            containers.get(container).serialize(storedContainer);
            if (!storedContainer.isEmpty()) {
                storedContainer.putInt(SerializationConstants.CONTAINER, container);
            } else {
                storedContainers.discardLast();
            }
        }
        if (storedContainers.isEmpty()) {
            output.discard(containerTag);
        }
    }

    public void readFrom(ValueInput input, List<? extends IInventorySlot> containers) {
        ValueInputList storedContents = input.childrenListOrEmpty(((IContainerType<?, ?>) (Object) this).getTag());
        int size = containers.size();
        for (ValueInput storedContent : storedContents) {
            int id = storedContent.getIntOr(SerializationConstants.CONTAINER, -1);
            if (id >= 0 && id < size) {
                containers.get(id).deserialize(storedContent);
            }
        }
    }
}
