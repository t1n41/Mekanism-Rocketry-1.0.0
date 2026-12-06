package pl.sternik.mekrocketry.common.tank;

import com.jerry.meklm.common.content.blocktype.LargeMachineBlockShapes;
import com.jerry.meklm.common.registries.LargeMachineContainerTypes;
import com.jerry.meklm.common.tile.prefab.TileEntityLargeChemicalTank;
import java.util.EnumMap;
import java.util.Map;
import mekanism.common.MekanismLang;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeTier;
import mekanism.common.block.prefab.BlockTile.BlockTileModel;
import mekanism.common.content.blocktype.Machine;
import mekanism.common.registration.impl.BlockRegistryObject;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;
import mekanism.common.tile.base.TileEntityMekanism;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import pl.sternik.mekrocketry.common.MRBlocks;
import pl.sternik.mekrocketry.common.MRTiles;

/** Tanki Mid/Max z More Machine w tierach Mekanism Extras (Absolute, Supreme, Cosmic, Infinite). */
@SuppressWarnings({"unchecked", "rawtypes"})
public final class ExtraTanks {

    public static final Map<ExtraLargeTankTier, BlockRegistryObject<BlockTileModel, ItemBlockExtraLargeChemicalTank>> BLOCKS = new EnumMap<>(ExtraLargeTankTier.class);
    public static final Map<ExtraLargeTankTier, TileEntityTypeRegistryObject<? extends TileEntityLargeChemicalTank<?>>> TILES = new EnumMap<>(ExtraLargeTankTier.class);

    private ExtraTanks() {
    }

    private static <TILE extends TileEntityLargeChemicalTank<?>> Machine<TILE> machine(ExtraLargeTankTier tier) {
        VoxelShape[] shapes = tier.max ? LargeMachineBlockShapes.MAX_CHEMICAL_TANK : LargeMachineBlockShapes.MID_CHEMICAL_TANK;
        java.util.function.Supplier<TileEntityTypeRegistryObject<TILE>> tileSup = () -> (TileEntityTypeRegistryObject<TILE>) TILES.get(tier);
        return Machine.MachineBuilder.createMachine(tileSup, MekanismLang.DESCRIPTION_CHEMICAL_TANK)
              .withGui(() -> LargeMachineContainerTypes.LARGE_CHEMICAL_TANK)
              .withCustomShape(shapes)
              .with(new AttributeTier<>(tier))
              .withBounding((BlockPos pos, net.minecraft.world.level.block.state.BlockState state, java.util.stream.Stream.Builder<BlockPos> builder) -> {
                  Direction facing = Attribute.getFacing(state);
                  AABB box = shapes[facing == null ? 0 : facing.ordinal() - 2].bounds();
                  for (int x = (int) Math.floor(box.minX); x < (int) Math.ceil(box.maxX); x++) {
                      for (int y = (int) Math.floor(box.minY); y < (int) Math.ceil(box.maxY); y++) {
                          for (int z = (int) Math.floor(box.minZ); z < (int) Math.ceil(box.maxZ); z++) {
                              if (x != 0 || y != 0 || z != 0) {
                                  builder.add(pos.offset(x, y, z));
                              }
                          }
                      }
                  }
              })
              .build();
    }

    private static <T> T make(java.util.function.Supplier<T> s) {
        try {
            return s.get();
        } catch (Throwable t) {
            com.mojang.logging.LogUtils.getLogger().error("Rocketry tank tile creation failed", t);
            throw t;
        }
    }

    public static void init() {
        for (ExtraLargeTankTier tier : ExtraLargeTankTier.values()) {
            Machine<?> type = machine(tier);
            BlockRegistryObject block = MRBlocks.BLOCKS.register(tier.registryName(),
                  () -> new BlockTileModel(type, p -> ((net.minecraft.world.level.block.state.BlockBehaviour.Properties) p).mapColor(MapColor.COLOR_GRAY).noOcclusion()),
                  b -> new ItemBlockExtraLargeChemicalTank((BlockTileModel) b));
            BLOCKS.put(tier, block);
            TileEntityTypeRegistryObject tile = tier.max
                  ? MRTiles.TILES.register(block, (BlockPos pos, net.minecraft.world.level.block.state.BlockState state) -> make(() -> new TileEntityExtraMaxChemicalTank(block, pos, state)),
                  TileEntityMekanism::tickServer, TileEntityMekanism::tickClient)
                  : MRTiles.TILES.register(block, (BlockPos pos, net.minecraft.world.level.block.state.BlockState state) -> make(() -> new TileEntityExtraMidChemicalTank(block, pos, state)),
                  TileEntityMekanism::tickServer, TileEntityMekanism::tickClient);
            TILES.put(tier, tile);
        }
    }
}
