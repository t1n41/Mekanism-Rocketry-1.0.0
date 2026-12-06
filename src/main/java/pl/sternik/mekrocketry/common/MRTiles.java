package pl.sternik.mekrocketry.common;

import mekanism.common.registration.impl.TileEntityTypeDeferredRegister;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;
import mekanism.common.tile.base.TileEntityMekanism;
import pl.sternik.mekrocketry.MekRocketry;

public class MRTiles {

    private MRTiles() {
    }

    public static final TileEntityTypeDeferredRegister TILES = new TileEntityTypeDeferredRegister(MekRocketry.MODID);


    public static final TileEntityTypeRegistryObject<pl.sternik.mekrocketry.common.oil.TileEntityOilRefinery> OIL_REFINERY = TILES.register(MRBlocks.OIL_REFINERY,
          pl.sternik.mekrocketry.common.oil.TileEntityOilRefinery::new, TileEntityMekanism::tickServer, TileEntityMekanism::tickClient);

    public static final TileEntityTypeRegistryObject<pl.sternik.mekrocketry.common.oil.TileEntityOilRig> OIL_RIG = TILES.register(MRBlocks.OIL_RIG,
          pl.sternik.mekrocketry.common.oil.TileEntityOilRig::new, TileEntityMekanism::tickServer, TileEntityMekanism::tickClient);

    public static final TileEntityTypeRegistryObject<pl.sternik.mekrocketry.common.oil.TileEntitySeparationTower> SEPARATION_TOWER = TILES.register(MRBlocks.SEPARATION_TOWER,
          pl.sternik.mekrocketry.common.oil.TileEntitySeparationTower::new, TileEntityMekanism::tickServer, TileEntityMekanism::tickClient);
}
