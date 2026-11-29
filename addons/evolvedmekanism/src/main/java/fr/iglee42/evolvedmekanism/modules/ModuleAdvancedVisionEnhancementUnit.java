package fr.iglee42.evolvedmekanism.modules;

import java.util.function.Consumer;

import fr.iglee42.evolvedmekanism.EvolvedMekanism;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IHUDElement;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import mekanism.api.gear.IClientModuleHelper;
import mekanism.common.MekanismLang;
import mekanism.common.config.MekanismConfig;
import mekanism.common.lib.Color;
import mekanism.common.Mekanism;
import net.minecraft.core.TypedInstance;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

public record ModuleAdvancedVisionEnhancementUnit(boolean fogEnabled, Color fogColor) implements ICustomModule<ModuleAdvancedVisionEnhancementUnit> {

    private static final Identifier icon = Mekanism.rl("hud/vision_enhancement_unit");

    public static final Identifier FOG = EvolvedMekanism.rl("fog");
    public static final Identifier FOG_COLOR = EvolvedMekanism.rl("fog_color");

    public ModuleAdvancedVisionEnhancementUnit(IModule<ModuleAdvancedVisionEnhancementUnit> module) {
        this(module.getBooleanConfigOrFalse(FOG), Color.rgb(module.<Integer>getConfigOrThrow(FOG_COLOR).get()));
    }

    @Override
    public void tickServer(IModule<ModuleAdvancedVisionEnhancementUnit> module, ItemAccess itemAccess, Player player, TransactionContext transaction) {
        module.useAllEnergy(player, itemAccess, MekanismConfig.gear.mekaSuitEnergyUsageVisionEnhancement.get(), transaction);
    }

    @Override
    public <ITEM extends TypedInstance<Item> & DataComponentGetter> void addHUDElements(IModule<ModuleAdvancedVisionEnhancementUnit> module, IModuleContainer moduleContainer,
          ITEM instance, Player player, Consumer<IHUDElement> hudElementAdder) {
        hudElementAdder.accept(IClientModuleHelper.INSTANCE.hudElementEnabled(icon, module.isEnabled()));
    }

    @Override
    public boolean canChangeModeWhenDisabled(IModule<ModuleAdvancedVisionEnhancementUnit> module) {
        return true;
    }

    @Override
    public void changeMode(IModule<ModuleAdvancedVisionEnhancementUnit> module, Player player, ItemAccess itemAccess, int shift,
          boolean displayChangeMessage, @Nullable TransactionContext transaction) {
        module.toggleEnabled(itemAccess, player, MekanismLang.MODULE_VISION_ENHANCEMENT.translate(), transaction);
    }
}
