package pl.sternik.mekrocketry.common.oil;

import java.util.ArrayList;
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
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.sync.SyncableInt;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.util.MekanismUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import pl.sternik.mekrocketry.common.MRBlocks;
import pl.sternik.mekrocketry.common.MRGases;

/**
 * Rafineria (3x3x2): ostatni etap paliwa rakietowego.
 * Hydrotreated Naphtha + Bio Fuel -> Rocket Fuel Blend (gaz, dalej do Separation Tower), Oxygenated Propellant + Ice Shard -> Cryo Fuel.
 */
public class TileEntityOilRefinery extends TileEntityMultiblockMachine {

    public static final int GAS_CAPACITY = 16_000;
    public static final int FLUID_CAPACITY = 16_000;
    public static final int RATE = 20; // mB/t
    public static final int MB_PER_ADDITIVE = 250;

    public enum Mode {
        FUEL("hydrotreated_naphtha", "mekanism:bio_fuel", "mekanism_rocketry:rocket_fuel_blend"),
        CRYO("oxygenated_propellant", "ad_astra:ice_shard", "ad_astra:cryo_fuel");

        public final String gas, additive, output;

        Mode(String gas, String additive, String output) {
            this.gas = gas;
            this.additive = additive;
            this.output = output;
        }

        public Gas gas() {
            return this == FUEL ? MRGases.HYDROTREATED_NAPHTHA.get() : MRGases.OXYGENATED_PROPELLANT.get();
        }

        public boolean isAdditive(ItemStack stack) {
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
            return key != null && key.toString().equals(additive);
        }

        public ItemStack additiveStack() {
            return new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(additive)));
        }

        public Fluid outputFluid() {
            return fluid(output);
        }

        @Nullable
        public static Mode of(Gas gas) {
            for (Mode m : values()) {
                if (m.gas() == gas) {
                    return m;
                }
            }
            return null;
        }

        @Nullable
        public static Mode ofAdditive(ItemStack stack) {
            for (Mode m : values()) {
                if (m.isAdditive(stack)) {
                    return m;
                }
            }
            return null;
        }
    }

    // rafineria 5x3x3: kontroler na srodku przedniej krawedzi
    private static final List<Port> PORTS = List.of(
          new Port(PortType.ENERGY, 0, 0, 2, LocalSide.BACK),
          new Port(PortType.GAS, 2, 0, 1, LocalSide.LEFT),
          new Port(PortType.FLUID, -2, 0, 1, LocalSide.RIGHT),
          new Port(PortType.GAS, -2, 0, 2, LocalSide.RIGHT),
          new Port(PortType.ITEM, 2, 0, 0, LocalSide.LEFT)
    );

    public IGasTank gasTank;
    public IGasTank blendTank;
    public BasicFluidTank fluidTank;
    public InputInventorySlot additiveSlot;
    private MachineEnergyContainer<TileEntityOilRefinery> energyContainer;
    private int additiveBuffer;
    private int additiveMode = -1;
    private int lastRate;

    public TileEntityOilRefinery(BlockPos pos, BlockState state) {
        super(MRBlocks.OIL_REFINERY, pos, state, 3, 3);
    }

    @Override
    protected List<Port> getPorts() {
        return PORTS;
    }

    @NotNull
    @Override
    public IChemicalTankHolder<Gas, GasStack, IGasTank> getInitialGasTanks(IContentsListener listener) {
        ChemicalTankHelper<Gas, GasStack, IGasTank> builder = ChemicalTankHelper.forSide(this::getDirection);
        builder.addTank(gasTank = ChemicalTankBuilder.GAS.input(GAS_CAPACITY, gas -> Mode.of(gas) != null, listener));
        builder.addTank(blendTank = ChemicalTankBuilder.GAS.output(GAS_CAPACITY, listener));
        return builder.build();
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
    protected IInventorySlotHolder getInitialInventory(IContentsListener listener) {
        InventorySlotHelper builder = InventorySlotHelper.forSide(this::getDirection);
        builder.addSlot(additiveSlot = InputInventorySlot.at(stack -> Mode.ofAdditive(stack) != null, listener, 64, 58));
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
        Mode mode = gasTank.isEmpty() ? null : Mode.of(gasTank.getType());
        if (mode != null && MekanismUtils.canFunction(this)) {
            if (additiveMode != mode.ordinal()) {
                additiveBuffer = 0;
                additiveMode = mode.ordinal();
            }
            FloatingLong energy = energyContainer.getEnergyPerTick();
            boolean gasOut = mode == Mode.FUEL;
            Fluid out = gasOut ? null : mode.outputFluid();
            boolean fits = gasOut ? (blendTank.isEmpty() || blendTank.getType() == MRGases.FUEL_BLEND.get())
                                  : out != null && (fluidTank.isEmpty() || fluidTank.getFluid().getFluid() == out);
            if (fits) {
                long space = gasOut ? blendTank.getNeeded() : fluidTank.getNeeded();
                int amount = (int) Math.min(RATE, Math.min(gasTank.getStored(), space));
                if (amount > 0 && additiveBuffer < amount && mode.isAdditive(additiveSlot.getStack())) {
                    additiveSlot.shrinkStack(1, Action.EXECUTE);
                    additiveBuffer += MB_PER_ADDITIVE;
                }
                amount = Math.min(amount, additiveBuffer);
                if (amount > 0 && energyContainer.extract(energy, Action.SIMULATE, AutomationType.INTERNAL).equals(energy)) {
                    energyContainer.extract(energy, Action.EXECUTE, AutomationType.INTERNAL);
                    gasTank.extract(amount, Action.EXECUTE, AutomationType.INTERNAL);
                    if (gasOut) {
                        blendTank.insert(new GasStack(MRGases.FUEL_BLEND.get(), amount), Action.EXECUTE, AutomationType.INTERNAL);
                    } else {
                        fluidTank.insert(new FluidStack(out, amount), Action.EXECUTE, AutomationType.INTERNAL);
                    }
                    additiveBuffer -= amount;
                    done = amount;
                }
            }
        }
        lastRate = done;
        setActive(done > 0);
        pushFluid();
        pushGasAt(blendTank, -2, 0, 2, LocalSide.RIGHT);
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
        if (getActive() && level != null && level.random.nextInt(3) == 0) {
            // dym z komina nagrzewnicy (srodek, wysokosc ~2.2)
            var left = toWorld(LocalSide.LEFT);
            var back = toWorld(LocalSide.BACK);
            double lx = 0.0, lz = 1.0;
            double x = worldPosition.getX() + 0.5 + left.getStepX() * lx + back.getStepX() * lz;
            double z = worldPosition.getZ() + 0.5 + left.getStepZ() * lx + back.getStepZ() * lz;
            double y = worldPosition.getY() + 2.25;
            level.addParticle(ParticleTypes.SMOKE, x, y + 0.05, z, 0, 0.02, 0);
            level.addParticle(ParticleTypes.LARGE_SMOKE, x, y + 0.2, z, 0, 0.05, 0);
        }
    }

    @Override
    public void addContainerTrackers(MekanismContainer container) {
        super.addContainerTrackers(container);
        container.track(SyncableInt.create(() -> additiveBuffer, v -> additiveBuffer = v));
        container.track(SyncableInt.create(() -> lastRate, v -> lastRate = v));
    }

    @Override
    public void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("additiveBuffer", additiveBuffer);
        tag.putInt("additiveMode", additiveMode);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        additiveBuffer = tag.getInt("additiveBuffer");
        additiveMode = tag.contains("additiveMode") ? tag.getInt("additiveMode") : -1;
    }

    public MachineEnergyContainer<TileEntityOilRefinery> getEnergyContainer() {
        return energyContainer;
    }

    public int getAdditiveBuffer() {
        return additiveBuffer;
    }

    public int getLastRate() {
        return lastRate;
    }

    @Nullable
    public Mode getMode() {
        return gasTank.isEmpty() ? null : Mode.of(gasTank.getType());
    }
}
