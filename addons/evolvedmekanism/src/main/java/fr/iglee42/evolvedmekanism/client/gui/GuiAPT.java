package fr.iglee42.evolvedmekanism.client.gui;

import mekanism.client.gui.IGuiWrapper;
import fr.iglee42.evolvedmekanism.client.bars.GuiCustomDynamicHorizontalRateBar;
import fr.iglee42.evolvedmekanism.config.EMConfig;
import fr.iglee42.evolvedmekanism.multiblock.apt.APTMultiblockData;
import fr.iglee42.evolvedmekanism.multiblock.apt.TileEntityAPTCasing;
import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.bar.GuiBar.IBarInfoHandler;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.gauge.GuiEnergyGauge;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.util.text.EnergyDisplay;
import mekanism.common.util.text.TextUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class GuiAPT extends GuiMekanismTile<TileEntityAPTCasing, MekanismTileContainer<TileEntityAPTCasing>> {

    public GuiAPT(MekanismTileContainer<TileEntityAPTCasing> container, Inventory inv, Component title) {
        super(container, inv, title, DEFAULT_IMAGE_WIDTH, DEFAULT_IMAGE_HEIGHT + 16);
        dynamicSlots = true;
        inventoryLabelY = imageHeight - 92;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiEnergyTab(this, _ ->{
            long using = tile.getMultiblock().progress > 0 ? EMConfig.general.aptEnergyConsumption.getOrDefault() : 0;
            return List.of(MekanismLang.USING.translate(energyDisplayOf(using)));
        }));
        addRenderableWidget(new GuiChemicalGauge(() -> tile.getMultiblock().inputTank, () -> tile.getMultiblock().getChemicalTanks(), GaugeType.STANDARD, this, 7, 17));
        addRenderableWidget(new GuiCustomDynamicHorizontalRateBar(this, new IBarInfoHandler() {
            @Override
            public Component getTooltip(IGuiWrapper gui) {
                return MekanismLang.PROGRESS.translate(TextUtils.getPercent(Math.max(0, tile.getMultiblock().getScaledProgress())));
            }

            @Override
            public double getLevel() {
                return Math.max(0.0D, tile.getMultiblock().getScaledProgress());
            }
        }, 7, 79, 160, progress->tile.getMultiblock().getColor()));

        addRenderableWidget(new GuiEnergyGauge(tile.getMultiblock().energyContainer, GaugeType.STANDARD, this, 151, 17));
        addRenderableWidget(new GuiInnerScreen(this, 47, 17, 82, 60, () -> {
            List<Component> list = new ArrayList<>();
            APTMultiblockData multiblock = tile.getMultiblock();
            boolean active = multiblock.progress > 0;
            list.add(MekanismLang.STATUS.translate(active ? MekanismLang.ACTIVE : MekanismLang.IDLE));
            if (active) {
                list.add(MekanismLang.USING.translate(energyDisplayOf(EMConfig.general.aptEnergyConsumption.getOrDefault())));
            }
            return list;
        })/* TODO(26.3 port): .recipeViewerCategories(EMRecipeViewersTypes.APT) once recipeviewers is ported */);

    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        renderTitleText(guiGraphics);
        renderInventoryText(guiGraphics);
        super.drawForegroundText(guiGraphics, mouseX, mouseY, partialTicks);
    }
}
