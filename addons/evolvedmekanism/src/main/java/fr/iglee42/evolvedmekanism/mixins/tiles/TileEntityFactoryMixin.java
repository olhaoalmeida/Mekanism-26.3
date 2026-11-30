package fr.iglee42.evolvedmekanism.mixins.tiles;

import fr.iglee42.evolvedmekanism.interfaces.IGetEnergySlot;
import fr.iglee42.evolvedmekanism.tiers.EMFactoryTier;
import mekanism.api.IContentsListener;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.api.inventory.IInventorySlot;
import mekanism.common.capabilities.holder.container.IContainerHolder;
import mekanism.common.capabilities.holder.container.MekContainerHelper;
import mekanism.common.inventory.slot.EnergyInventorySlot;
import mekanism.common.tier.FactoryTier;
import mekanism.common.tile.factory.TileEntityFactory;
import mekanism.common.tile.factory.TileEntitySawingFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(value = TileEntityFactory.class,remap = false)
public class TileEntityFactoryMixin implements IGetEnergySlot {

    @Shadow public FactoryTier tier;

    @Shadow EnergyInventorySlot energySlot;

    @Shadow protected MachineEnergyContainer<TileEntityFactory<?>> energyContainer;

    @Inject(method = "getInitialInventory", at= @At(value = "INVOKE", target = "Lmekanism/common/capabilities/holder/container/MekContainerHelper;addContainer(Ljava/lang/Object;)Ljava/lang/Object;"),locals = LocalCapture.CAPTURE_FAILSOFT, cancellable = true)
    private void evolvedmekanism$changeEnergyPos(IContentsListener listener, CallbackInfoReturnable<IContainerHolder<IInventorySlot>> cir, MekContainerHelper<IInventorySlot> builder){
        if (tier.ordinal() >= EMFactoryTier.OVERCLOCKED.ordinal()){
            TileEntityFactory<?> be = (TileEntityFactory<?>) ((Object)this);
            int imageWidth = 176 +(38 *( be.tier.ordinal() - EMFactoryTier.OVERCLOCKED.ordinal() + 1)) + 9;
            int inventorySize = 9 * 20;
            int startInventory = 8 + (imageWidth / 2 - inventorySize / 2);
            builder.addContainer(energySlot = EnergyInventorySlot.fillOrConvert(energyContainer, be::getLevel, listener, startInventory - 22, be instanceof TileEntitySawingFactory ? 163 :143));
            cir.setReturnValue(builder.build());
        }
    }

    @Override
    public EnergyInventorySlot getEnergySlot() {
        return energySlot;
    }
}
