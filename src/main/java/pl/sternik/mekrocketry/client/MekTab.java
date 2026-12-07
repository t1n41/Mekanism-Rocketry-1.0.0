package pl.sternik.mekrocketry.client;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** A side tab drawn like the Mekanism machine GUI tabs. */
public class MekTab extends AbstractWidget {

    private static final ResourceLocation BASE = new ResourceLocation("mekanism", "gui/base.png");
    private static final ResourceLocation INSET = new ResourceLocation("mekanism", "gui/slot/normal.png");

    private final Supplier<ResourceLocation> icon;
    private final boolean fullTexture;
    private final float[] tint;
    private final Runnable action;
    private final Supplier<Component> tooltip;

    public MekTab(int x, int y, Supplier<ResourceLocation> icon, boolean fullTexture, float[] tint, Runnable action, Supplier<Component> tooltip) {
        super(x, y, 26, 26, Component.empty());
        this.icon = icon;
        this.fullTexture = fullTexture;
        this.tint = tint;
        this.action = action;
        this.tooltip = tooltip;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
        if (fullTexture) {
            g.blit(icon.get(), getX(), getY(), 0, 0, 26, 26, 26, 26);
        } else {
            if (tint != null) {
                RenderSystem.setShaderColor(tint[0], tint[1], tint[2], 1F);
            }
            g.blitNineSliced(BASE, getX(), getY(), 26, 26, 4, 4, 256, 256, 0, 0);
            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
            g.blit(INSET, getX() + 4, getY() + 4, 0, 0, 18, 18, 18, 18);
            g.blit(icon.get(), getX() + 4, getY() + 4, 0, 0, 18, 18, 18, 18);
        }
        if (isHovered()) {
            g.fill(getX() + 5, getY() + 5, getX() + 21, getY() + 21, 0x40FFFFFF);
        }
        Component t = tooltip.get();
        setTooltip(t == null ? null : Tooltip.create(t));
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (action != null) {
            action.run();
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
    }
}
