package pl.sternik.mekrocketry.client;

import java.util.ArrayList;
import java.util.List;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
import mekanism.client.gui.element.gauge.GuiGasGauge;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;
import pl.sternik.mekrocketry.common.MRLang;
import pl.sternik.mekrocketry.common.oil.TileEntitySeparationTower;

public class GuiSeparationTower extends GuiMekanismTile<TileEntitySeparationTower, MekanismTileContainer<TileEntitySeparationTower>> {

    public GuiSeparationTower(MekanismTileContainer<TileEntitySeparationTower> container, Inventory inv, Component title) {
        super(container, inv, title);
        inventoryLabelY = imageHeight - 94;
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.getEnergyContainer(), 164, 17, 52))
              .warning(WarningType.NOT_ENOUGH_ENERGY, () -> tile.getEnergyContainer().getEnergyPerTick().greaterThan(tile.getEnergyContainer().getEnergy()));
        addRenderableWidget(new GuiEnergyTab(this, tile.getEnergyContainer(), tile::getActive));
        addRenderableWidget(new GuiGasGauge(() -> tile.inputTank, () -> tile.getGasTanks(null), GaugeType.STANDARD, this, 7, 17, 18, 52));
        addRenderableWidget(new GuiFluidGauge(() -> tile.fuelTank, () -> tile.getFluidTanks(null), GaugeType.STANDARD, this, 121, 17, 18, 52));
        addRenderableWidget(new GuiGasGauge(() -> tile.etheneTank, () -> tile.getGasTanks(null), GaugeType.STANDARD, this, 141, 17, 18, 52));
        addRenderableWidget(new GuiProgress(tile::getActive, ProgressType.LARGE_RIGHT, this, 48, 63));
        addRenderableWidget(new GuiInnerScreen(this, 27, 17, 92, 40, this::lines).spacing(1));
    }

    private List<Component> lines() {
        List<Component> l = new ArrayList<>();
        l.add(tile.getActive() ? MRLang.TOWER_STATUS.translateColored(EnumColor.BRIGHT_GREEN) : MRLang.TOWER_IDLE.translateColored(EnumColor.GRAY));
        l.add(MRLang.TOWER_SPLIT.translateColored(EnumColor.GRAY));
        l.add(MRLang.REFINERY_RATE.translate(EnumColor.AQUA, tile.getLastRate()));
        return l;
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        drawString(guiGraphics, playerInventoryTitle, inventoryLabelX, inventoryLabelY, titleTextColor());
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
