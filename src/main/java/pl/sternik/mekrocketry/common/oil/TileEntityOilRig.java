package pl.sternik.mekrocketry.common.oil;

import java.util.ArrayList;
import java.util.List;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.math.FloatingLong;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.capabilities.fluid.BasicFluidTank;
import mekanism.common.capabilities.holder.energy.EnergyContainerHelper;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.capabilities.holder.fluid.FluidTankHelper;
import mekanism.common.capabilities.holder.fluid.IFluidTankHolder;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.sync.SyncableLong;
import mekanism.common.util.MekanismUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;
import pl.sternik.mekrocketry.common.MRBlocks;

/** Platforma wiertnicza 3x3x6: pompuje rope ze zloza pod chunkiem. */
public class TileEntityOilRig extends TileEntityMultiblockMachine {

    public static final int FLUID_CAPACITY = 32_000;
    public static final int RATE = 10; // mB/t

    private static final List<Port> PORTS = List.of(
          new Port(PortType.ENERGY, 0, 0, 1, LocalSide.BACK),
          new Port(PortType.FLUID, 1, 0, 0, LocalSide.LEFT),
          new Port(PortType.FLUID, -1, 0, 0, LocalSide.RIGHT)
    );

    public BasicFluidTank fluidTank;
    private MachineEnergyContainer<TileEntityOilRig> energyContainer;
    private long reservoirRemaining = -1;
    private long reservoirCapacity;
    private long pumpedTotal;
    /** do animacji na kliencie */
    public float animation, prevAnimation;

    public TileEntityOilRig(BlockPos pos, BlockState state) {
        super(MRBlocks.OIL_RIG, pos, state, 1, 6);
    }

    @Override
    protected List<Port> getPorts() {
        return PORTS;
    }

    @NotNull
    @Override
    protected IFluidTankHolder getInitialFluidTanks(IContentsListener listener) {
        FluidTankHelper builder = FluidTankHelper.forSide(this::getDirection);
        builder.addTank(fluidTank = BasicFluidTank.output(FLUID_CAPACITY, listener));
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
        ServerLevel sl = (ServerLevel) level;
        OilReservoirData data = OilReservoirData.get(sl);
        reservoirRemaining = data.getRemaining(sl, worldPosition);
        if (reservoirCapacity <= 0) {
            reservoirCapacity = OilReservoirData.capacity(sl, worldPosition);
        }
        boolean running = false;
        Fluid oil = fluid("ad_astra:oil");
        if (oil != null && reservoirRemaining > 0 && MekanismUtils.canFunction(this) && fluidTank.getNeeded() >= RATE) {
            FloatingLong energy = energyContainer.getEnergyPerTick();
            if (energyContainer.extract(energy, Action.SIMULATE, AutomationType.INTERNAL).equals(energy)) {
                int amount = (int) Math.min(RATE, reservoirRemaining);
                energyContainer.extract(energy, Action.EXECUTE, AutomationType.INTERNAL);
                fluidTank.insert(new FluidStack(oil, amount), Action.EXECUTE, AutomationType.INTERNAL);
                reservoirRemaining -= amount;
                pumpedTotal += amount;
                data.setRemaining(worldPosition, reservoirRemaining);
                running = true;
            }
        }
        setActive(running);
        pushFluid();
    }

    private void pushFluid() {
        if (fluidTank.isEmpty()) {
            return;
        }
        List<Direction> sides = new ArrayList<>();
        List<BlockEntity> targets = neighboursOfPorts(PortType.FLUID, sides);
        for (int i = 0; i < targets.size() && !fluidTank.isEmpty(); i++) {
            IFluidHandler handler = targets.get(i).getCapability(ForgeCapabilities.FLUID_HANDLER, sides.get(i)).resolve().orElse(null);
            if (handler != null) {
                FluidStack offer = fluidTank.getFluid().copy();
                offer.setAmount(Math.min(offer.getAmount(), 1000));
                int filled = handler.fill(offer, IFluidHandler.FluidAction.EXECUTE);
                if (filled > 0) {
                    fluidTank.extract(filled, Action.EXECUTE, AutomationType.INTERNAL);
                }
            }
        }
    }

    @Override
    protected void onUpdateClient() {
        super.onUpdateClient();
        prevAnimation = animation;
        if (getActive()) {
            animation += 0.05F;
        }
    }

    @Override
    public void addContainerTrackers(MekanismContainer container) {
        super.addContainerTrackers(container);
        container.track(SyncableLong.create(() -> reservoirRemaining, v -> reservoirRemaining = v));
        container.track(SyncableLong.create(() -> reservoirCapacity, v -> reservoirCapacity = v));
        container.track(SyncableLong.create(() -> pumpedTotal, v -> pumpedTotal = v));
    }

    @Override
    public void saveAdditional(@NotNull net.minecraft.nbt.CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("pumpedTotal", pumpedTotal);
    }

    @Override
    public void load(@NotNull net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        pumpedTotal = tag.getLong("pumpedTotal");
    }

    public MachineEnergyContainer<TileEntityOilRig> getEnergyContainer() {
        return energyContainer;
    }

    public long getReservoirRemaining() {
        return reservoirRemaining;
    }

    public long getReservoirCapacity() {
        return reservoirCapacity;
    }

    public long getPumpedTotal() {
        return pumpedTotal;
    }
}
