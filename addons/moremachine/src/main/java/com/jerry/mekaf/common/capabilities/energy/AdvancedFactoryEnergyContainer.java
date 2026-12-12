package com.jerry.mekaf.common.capabilities.energy;

import com.jerry.mekaf.common.tile.factory.base.TileEntityAdvancedFactoryBase;

import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.functions.ConstantPredicates;
import mekanism.common.block.attribute.AttributeEnergy;
import mekanism.common.capabilities.energy.MachineEnergyContainer;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

public class AdvancedFactoryEnergyContainer extends MachineEnergyContainer<TileEntityAdvancedFactoryBase<?>> {

    public static AdvancedFactoryEnergyContainer input(TileEntityAdvancedFactoryBase<?> tile, @Nullable IContentsListener listener) {
        return new AdvancedFactoryEnergyContainer(tile, listener);
    }

    private AdvancedFactoryEnergyContainer(TileEntityAdvancedFactoryBase<?> tile, @Nullable IContentsListener listener) {
        super(tile, (base, t) -> base + Math.toIntExact(t.getRecipeEnergyRequired()), listener);
    }
}
