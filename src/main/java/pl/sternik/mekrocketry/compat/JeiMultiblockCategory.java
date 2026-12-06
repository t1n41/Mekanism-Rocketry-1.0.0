package pl.sternik.mekrocketry.compat;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

/** Podglad budowy multibloku w JEI (jak Just Enough Immersive Multiblocks): obracany model 3D, warstwy po kolei, lista blokow. */
public class JeiMultiblockCategory implements IRecipeCategory<JeiMultiblockCategory.Structure> {

    public interface BlockAt {
        BlockState get(int x, int y, int z);
    }

    public record Structure(Component name, int minX, int maxX, int height, int depth, BlockAt blocks, List<ItemStack> materials, ItemStack tool, String hint) {
    }

    private static final int W = 160, H = 150;
    private final RecipeType<Structure> type;
    private final IDrawable background, icon, slot;

    public JeiMultiblockCategory(IGuiHelper gui, RecipeType<Structure> type, ItemStack icon) {
        this.type = type;
        this.background = gui.createBlankDrawable(W, H);
        this.icon = gui.createDrawableItemStack(icon);
        this.slot = gui.getSlotDrawable();
    }

    @Override
    public RecipeType<Structure> getRecipeType() {
        return type;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Multiblock");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Structure s, IFocusGroup focuses) {
        int x = 1;
        for (ItemStack st : s.materials()) {
            builder.addSlot(RecipeIngredientRole.INPUT, x + 1, H - 19).setBackground(slot, -1, -1).addIngredient(VanillaTypes.ITEM_STACK, st);
            x += 20;
        }
        builder.addSlot(RecipeIngredientRole.CATALYST, W - 18, H - 19).setBackground(slot, -1, -1).addIngredient(VanillaTypes.ITEM_STACK, s.tool());
    }

    @Override
    public void draw(Structure s, IRecipeSlotsView view, GuiGraphics g, double mouseX, double mouseY) {
        var mc = Minecraft.getInstance();
        long t = Util.getMillis();
        // co 1.5 s kolejna warstwa, potem caly model
        int phase = (int) ((t / 1500) % (s.height() + 2));
        int layer = phase >= s.height() ? -1 : phase;
        String label = layer < 0 ? "Complete" : "Layer " + (layer + 1) + " / " + s.height();
        g.drawString(mc.font, s.name(), 2, 2, 0x404040, false);
        g.drawString(mc.font, label, 2, 12, 0x707070, false);
        g.drawString(mc.font, s.hint(), 2, H - 30, 0x606060, false);

        int sx = s.maxX() - s.minX() + 1;
        int wide = Math.max(sx, s.depth());
        float scale = Math.min(92f / (s.height() * 0.87f + wide * 0.5f), 120f / (wide * 1.42f));
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(W / 2f, 24 + (H - 58) / 2f, 100);
        pose.scale(scale, -scale, scale);
        pose.mulPose(Axis.XP.rotationDegrees(-30));
        pose.mulPose(Axis.YP.rotationDegrees((t / 40f) % 360));
        pose.translate(-(s.minX() + sx / 2f), -s.height() / 2f, -s.depth() / 2f);
        Lighting.setupFor3DItems();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        var br = mc.getBlockRenderer();
        for (int y = 0; y < s.height(); y++) {
            if (layer >= 0 && y > layer) {
                continue;
            }
            for (int x = s.minX(); x <= s.maxX(); x++) {
                for (int z = 0; z < s.depth(); z++) {
                    BlockState st = s.blocks().get(x, y, z);
                    if (st == null || st.isAir()) {
                        continue;
                    }
                    pose.pushPose();
                    pose.translate(x, y, z);
                    br.renderSingleBlock(st, pose, buf, 0xF000F0, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
                    pose.popPose();
                }
            }
        }
        buf.endBatch();
        pose.popPose();
    }

    public static List<ItemStack> list(ItemStack... stacks) {
        return new ArrayList<>(List.of(stacks));
    }
}
