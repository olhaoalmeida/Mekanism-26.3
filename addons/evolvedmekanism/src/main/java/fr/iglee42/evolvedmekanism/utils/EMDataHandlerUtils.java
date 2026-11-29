package fr.iglee42.evolvedmekanism.utils;

import java.util.List;

import mekanism.api.chemical.IChemicalTank;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.heat.IHeatCapacitor;
import mekanism.api.inventory.IInventorySlot;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public class EMDataHandlerUtils {

    private EMDataHandlerUtils() {
    }

    /** Local replacement for NeoForge's removed INBTSerializable (only used by the excluded mixins). */
    public interface NbtSerializable {

        CompoundTag serializeNBT(HolderLookup.Provider provider);

        void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag);
    }

    /**
     * Helper to read and load a list of handler contents from a {@link ListTag}
     */
    public static void readContents(HolderLookup.Provider provider,List<? extends NbtSerializable> contents, ListTag storedContents, String key) {
        int size = contents.size();
        for (int tagCount = 0; tagCount < storedContents.size(); tagCount++) {
            CompoundTag tagCompound = storedContents.getCompoundOrEmpty(tagCount);
            int id = tagCompound.getIntOr(key, -1);
            if (id >= 0 && id < size) {
                contents.get(id).deserializeNBT(provider,tagCompound);
            }
        }
    }

    /**
     * Helper to read and load a list of handler contents to a {@link ListTag}
     */
    public static ListTag writeContents(HolderLookup.Provider provider,List<? extends NbtSerializable> contents, String key) {
        ListTag storedContents = new ListTag();
        for (int tank = 0; tank < contents.size(); tank++) {
            CompoundTag tagCompound = contents.get(tank).serializeNBT(provider);
            if (!tagCompound.isEmpty()) {
                tagCompound.putInt(key, tank);
                storedContents.add(tagCompound);
            }
        }
        return storedContents;
    }

}