package pl.sternik.mekrocketry.client;

import java.util.ArrayList;
import java.util.List;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.bar.GuiBar.IBarInfoHandler;
import mekanism.client.gui.element.bar.GuiDynamicHorizontalRateBar;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.inventory.container.tile.EmptyTileContainer;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import mekanism.common.lib.Color;
import mekanism.common.lib.Color.ColorFunction;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.text.EnergyDisplay;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.ChunkPos;
import org.jetbrains.annotations.NotNull;
import pl.sternik.mekrocketry.common.MRLang;
import pl.sternik.mekrocketry.common.oil.TileEntityOilRig;

public class GuiOilRig extends GuiMekanismTile<TileEntityOilRig, EmptyTileContainer<TileEntityOilRig>> {

    public GuiOilRig(EmptyTileContainer<TileEntityOilRig> container, Inventory inv, Component title) {
        super(container, inv, title);
        imageHeight = 104;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.getEnergyContainer(), 164, 17, 56))
              .warning(WarningType.NOT_ENOUGH_ENERGY, () -> tile.getEnergyContainer().getEnergyPerTick().greaterThan(tile.getEnergyContainer().getEnergy()));
        addRenderableWidget(new GuiEnergyTab(this, tile.getEnergyContainer(), tile::getActive));
        addRenderableWidget(new GuiFluidGauge(() -> tile.fluidTank, () -> tile.getFluidTanks(null), GaugeType.STANDARD, this, 141, 17, 18, 56));
        addRenderableWidget(new GuiInnerScreen(this, 7, 17, 132, 56, this::lines).spacing(1));
        addRenderableWidget(new GuiDynamicHorizontalRateBar(this, new IBarInfoHandler() {
            @Override
            public Component getTooltip() {
                return MRLang.RIG_RESERVOIR.translate(EnumColor.AQUA, tile.getReservoirRemaining() / 1000, tile.getReservoirCapacity() / 1000);
            }

            @Override
            public double getLevel() {
                return tile.getReservoirCapacity() <= 0 ? 0 : tile.getReservoirRemaining() / (double) tile.getReservoirCapacity();
            }
        }, 7, 80, 162, ColorFunction.scale(Color.rgbi(60, 40, 20), Color.rgbi(200, 140, 40))));
    }

    private List<Component> lines() {
        List<Component> l = new ArrayList<>();
        l.add(MRLang.STATUS.translate(status()));
        if (tile.getReservoirCapacity() <= 0) {
            l.add(MRLang.RIG_NONE.translateColored(EnumColor.RED));
        } else {
            l.add(MRLang.RIG_RESERVOIR.translate(EnumColor.AQUA, tile.getReservoirRemaining() / 1000, tile.getReservoirCapacity() / 1000));
        }
        l.add(MRLang.RIG_RATE.translate(EnumColor.AQUA, tile.getActive() ? TileEntityOilRig.RATE : 0));
        l.add(MRLang.RIG_PUMPED.translate(EnumColor.AQUA, tile.getPumpedTotal() / 1000));
        ChunkPos cp = new ChunkPos(tile.getBlockPos());
        l.add(MRLang.RIG_CHUNK.translate(EnumColor.AQUA, cp.x + ", " + cp.z));
        l.add(MRLang.USAGE.translate(EnergyDisplay.of(tile.getEnergyContainer().getEnergyPerTick())));
        return l;
    }

    private Component status() {
        if (tile.getActive()) {
            return MRLang.STATUS_ACTIVE.translateColored(EnumColor.BRIGHT_GREEN);
        } else if (tile.getReservoirCapacity() <= 0) {
            return MRLang.RIG_NO_OIL.translateColored(EnumColor.RED);
        } else if (tile.getReservoirRemaining() == 0) {
            return MRLang.RIG_DEPLETED.translateColored(EnumColor.RED);
        } else if (!MekanismUtils.canFunction(tile)) {
            return MRLang.STATUS_REDSTONE.translateColored(EnumColor.ORANGE);
        } else if (tile.fluidTank.getNeeded() < TileEntityOilRig.RATE) {
            return MRLang.STATUS_FULL.translateColored(EnumColor.ORANGE);
        }
        return MRLang.STATUS_NO_POWER.translateColored(EnumColor.RED);
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
