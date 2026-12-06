package pl.sternik.mekrocketry.common;

import mekanism.common.block.prefab.BlockTile;
import mekanism.common.content.blocktype.BlockTypeTile;
import mekanism.common.item.block.machine.ItemBlockMachine;
import mekanism.common.registration.impl.BlockDeferredRegister;
import mekanism.common.registration.impl.BlockRegistryObject;
import net.minecraft.world.level.material.MapColor;
import pl.sternik.mekrocketry.MekRocketry;

public class MRBlocks {

    private MRBlocks() {
    }

    public static final BlockDeferredRegister BLOCKS = new BlockDeferredRegister(MekRocketry.MODID);


    public static final BlockRegistryObject<BlockTile<pl.sternik.mekrocketry.common.oil.TileEntityOilRefinery, BlockTypeTile<pl.sternik.mekrocketry.common.oil.TileEntityOilRefinery>>, ItemBlockMachine> OIL_REFINERY =
          BLOCKS.register("oil_refinery", () -> new BlockTile<>(MRBlockTypes.OIL_REFINERY, properties -> properties.mapColor(MapColor.METAL).noOcclusion()), ItemBlockMachine::new);

    public static final BlockRegistryObject<BlockTile<pl.sternik.mekrocketry.common.oil.TileEntitySeparationTower, BlockTypeTile<pl.sternik.mekrocketry.common.oil.TileEntitySeparationTower>>, ItemBlockMachine> SEPARATION_TOWER =
          BLOCKS.register("separation_tower", () -> new BlockTile<>(MRBlockTypes.SEPARATION_TOWER, properties -> properties.mapColor(MapColor.METAL).noOcclusion()), ItemBlockMachine::new);

    public static final BlockRegistryObject<BlockTile<pl.sternik.mekrocketry.common.oil.TileEntityOilRig, BlockTypeTile<pl.sternik.mekrocketry.common.oil.TileEntityOilRig>>, ItemBlockMachine> OIL_RIG =
          BLOCKS.register("oil_rig", () -> new BlockTile<>(MRBlockTypes.OIL_RIG, properties -> properties.mapColor(MapColor.METAL).noOcclusion()), ItemBlockMachine::new);

    // bloki skladowe rafinerii (multiblok jak w Immersive Engineering)
    private static net.minecraft.world.level.block.state.BlockBehaviour.Properties partProps() {
        return net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5F, 9F)
              .requiresCorrectToolForDrops().sound(net.minecraft.world.level.block.SoundType.METAL);
    }

    public static final BlockRegistryObject<net.minecraft.world.level.block.Block, net.minecraft.world.item.BlockItem> REFINERY_CASING =
          BLOCKS.register("refinery_casing", () -> new net.minecraft.world.level.block.Block(partProps()));
    public static final BlockRegistryObject<net.minecraft.world.level.block.RotatedPillarBlock, net.minecraft.world.item.BlockItem> REFINERY_PIPE =
          BLOCKS.register("refinery_pipe", () -> new net.minecraft.world.level.block.RotatedPillarBlock(partProps().noOcclusion()));
    public static final BlockRegistryObject<pl.sternik.mekrocketry.common.oil.BlockRefineryController, net.minecraft.world.item.BlockItem> REFINERY_CONTROLLER =
          BLOCKS.register("refinery_controller", () -> new pl.sternik.mekrocketry.common.oil.BlockRefineryController(partProps()));
    public static final BlockRegistryObject<pl.sternik.mekrocketry.common.oil.BlockRefineryController, net.minecraft.world.item.BlockItem> SEPARATION_CONTROLLER =
          BLOCKS.register("separation_controller", () -> new pl.sternik.mekrocketry.common.oil.BlockRefineryController(partProps()));
}
