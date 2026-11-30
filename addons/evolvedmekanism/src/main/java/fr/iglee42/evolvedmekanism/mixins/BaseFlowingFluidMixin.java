package fr.iglee42.evolvedmekanism.mixins;

import fr.iglee42.evolvedmekanism.registries.MoltenFluidType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mekanism builds flowing fluids with water's tick rate. Lava waits longer and spreads less far.
 */
@Mixin(value = BaseFlowingFluid.class, remap = false)
public class BaseFlowingFluidMixin {

    @Inject(method = "getTickDelay", at = @At("RETURN"), cancellable = true)
    private void evolvedmekanism$lavaTickDelay(LevelReader level, CallbackInfoReturnable<Integer> cir) {
        if (this.evolvedmekanism$isMolten()) {
            cir.setReturnValue(evolvedmekanism$isUltraWarm(level) ? 10 : 30);
        }
    }

    @Inject(method = "getSlopeFindDistance", at = @At("RETURN"), cancellable = true)
    private void evolvedmekanism$lavaSlope(LevelReader level, CallbackInfoReturnable<Integer> cir) {
        if (this.evolvedmekanism$isMolten()) {
            cir.setReturnValue(evolvedmekanism$isUltraWarm(level) ? 4 : 2);
        }
    }

    @Inject(method = "getDropOff", at = @At("RETURN"), cancellable = true)
    private void evolvedmekanism$lavaDropOff(LevelReader level, CallbackInfoReturnable<Integer> cir) {
        if (this.evolvedmekanism$isMolten()) {
            cir.setReturnValue(evolvedmekanism$isUltraWarm(level) ? 1 : 2);
        }
    }

    @Unique
    private static boolean evolvedmekanism$isUltraWarm(LevelReader level) {
        //DimensionType#ultraWarm was removed in 26.x, only the nether is ultra warm in vanilla
        return level instanceof Level l && l.dimension() == Level.NETHER;
    }

    private boolean evolvedmekanism$isMolten() {
        return ((BaseFlowingFluid) (Object) this).getFluidType() instanceof MoltenFluidType;
    }
}
