package pl.sternik.mekrocketry.common.launchpad;

import earth.terrarium.adastra.common.blocks.LaunchPadBlock;
import earth.terrarium.adastra.common.entities.vehicles.Rocket;
import earth.terrarium.botarium.common.fluid.base.FluidHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LaunchPadBlockEntity extends BlockEntity {

    public static final TagKey<Fluid> FUEL = TagKey.create(Registries.FLUID, new ResourceLocation("ad_astra", "fuel"));
    private static final int FUEL_PER_TICK = 50;
    private static final int ENERGY_PER_TICK = 100_000;

    private final FluidTank tank = new FluidTank(16_000, fs -> fs.getFluid().is(FUEL)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final EnergyStorage energy = new EnergyStorage(16_000_000, Integer.MAX_VALUE, Integer.MAX_VALUE) {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            int r = super.receiveEnergy(maxReceive, simulate);
            if (r > 0 && !simulate) {
                setChanged();
            }
            return r;
        }
    };
    private LazyOptional<IFluidHandler> fluidCap = LazyOptional.of(() -> tank);
    private LazyOptional<EnergyStorage> energyCap = LazyOptional.of(() -> energy);

    public LaunchPadBlockEntity(BlockPos pos, BlockState state) {
        super(LaunchPadRegistry.PAD_TILE.get(), pos, state);
    }

    public FluidTank getTank() {
        return tank;
    }

    public EnergyStorage getEnergy() {
        return energy;
    }

    @Nullable
    private LaunchPadBlockEntity controller() {
        if (level == null) {
            return null;
        }
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof LaunchPadBlock pad)) {
            return null;
        }
        BlockPos c = pad.getController(state, worldPosition);
        if (c.equals(worldPosition)) {
            return this;
        }
        return level.getBlockEntity(c) instanceof LaunchPadBlockEntity be ? be : null;
    }

    void serverTick() {
        if (level == null) {
            return;
        }
        AABB area = new AABB(worldPosition).inflate(1, 0, 1).expandTowards(0, 3, 0);
        for (Rocket rocket : level.getEntitiesOfClass(Rocket.class, area)) {
            if (rocket.isLaunching() || rocket.hasLaunched()) {
                continue;
            }
            // fuel
            if (!tank.isEmpty()) {
                FluidStack offer = tank.getFluid();
                long accepted = rocket.fluidContainer().insertFluid(FluidHolder.of(offer.getFluid(), Math.min(FUEL_PER_TICK, offer.getAmount())), false);
                if (accepted > 0) {
                    tank.drain((int) accepted, IFluidHandler.FluidAction.EXECUTE);
                }
            }
            // energy
            long need = RocketPower.required(rocket) - RocketPower.stored(rocket);
            if (need > 0 && energy.getEnergyStored() > 0) {
                int move = energy.extractEnergy((int) Math.min(Math.min(need, ENERGY_PER_TICK), Integer.MAX_VALUE), false);
                RocketPower.set(rocket, RocketPower.stored(rocket) + move);
                setChanged();
            }
        }
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER || cap == ForgeCapabilities.ENERGY) {
            LaunchPadBlockEntity c = controller();
            if (c != null) {
                return cap == ForgeCapabilities.FLUID_HANDLER ? c.fluidCap.cast() : c.energyCap.cast();
            }
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidCap.invalidate();
        energyCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        fluidCap = LazyOptional.of(() -> tank);
        energyCap = LazyOptional.of(() -> energy);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Tank", tank.writeToNBT(new CompoundTag()));
        tag.putInt("Energy", energy.getEnergyStored());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tank.readFromNBT(tag.getCompound("Tank"));
        energy.deserializeNBT(net.minecraft.nbt.IntTag.valueOf(tag.getInt("Energy")));
    }
}
