package pl.sternik.mekrocketry.common;

import mekanism.common.block.attribute.AttributeStateFacing;
import mekanism.api.math.FloatingLong;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import pl.sternik.mekrocketry.common.oil.TileEntityOilRefinery;
import pl.sternik.mekrocketry.common.oil.TileEntityOilRig;
import mekanism.common.block.attribute.Attributes;
import mekanism.common.config.MekanismConfig;
import mekanism.common.content.blocktype.BlockTypeTile;
import mekanism.common.content.blocktype.BlockTypeTile.BlockTileBuilder;

public class MRBlockTypes {

    private MRBlockTypes() {
    }


    // Rafineria 5x3x3 - powstaje tylko przez zlozenie struktury (RefineryStructure)
    public static final BlockTypeTile<TileEntityOilRefinery> OIL_REFINERY = BlockTileBuilder
          .createBlock(() -> MRTiles.OIL_REFINERY, MRLang.DESCRIPTION_REFINERY)
          .withGui(() -> MRContainers.OIL_REFINERY)
          .withEnergyConfig(() -> FloatingLong.createConst(2_400), () -> FloatingLong.createConst(480_000))
          .with(Attributes.ACTIVE_LIGHT, new AttributeStateFacing(), Attributes.SECURITY, Attributes.REDSTONE)
          .withCustomShape(pl.sternik.mekrocketry.common.oil.RefineryShapes.SHAPES)
          .withBounding((pos, state, builder) -> pl.sternik.mekrocketry.common.oil.RefineryStructure.boundingPositions(pos,
                mekanism.common.block.attribute.Attribute.getFacing(state), builder))
          .build();

    // Wieza separacyjna 4x4x10 - powstaje tylko przez zlozenie struktury (TowerStructure)
    public static final BlockTypeTile<pl.sternik.mekrocketry.common.oil.TileEntitySeparationTower> SEPARATION_TOWER = BlockTileBuilder
          .createBlock(() -> MRTiles.SEPARATION_TOWER, MRLang.DESCRIPTION_TOWER)
          .withGui(() -> MRContainers.SEPARATION_TOWER)
          .withEnergyConfig(() -> FloatingLong.createConst(3_000), () -> FloatingLong.createConst(600_000))
          .with(Attributes.ACTIVE_LIGHT, new AttributeStateFacing(), Attributes.SECURITY, Attributes.REDSTONE)
          .withCustomShape(pl.sternik.mekrocketry.common.oil.TowerShapes.SHAPES)
          .withBounding((pos, state, builder) -> pl.sternik.mekrocketry.common.oil.TowerStructure.boundingPositions(pos,
                mekanism.common.block.attribute.Attribute.getFacing(state), builder))
          .build();

    // Platforma wiertnicza 3x3x6
    public static final BlockTypeTile<TileEntityOilRig> OIL_RIG = BlockTileBuilder
          .createBlock(() -> MRTiles.OIL_RIG, MRLang.DESCRIPTION_RIG)
          .withGui(() -> MRContainers.OIL_RIG)
          .withEnergyConfig(() -> FloatingLong.createConst(2_000), () -> FloatingLong.createConst(400_000))
          .with(Attributes.ACTIVE_LIGHT, new AttributeStateFacing(), Attributes.SECURITY, Attributes.REDSTONE)
          .withCustomShape(new VoxelShape[]{Shapes.or(Shapes.box(-1, 0, -1, 2, 2, 2), Shapes.box(-0.3125, 2, -0.3125, 1.3125, 6, 1.3125))})
          .withBounding((pos, state, builder) -> box(pos, builder, 1, 6))
          .build();

    private static void box(net.minecraft.core.BlockPos pos, java.util.stream.Stream.Builder<net.minecraft.core.BlockPos> builder, int r, int h) {
        for (int x = -r; x <= r; x++) {
            for (int y = 0; y < h; y++) {
                for (int z = -r; z <= r; z++) {
                    if (x != 0 || y != 0 || z != 0) {
                        builder.add(pos.offset(x, y, z));
                    }
                }
            }
        }
    }
}
