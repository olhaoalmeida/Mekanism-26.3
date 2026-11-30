package fr.iglee42.evolvedmekanism.mixins.tiles;

import fr.iglee42.evolvedmekanism.interfaces.EMUpgradeIds;
import fr.iglee42.evolvedmekanism.registries.EMUpgrades;
import mekanism.api.IEvaporationSolar;
import mekanism.api.math.MathUtils;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.generators.common.tile.TileEntitySolarGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TileEntitySolarGenerator.class,remap = false)
public abstract class TileEntitySolarGeneratorMixin extends TileEntityMekanism implements IEvaporationSolar {

    public TileEntitySolarGeneratorMixin(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
    }

    @Inject(method = "getConfiguredMax",at = @At("RETURN"),cancellable = true)
    private void evolvedmekanism$upgrade(CallbackInfoReturnable<Integer> cir){
        int modifier = 1 + EMUpgradeIds.getUpgrades(this, EMUpgrades.SOLAR_UPGRADE);
        cir.setReturnValue(MathUtils.clampToInt((long) cir.getReturnValue() * modifier));
    }

}
