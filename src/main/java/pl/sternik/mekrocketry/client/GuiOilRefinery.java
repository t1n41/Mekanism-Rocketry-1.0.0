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
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.text.EnergyDisplay;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;
import pl.sternik.mekrocketry.common.MRLang;
import pl.sternik.mekrocketry.common.oil.TileEntityOilRefinery;
import pl.sternik.mekrocketry.common.oil.TileEntityOilRefinery.Mode;

public class GuiOilRefinery extends GuiMekanismTile<TileEntityOilRefinery, MekanismTileContainer<TileEntityOilRefinery>> {

    public GuiOilRefinery(MekanismTileContainer<TileEntityOilRefinery> container, Inventory inv, Component title) {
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
        addRenderableWidget(new GuiGasGauge(() -> tile.gasTank, () -> tile.getGasTanks(null), GaugeType.STANDARD, this, 7, 17, 18, 52));
        addRenderableWidget(new GuiFluidGauge(() -> tile.fluidTank, () -> tile.getFluidTanks(null), GaugeType.STANDARD, this, 141, 17, 18, 52));
        addRenderableWidget(new GuiProgress(tile::getActive, ProgressType.RIGHT, this, 29, 63));
        addRenderableWidget(new GuiGasGauge(() -> tile.blendTank, () -> tile.getGasTanks(null), GaugeType.STANDARD, this, 121, 17, 18, 52));
        addRenderableWidget(new GuiProgress(tile::getActive, ProgressType.RIGHT, this, 86, 63));
        addRenderableWidget(new GuiInnerScreen(this, 27, 17, 92, 40, this::lines).spacing(1));
    }

    private List<Component> lines() {
        List<Component> l = new ArrayList<>();
        Mode mode = tile.getMode();
        if (mode == null) {
            l.add(MRLang.REFINERY_MODE_NONE.translateColored(EnumColor.GRAY));
        } else {
            l.add(MRLang.REFINERY_MODE.translate(mode == Mode.FUEL ? EnumColor.ORANGE : EnumColor.AQUA,
                  mode == Mode.FUEL ? pl.sternik.mekrocketry.common.MRGases.FUEL_BLEND.get().getTextComponent() : Component.translatable("fluid_type.ad_astra.cryo_fuel")));
            l.add(MRLang.REFINERY_NEEDS.translate(mode.additiveStack().getHoverName()));
        }
        l.add(MRLang.REFINERY_ADDITIVE.translate(EnumColor.AQUA, tile.getAdditiveBuffer()));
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
