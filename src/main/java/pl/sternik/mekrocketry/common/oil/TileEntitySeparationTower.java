package pl.sternik.mekrocketry.common.oil;

import java.util.List;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.chemical.ChemicalTankBuilder;
import mekanism.api.chemical.gas.Gas;
import mekanism.api.chemical.gas.GasStack;
import mekanism.api.chemical.gas.IGasTank;
import mekanism.api.math.FloatingLong;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.capabilities.fluid.BasicFluidTank;
import mekanism.common.capabilities.holder.chemical.ChemicalTankHelper;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
import mekanism.common.capabilities.holder.energy.EnergyContainerHelper;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.capabilities.holder.fluid.FluidTankHelper;
import mekanism.common.capabilities.holder.fluid.IFluidTankHolder;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.sync.SyncableInt;
import mekanism.common.registries.MekanismGases;
import mekanism.common.util.MekanismUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import pl.sternik.mekrocketry.common.MRBlocks;
import pl.sternik.mekrocketry.common.MRGases;

/**
 * Wieza separacyjna 4x4x10 (uklad jak Distillation Tower z Immersive Petroleum, styl Mekanism).
 * Rocket Fuel Blend z rafinerii -> Rocket Fuel (plyn Ad Astra) + Ethene (gaz Mekanism, produkt uboczny).
 * Z kazdych 5 mB mieszanki: 4 mB paliwa + 1 mB etenu.
 */
public class TileEntitySeparationTower extends TileEntityMultiblockMachine {

    public static final int GAS_CAPACITY = 16_000;
    public static final int FLUID_CAPACITY = 16_000;
    public static final int RATE = 20; // mB/t mieszanki
    public static final int FUEL_PER_5 = 4;

    // kontroler w (0,0,0) na srodku przedniej krawedzi; x+ = lewo, z+ = tyl
    private static final List<Port> PORTS = List.of(
          new Port(PortType.ENERGY, 0, 0, 3, LocalSide.BACK),
          new Port(PortType.GAS, 2, 0, 1, LocalSide.LEFT),
          new Port(PortType.FLUID, -1, 0, 2, LocalSide.RIGHT),
          new Port(PortType.GAS, -1, 0, 3, LocalSide.RIGHT)
    );

    public IGasTank inputTank;
    public IGasTank etheneTank;
    public BasicFluidTank fuelTank;
    private MachineEnergyContainer<TileEntitySeparationTower> energyContainer;
    private int lastRate;

    public TileEntitySeparationTower(BlockPos pos, BlockState state) {
        super(MRBlocks.SEPARATION_TOWER, pos, state, 3, 11);
    }

    @Override
    protected List<Port> getPorts() {
        return PORTS;
    }

    @NotNull
    @Override
    public IChemicalTankHolder<Gas, GasStack, IGasTank> getInitialGasTanks(IContentsListener listener) {
        ChemicalTankHelper<Gas, GasStack, IGasTank> builder = ChemicalTankHelper.forSide(this::getDirection);
        builder.addTank(inputTank = ChemicalTankBuilder.GAS.input(GAS_CAPACITY, gas -> gas == MRGases.FUEL_BLEND.get(), listener));
        builder.addTank(etheneTank = ChemicalTankBuilder.GAS.output(GAS_CAPACITY, listener));
        return builder.build();
    }

    @NotNull
    @Override
    protected IFluidTankHolder getInitialFluidTanks(IContentsListener listener) {
        FluidTankHelper builder = FluidTankHelper.forSide(this::getDirection);
        builder.addTank(fuelTank = BasicFluidTank.output(FLUID_CAPACITY, listener));
        return builder.build();
    }

    @NotNull
    @Override
    protected IEnergyContainerHolder getInitialEnergyContainers(IContentsListener listener) {
        EnergyContainerHelper builder = EnergyContainerHelper.forSide(this::getDirection);
        builder.addContainer(energyContainer = MachineEnergyContainer.input(this, listener));
        return builder.build();
    }

    @Override
    protected void onUpdateServer() {
        super.onUpdateServer();
        int done = 0;
        Fluid fuel = fluid("ad_astra:fuel");
        if (fuel != null && !inputTank.isEmpty() && MekanismUtils.canFunction(this)
            && (fuelTank.isEmpty() || fuelTank.getFluid().getFluid() == fuel)) {
            // przerabiamy pelne piatki
            long batches = Math.min(RATE / 5, inputTank.getStored() / 5);
            batches = Math.min(batches, fuelTank.getNeeded() / FUEL_PER_5);
            batches = Math.min(batches, etheneTank.getNeeded() / (5 - FUEL_PER_5));
            FloatingLong energy = energyContainer.getEnergyPerTick();
            if (batches > 0 && energyContainer.extract(energy, Action.SIMULATE, AutomationType.INTERNAL).equals(energy)) {
                energyContainer.extract(energy, Action.EXECUTE, AutomationType.INTERNAL);
                inputTank.extract(batches * 5, Action.EXECUTE, AutomationType.INTERNAL);
                fuelTank.insert(new FluidStack(fuel, (int) (batches * FUEL_PER_5)), Action.EXECUTE, AutomationType.INTERNAL);
                etheneTank.insert(new GasStack(MekanismGases.ETHENE.get(), batches * (5 - FUEL_PER_5)), Action.EXECUTE, AutomationType.INTERNAL);
                done = (int) (batches * 5);
            }
        }
        lastRate = done;
        setActive(done > 0);
        pushFluidAt(fuelTank, -1, 0, 2, LocalSide.RIGHT);
        pushGasAt(etheneTank, -1, 0, 3, LocalSide.RIGHT);
    }

    @Override
    protected void onUpdateClient() {
        super.onUpdateClient();
        if (getActive() && level != null && level.random.nextInt(4) == 0) {
            // para z odpowietrznika na szczycie kolumny
            var left = toWorld(LocalSide.LEFT);
            var back = toWorld(LocalSide.BACK);
            double lx = 0.5, lz = 1.5;
            double x = worldPosition.getX() + 0.5 + left.getStepX() * lx + back.getStepX() * lz;
            double z = worldPosition.getZ() + 0.5 + left.getStepZ() * lx + back.getStepZ() * lz;
            level.addParticle(ParticleTypes.CLOUD, x, worldPosition.getY() + 9.9, z, 0, 0.04, 0);
        }
    }

    @Override
    public void addContainerTrackers(MekanismContainer container) {
        super.addContainerTrackers(container);
        container.track(SyncableInt.create(() -> lastRate, v -> lastRate = v));
    }

    public MachineEnergyContainer<TileEntitySeparationTower> getEnergyContainer() {
        return energyContainer;
    }

    public int getLastRate() {
        return lastRate;
    }
}
