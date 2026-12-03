package fr.iglee42.evolvedmekanism.items;

import fr.iglee42.evolvedmekanism.EvolvedMekanismLang;
import fr.iglee42.evolvedmekanism.registries.EMDataComponents;
import mekanism.api.radiation.capability.IRadiationShielding;
import mekanism.api.text.EnumColor;
import mekanism.client.key.MekKeyHandler;
import mekanism.client.key.MekanismKeyHandler;
import mekanism.common.MekanismLang;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.capabilities.ICapabilityAware;
import mekanism.common.item.interfaces.IModeItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ItemPortableHazmatSuit extends Item implements ICapabilityAware, IModeItem {

    private static final IRadiationShielding ACTIVE_SHIELDING = () -> 1D;
    private static final IRadiationShielding INACTIVE_SHIELDING = () -> 0D;

    public ItemPortableHazmatSuit(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    public static boolean isActive(ItemStack stack) {
        return EMDataComponents.isActive(stack);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context, @NotNull net.minecraft.world.item.component.TooltipDisplay display, @NotNull java.util.function.Consumer<Component> tooltip, @NotNull TooltipFlag flag) {
        if (MekKeyHandler.isKeyPressed(MekanismKeyHandler.descriptionKey)) {
            tooltip.accept(EvolvedMekanismLang.PORTABLE_HAZMAT_SUIT_TOOLTIP.translate());
        } else {
            tooltip.accept(MekanismLang.HOLD_FOR_DESCRIPTION.translateColored(EnumColor.GRAY, EnumColor.AQUA, MekanismKeyHandler.descriptionKey.getTranslatedKeyMessage()));
        }
        tooltip.accept((isActive(stack) ? EvolvedMekanismLang.CURIO_ENABLED : EvolvedMekanismLang.CURIO_DISABLED)
                .translateColored(isActive(stack) ? EnumColor.BRIGHT_GREEN : EnumColor.DARK_RED));
        super.appendHoverText(stack, context, display, tooltip, flag);

    }

    @Override
    public void attachCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.RADIATION_SHIELDING, (stack, ctx) -> isActive(stack) ? ACTIVE_SHIELDING : INACTIVE_SHIELDING, this);
    }

    @Override
    public void changeMode(@NotNull Player player, @NotNull net.neoforged.neoforge.transfer.access.ItemAccess itemAccess, int shift, DisplayChange displayChange, @NotNull net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
        var resource = itemAccess.getResource();
        Boolean current = resource.get(EMDataComponents.CURIO_ACTIVE.get());
        boolean enabled = !(current == null || current);
        if (mekanism.common.util.ItemAccessUtils.exchange(itemAccess, resource.with(EMDataComponents.CURIO_ACTIVE.get(), enabled), transaction)) {
            displayChange.sendMessage(player, enabled, on -> on ? EvolvedMekanismLang.CURIO_ENABLED.translate() : EvolvedMekanismLang.CURIO_DISABLED.translate());
        }
    }
}
