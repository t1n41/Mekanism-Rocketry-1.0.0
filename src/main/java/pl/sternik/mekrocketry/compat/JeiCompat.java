package pl.sternik.mekrocketry.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import pl.sternik.mekrocketry.MekRocketry;

@JeiPlugin
public class JeiCompat implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return MekRocketry.rl("jei");
    }


    static final mezz.jei.api.recipe.RecipeType<JeiMachineCategory.Entry> REFINERY = mezz.jei.api.recipe.RecipeType.create(MekRocketry.MODID, "oil_refinery", JeiMachineCategory.Entry.class);
    static final mezz.jei.api.recipe.RecipeType<JeiMachineCategory.Entry> TOWER = mezz.jei.api.recipe.RecipeType.create(MekRocketry.MODID, "separation_tower", JeiMachineCategory.Entry.class);

    @Override
    public void registerCategories(mezz.jei.api.registration.IRecipeCategoryRegistration reg) {
        var gui = reg.getJeiHelpers().getGuiHelper();
        reg.addRecipeCategories(new JeiMachineCategory(gui, REFINERY, net.minecraft.network.chat.Component.translatable("block.mekanism_rocketry.oil_refinery"),
              new ItemStack(pl.sternik.mekrocketry.common.MRBlocks.REFINERY_CONTROLLER.asItem())));
        reg.addRecipeCategories(new JeiMachineCategory(gui, TOWER, net.minecraft.network.chat.Component.translatable("block.mekanism_rocketry.separation_tower"),
              new ItemStack(pl.sternik.mekrocketry.common.MRBlocks.SEPARATION_CONTROLLER.asItem())));
        reg.addRecipeCategories(new JeiMultiblockCategory(gui, MULTIBLOCK, new ItemStack(mekanism.common.registries.MekanismItems.CONFIGURATOR.get())));
    }

    static final mezz.jei.api.recipe.RecipeType<JeiMultiblockCategory.Structure> MULTIBLOCK = mezz.jei.api.recipe.RecipeType.create(MekRocketry.MODID, "multiblock", JeiMultiblockCategory.Structure.class);

    private static net.minecraft.world.level.block.state.BlockState part(Enum<?> p) {
        return switch (p.name()) {
            case "CASING" -> mekanism.common.registries.MekanismBlocks.STEEL_CASING.getBlock().defaultBlockState();
            case "PIPE" -> pl.sternik.mekrocketry.common.MRBlocks.REFINERY_PIPE.getBlock().defaultBlockState();
            default -> null;
        };
    }

    private void multiblocks(mezz.jei.api.registration.IRecipeRegistration reg) {
        var rc = pl.sternik.mekrocketry.common.MRBlocks.REFINERY_CONTROLLER.getBlock().defaultBlockState();
        var tc = pl.sternik.mekrocketry.common.MRBlocks.SEPARATION_CONTROLLER.getBlock().defaultBlockState();
        ItemStack conf = item("mekanism:configurator", 1);
        reg.addRecipes(MULTIBLOCK, java.util.List.of(
              new JeiMultiblockCategory.Structure(net.minecraft.network.chat.Component.literal("Oil Refinery 5x3x3"), -2, 2, 3, 3,
                    (x, y, z) -> {
                        var p = pl.sternik.mekrocketry.common.oil.RefineryStructure.expected(x, y, z);
                        return p == pl.sternik.mekrocketry.common.oil.RefineryStructure.Part.CONTROLLER ? rc : part(p);
                    },
                    JeiMultiblockCategory.list(new ItemStack(pl.sternik.mekrocketry.common.MRBlocks.REFINERY_CONTROLLER.asItem()),
                          new ItemStack(mekanism.common.registries.MekanismBlocks.STEEL_CASING.asItem(), pl.sternik.mekrocketry.common.oil.RefineryStructure.count(pl.sternik.mekrocketry.common.oil.RefineryStructure.Part.CASING)), new ItemStack(pl.sternik.mekrocketry.common.MRBlocks.REFINERY_PIPE.asItem(), pl.sternik.mekrocketry.common.oil.RefineryStructure.count(pl.sternik.mekrocketry.common.oil.RefineryStructure.Part.PIPE))),
                    conf, "Right-click it with a Configurator"),
              new JeiMultiblockCategory.Structure(net.minecraft.network.chat.Component.literal("Separation Tower 4x4x10"), -1, 2, 10, 4,
                    (x, y, z) -> {
                        var p = pl.sternik.mekrocketry.common.oil.TowerStructure.expected(x, y, z);
                        return p == pl.sternik.mekrocketry.common.oil.TowerStructure.Part.CONTROLLER ? tc : part(p);
                    },
                    JeiMultiblockCategory.list(new ItemStack(pl.sternik.mekrocketry.common.MRBlocks.SEPARATION_CONTROLLER.asItem()),
                          new ItemStack(mekanism.common.registries.MekanismBlocks.STEEL_CASING.asItem(), pl.sternik.mekrocketry.common.oil.TowerStructure.count(pl.sternik.mekrocketry.common.oil.TowerStructure.Part.CASING)), new ItemStack(pl.sternik.mekrocketry.common.MRBlocks.REFINERY_PIPE.asItem(), pl.sternik.mekrocketry.common.oil.TowerStructure.count(pl.sternik.mekrocketry.common.oil.TowerStructure.Part.PIPE))),
                    conf, "Right-click it with a Configurator")));
    }

    @Override
    public void registerRecipeCatalysts(mezz.jei.api.registration.IRecipeCatalystRegistration reg) {
        reg.addRecipeCatalyst(new ItemStack(pl.sternik.mekrocketry.common.MRBlocks.REFINERY_CONTROLLER.asItem()), REFINERY);
        reg.addRecipeCatalyst(new ItemStack(pl.sternik.mekrocketry.common.MRBlocks.SEPARATION_CONTROLLER.asItem()), TOWER);
        reg.addRecipeCatalyst(new ItemStack(pl.sternik.mekrocketry.common.MRBlocks.REFINERY_CONTROLLER.asItem()), MULTIBLOCK);
        reg.addRecipeCatalyst(new ItemStack(pl.sternik.mekrocketry.common.MRBlocks.SEPARATION_CONTROLLER.asItem()), MULTIBLOCK);
    }

    private static net.minecraft.world.level.material.Fluid fluid(String id) {
        return net.minecraftforge.registries.ForgeRegistries.FLUIDS.getValue(new ResourceLocation(id));
    }

    private static ItemStack item(String id, int n) {
        return new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new ResourceLocation(id)), n);
    }

    private void machineRecipes(mezz.jei.api.registration.IRecipeRegistration reg) {
        reg.addRecipes(REFINERY, java.util.List.of(
              new JeiMachineCategory.Entry(java.util.List.of(new mekanism.api.chemical.gas.GasStack(pl.sternik.mekrocketry.common.MRGases.HYDROTREATED_NAPHTHA.get(), 1000), item("mekanism:bio_fuel", 4)),
                    java.util.List.of(new mekanism.api.chemical.gas.GasStack(pl.sternik.mekrocketry.common.MRGases.FUEL_BLEND.get(), 1000)), "1 Bio Fuel / 250 mB, 20 mB/t"),
              new JeiMachineCategory.Entry(java.util.List.of(new mekanism.api.chemical.gas.GasStack(pl.sternik.mekrocketry.common.MRGases.OXYGENATED_PROPELLANT.get(), 1000), item("ad_astra:ice_shard", 4)),
                    java.util.List.of(new net.minecraftforge.fluids.FluidStack(fluid("ad_astra:cryo_fuel"), 1000)), "1 Ice Shard / 250 mB, 20 mB/t")));
        reg.addRecipes(TOWER, java.util.List.of(
              new JeiMachineCategory.Entry(java.util.List.of(new mekanism.api.chemical.gas.GasStack(pl.sternik.mekrocketry.common.MRGases.FUEL_BLEND.get(), 1000)),
                    java.util.List.of(new net.minecraftforge.fluids.FluidStack(fluid("ad_astra:fuel"), 800), new mekanism.api.chemical.gas.GasStack(mekanism.common.registries.MekanismGases.ETHENE.get(), 200)),
                    "20 mB/t of blend")));
    }

    @Override
    public void registerRecipes(mezz.jei.api.registration.IRecipeRegistration registration) {
        machineRecipes(registration);
        multiblocks(registration);
        String chain = "Rocket fuel is made only from crude oil. Oil Drilling Rig (or an Ad Astra oil well) -> Rotary Condensentrator: oil to Crude Oil gas -> Isotopic Centrifuge: 2 Crude Oil -> 1 Naphtha -> Chemical Infuser: Naphtha + Hydrogen -> Hydrotreated Naphtha -> Oil Refinery + Bio Fuel -> Rocket Fuel Blend -> Separation Tower: 5 mB Blend -> 4 mB Rocket Fuel + 1 mB Ethene.";
        String cryo = "Cryo Fuel: Hydrotreated Naphtha + 2 Oxygen in a Chemical Infuser -> Oxygenated Propellant -> Oil Refinery + Ice Shard -> Cryo Fuel. Tier 3 and 4 rockets fly only on Cryo Fuel.";
        String build = "Oil Refinery is a 5x3x3 multiblock (5 wide, 3 deep, 3 high). Place the Refinery Controller in the middle of the front edge, facing you. Layer 1 (ground): 5x3 Steel Casing with the controller in the front middle. Layers 2-3: two 2x2x2 tanks of Refinery Pipe Blocks in the back-left and back-right corners. Layer 2: one Steel Casing between the tanks (heater) and one in the front-right corner (control cabinet). Everything else must be empty. Then right-click the controller with a Configurator. Total: 16 Steel Casing, 16 pipe blocks. Wrong blocks are shown with red particles.";
        String ports = "Formed refinery ports (ground level): gas in on the LEFT side (middle), items in on the LEFT side (front), energy at the BACK (middle), output on the RIGHT side: Cryo Fuel (fluid) in the middle, Rocket Fuel Blend (gas) at the back. 1 mB gas -> 1 mB product, 20 mB/t, 1 additive per 250 mB. Breaking it gives back all the blocks.";
        for (var b : java.util.List.of(pl.sternik.mekrocketry.common.MRBlocks.REFINERY_CONTROLLER, mekanism.common.registries.MekanismBlocks.STEEL_CASING, pl.sternik.mekrocketry.common.MRBlocks.REFINERY_PIPE)) {
            registration.addIngredientInfo(new ItemStack(b.asItem()), VanillaTypes.ITEM_STACK, net.minecraft.network.chat.Component.literal(build),
                  net.minecraft.network.chat.Component.literal(ports), net.minecraft.network.chat.Component.literal(chain), net.minecraft.network.chat.Component.literal(cryo));
        }
        String tower = "Separation Tower is a 4x4x10 multiblock (4 wide, 4 deep, 10 high). Place the Separation Tower Controller on the front edge, second block from the right, facing you. Layer 1 (ground): 4x4 Steel Casing with the controller. Column: 2x2 Refinery Pipe Blocks, 9 high, in the middle of the back half (directly behind the controller and the block to its left), on top of the ground layer. Layer 2: 2 Steel Casing in the front-right column of the footprint (front corner and the block behind it). Everything else must be empty. Right-click the controller with a Configurator. Total: 17 Steel Casing, 36 pipe blocks.";
        String towerPorts = "Separation Tower ports (ground level): Rocket Fuel Blend in on the LEFT side (second from front), energy at the BACK, Rocket Fuel out on the RIGHT side (third from front), Ethene out on the RIGHT side (back). 20 mB/t of blend.";
        for (var b : java.util.List.of(pl.sternik.mekrocketry.common.MRBlocks.SEPARATION_CONTROLLER, mekanism.common.registries.MekanismBlocks.STEEL_CASING, pl.sternik.mekrocketry.common.MRBlocks.REFINERY_PIPE)) {
            registration.addIngredientInfo(new ItemStack(b.asItem()), VanillaTypes.ITEM_STACK, net.minecraft.network.chat.Component.literal(tower),
                  net.minecraft.network.chat.Component.literal(towerPorts), net.minecraft.network.chat.Component.literal(chain));
        }
        registration.addIngredientInfo(new ItemStack(pl.sternik.mekrocketry.common.MRBlocks.OIL_RIG.asItem()), VanillaTypes.ITEM_STACK,
              net.minecraft.network.chat.Component.literal("3x3x6 multiblock. Pumps crude oil from the reservoir under its chunk, 10 mB/t. Overworld only. About 1 in 5 chunks has oil (oceans more than half, deserts, badlands and swamps almost half), 40-400 buckets each. Energy at the BACK, oil out on the LEFT and RIGHT ports."),
              net.minecraft.network.chat.Component.literal(chain));
        net.minecraft.world.item.Item fuel = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new ResourceLocation("ad_astra", "fuel_bucket"));
        net.minecraft.world.item.Item cryoB = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new ResourceLocation("ad_astra", "cryo_fuel_bucket"));
        if (fuel != null) {
            registration.addIngredientInfo(new ItemStack(fuel), VanillaTypes.ITEM_STACK, net.minecraft.network.chat.Component.literal(chain));
        }
        if (cryoB != null) {
            registration.addIngredientInfo(new ItemStack(cryoB), VanillaTypes.ITEM_STACK, net.minecraft.network.chat.Component.literal(cryo));
        }
    }

    @Override
    public void registerGuiHandlers(mezz.jei.api.registration.IGuiHandlerRegistration reg) {
        reg.addGlobalGuiHandler(new mezz.jei.api.gui.handlers.IGlobalGuiHandler() {
            @Override
            public java.util.Collection<net.minecraft.client.renderer.Rect2i> getGuiExtraAreas() {
                return pl.sternik.mekrocketry.client.CompressorGuiStyle.extraAreas();
            }
        });
    }

    @Override
    public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime runtime) {
        // zlozone maszyny nie maja receptur (powstaja z Configuratora na kontrolerze) - nie pokazujemy ich w JEI
        runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, java.util.List.of(
              new ItemStack(pl.sternik.mekrocketry.common.MRBlocks.OIL_REFINERY.asItem()),
              new ItemStack(pl.sternik.mekrocketry.common.MRBlocks.SEPARATION_TOWER.asItem())));
        // Ad Astra steel is replaced by Mekanism steel everywhere
        java.util.List<ItemStack> hide = new java.util.ArrayList<>();
        for (String id : new String[]{"steel_ingot", "steel_nugget", "steel_block"}) {
            net.minecraft.world.item.Item item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new ResourceLocation("ad_astra", id));
            if (item != null && item != net.minecraft.world.item.Items.AIR) {
                hide.add(new ItemStack(item));
            }
        }
        if (!hide.isEmpty()) {
            runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, hide);
        }
    }
}
