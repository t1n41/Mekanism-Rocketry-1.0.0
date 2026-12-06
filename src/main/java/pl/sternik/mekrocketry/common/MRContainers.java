package pl.sternik.mekrocketry.common;

import mekanism.common.inventory.container.tile.EmptyTileContainer;
import mekanism.common.registration.impl.ContainerTypeDeferredRegister;
import mekanism.common.registration.impl.ContainerTypeRegistryObject;
import pl.sternik.mekrocketry.MekRocketry;

public class MRContainers {

    private MRContainers() {
    }

    public static final ContainerTypeDeferredRegister CONTAINERS = new ContainerTypeDeferredRegister(MekRocketry.MODID);


    public static final ContainerTypeRegistryObject<mekanism.common.inventory.container.tile.MekanismTileContainer<pl.sternik.mekrocketry.common.oil.TileEntityOilRefinery>> OIL_REFINERY =
          CONTAINERS.register("oil_refinery", pl.sternik.mekrocketry.common.oil.TileEntityOilRefinery.class);

    public static final ContainerTypeRegistryObject<EmptyTileContainer<pl.sternik.mekrocketry.common.oil.TileEntityOilRig>> OIL_RIG =
          CONTAINERS.registerEmpty("oil_rig", pl.sternik.mekrocketry.common.oil.TileEntityOilRig.class);

    public static final ContainerTypeRegistryObject<mekanism.common.inventory.container.tile.MekanismTileContainer<pl.sternik.mekrocketry.common.oil.TileEntitySeparationTower>> SEPARATION_TOWER =
          CONTAINERS.register("separation_tower", pl.sternik.mekrocketry.common.oil.TileEntitySeparationTower.class);
}
