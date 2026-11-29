package fr.iglee42.evolvedmekanism.utils;

import java.util.ArrayList;
import java.util.List;

import mekanism.api.RelativeSide;
import mekanism.api.fluid.IFluidTank;
import mekanism.common.capabilities.holder.container.IContainerHolder;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.slot.ISlotInfo;
import mekanism.common.tile.interfaces.ISideConfiguration;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;

/**
 * Every face except a pure output face can insert. The fluid lands in the input tank whose recipe accepts it.
 */
public class RoutedFluidTankHolder implements IContainerHolder<IFluidTank> {

    private final ISideConfiguration tile;
    private final List<IFluidTank> tanks = new ArrayList<>();
    private final List<IFluidTank> inputTanks = new ArrayList<>();
    private final List<IFluidTank> outputTanks = new ArrayList<>();

    public RoutedFluidTankHolder(ISideConfiguration tile) {
        this.tile = tile;
    }

    public void addInput(IFluidTank tank) {
        tanks.add(tank);
        inputTanks.add(tank);
    }

    public void addOutput(IFluidTank tank) {
        tanks.add(tank);
        outputTanks.add(tank);
    }

    @Override
    public List<IFluidTank> getContainers(@Nullable Direction side) {
        if (side == null || !isOutputOnly(side)) {
            return side == null ? tanks : inputTanks;
        }
        return outputTanks;
    }

    @Override
    public boolean canInsert(@Nullable Direction side) {
        return side != null && !isOutputOnly(side);
    }

    @Override
    public boolean canExtract(@Nullable Direction side) {
        return side != null && isOutputOnly(side);
    }

    private boolean isOutputOnly(Direction side) {
        ConfigInfo info = tile.getConfig().getConfig(TransmissionType.FLUID);
        if (info == null) {
            return false;
        }
        ISlotInfo slot = info.getSlotInfo(RelativeSide.fromDirections(tile.getDirection(), side));
        return slot != null && slot.canOutput() && !slot.canInput();
    }
}
