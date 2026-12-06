package pl.sternik.mekrocketry.compat;

import java.util.List;
import mekanism.api.chemical.gas.GasStack;
import mekanism.client.jei.MekanismJEI;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/** Kategoria JEI dla multibloku: wejscia (gaz / przedmiot) -> wyjscia (gaz / plyn). */
public class JeiMachineCategory implements IRecipeCategory<JeiMachineCategory.Entry> {

    public record Entry(List<Object> inputs, List<Object> outputs, String note) {
    }

    private final RecipeType<Entry> type;
    private final Component title;
    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable slot;

    public JeiMachineCategory(IGuiHelper gui, RecipeType<Entry> type, Component title, ItemStack icon) {
        this.type = type;
        this.title = title;
        this.background = gui.createBlankDrawable(150, 44);
        this.icon = gui.createDrawableItemStack(icon);
        this.slot = gui.getSlotDrawable();
    }

    @Override
    public RecipeType<Entry> getRecipeType() {
        return type;
    }

    @Override
    public Component getTitle() {
        return title;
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
    public void setRecipe(IRecipeLayoutBuilder builder, Entry e, IFocusGroup focuses) {
        int x = 4;
        for (Object o : e.inputs()) {
            add(builder.addSlot(RecipeIngredientRole.INPUT, x + 1, 5).setBackground(slot, -1, -1), o);
            x += 22;
        }
        x = 150 - 22 * e.outputs().size();
        for (Object o : e.outputs()) {
            add(builder.addSlot(RecipeIngredientRole.OUTPUT, x + 1, 5).setBackground(slot, -1, -1), o);
            x += 22;
            if (o instanceof FluidStack fluid && fluid.getFluid().getBucket() != net.minecraft.world.item.Items.AIR) {
                // zeby wyszukiwanie po wiadrze (np. Fuel Bucket) tez pokazywalo te recepture
                builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).addItemStack(new ItemStack(fluid.getFluid().getBucket()));
            }
        }
    }

    private static void add(IRecipeSlotBuilder s, Object o) {
        if (o instanceof GasStack gas) {
            s.addIngredient(MekanismJEI.TYPE_GAS, gas);
        } else if (o instanceof FluidStack fluid) {
            s.addIngredient(ForgeTypes.FLUID_STACK, fluid);
            s.setFluidRenderer(fluid.getAmount(), false, 16, 16);
        } else if (o instanceof ItemStack item) {
            s.addIngredient(VanillaTypes.ITEM_STACK, item);
        }
    }

    @Override
    public void draw(Entry e, IRecipeSlotsView view, GuiGraphics g, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        int from = 4 + 22 * e.inputs().size();
        int to = 150 - 22 * e.outputs().size();
        int mid = (from + to) / 2;
        g.drawString(font, "→", mid - 3, 9, 0x404040, false);
        g.drawString(font, e.note(), 2, 30, 0x404040, false);
    }
}
