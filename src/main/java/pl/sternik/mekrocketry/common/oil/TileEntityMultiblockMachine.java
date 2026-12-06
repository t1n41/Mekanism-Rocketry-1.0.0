package pl.sternik.mekrocketry.common.oil;

import java.util.ArrayList;
import java.util.List;
import mekanism.common.integration.energy.EnergyCompatUtils;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.interfaces.IBoundingBlock;
import mekanism.common.capabilities.Capabilities;
import mekanism.api.providers.IBlockProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Maszyna wieloblokowa (jak Digital Miner): glowny blok na dole w srodku, reszta to bounding blocki Mekanisma.
 * Porty (energia/plyny/gaz/przedmioty) sa tylko w wybranych miejscach obudowy.
 * Uklad lokalny: x+ = lewa strona patrzac na front maszyny, z+ = tyl, y+ = gora.
 */
public abstract class TileEntityMultiblockMachine extends TileEntityMekanism implements IBoundingBlock {

    public enum PortType {ENERGY, FLUID, GAS, ITEM}

    public record Port(PortType type, int lx, int ly, int lz, LocalSide side) {
    }

    public enum LocalSide {LEFT, RIGHT, BACK, FRONT, UP, DOWN}

    private final int radius, height;

    protected TileEntityMultiblockMachine(IBlockProvider block, BlockPos pos, BlockState state, int radius, int height) {
        super(block, pos, state);
        this.radius = radius;
        this.height = height;
    }

    protected abstract List<Port> getPorts();

    public Direction toWorld(LocalSide side) {
        Direction facing = getDirection();
        return switch (side) {
            case LEFT -> facing.getClockWise();
            case RIGHT -> facing.getCounterClockWise();
            case BACK -> facing.getOpposite();
            case FRONT -> facing;
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
        };
    }

    public Vec3i toWorld(int lx, int ly, int lz) {
        Direction left = toWorld(LocalSide.LEFT), back = toWorld(LocalSide.BACK);
        return new Vec3i(left.getStepX() * lx + back.getStepX() * lz, ly, left.getStepZ() * lx + back.getStepZ() * lz);
    }

    private static PortType typeOf(Capability<?> cap) {
        if (EnergyCompatUtils.isEnergyCapability(cap)) {
            return PortType.ENERGY;
        } else if (cap == ForgeCapabilities.FLUID_HANDLER) {
            return PortType.FLUID;
        } else if (cap == Capabilities.GAS_HANDLER) {
            return PortType.GAS;
        } else if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return PortType.ITEM;
        }
        return null;
    }

    public boolean isPort(PortType type, Direction side, Vec3i offset) {
        for (Port p : getPorts()) {
            if (p.type() == type && toWorld(p.lx(), p.ly(), p.lz()).equals(offset) && toWorld(p.side()) == side) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isOffsetCapabilityDisabled(@NotNull Capability<?> capability, Direction side, @NotNull Vec3i offset) {
        PortType type = typeOf(capability);
        if (type != null) {
            return !isPort(type, side, offset);
        }
        return IBoundingBlock.super.isOffsetCapabilityDisabled(capability, side, offset);
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getOffsetCapabilityIfEnabled(@NotNull Capability<T> capability, Direction side, @NotNull Vec3i offset) {
        return getCapability(capability, side);
    }

    /** sasiad za portem danego typu (do wypychania) */
    protected List<BlockEntity> neighboursOfPorts(PortType type, List<Direction> sidesOut) {
        List<BlockEntity> list = new ArrayList<>();
        if (level == null) {
            return list;
        }
        for (Port p : getPorts()) {
            if (p.type() != type) {
                continue;
            }
            Direction side = toWorld(p.side());
            BlockPos target = worldPosition.offset(toWorld(p.lx(), p.ly(), p.lz())).relative(side);
            if (!level.isLoaded(target)) {
                continue;
            }
            BlockEntity be = level.getBlockEntity(target);
            if (be != null) {
                list.add(be);
                sidesOut.add(side.getOpposite());
            }
        }
        return list;
    }

    /** wypycha gaz z bufora do sasiada za wskazanym miejscem obudowy */
    protected void pushGasAt(mekanism.api.chemical.gas.IGasTank tank, int lx, int ly, int lz, LocalSide localSide) {
        if (level == null || tank.isEmpty()) {
            return;
        }
        Direction side = toWorld(localSide);
        BlockPos target = worldPosition.offset(toWorld(lx, ly, lz)).relative(side);
        if (!level.isLoaded(target)) {
            return;
        }
        BlockEntity be = level.getBlockEntity(target);
        if (be == null) {
            return;
        }
        be.getCapability(Capabilities.GAS_HANDLER, side.getOpposite()).ifPresent(h -> {
            mekanism.api.chemical.gas.GasStack offer = tank.getStack().copy();
            offer.setAmount(Math.min(offer.getAmount(), 1000));
            mekanism.api.chemical.gas.GasStack rest = h.insertChemical(offer, mekanism.api.Action.EXECUTE);
            long moved = offer.getAmount() - rest.getAmount();
            if (moved > 0) {
                tank.extract(moved, mekanism.api.Action.EXECUTE, mekanism.api.AutomationType.INTERNAL);
            }
        });
    }

    /** wypycha plyn z bufora do sasiada za wskazanym miejscem obudowy */
    protected void pushFluidAt(mekanism.common.capabilities.fluid.BasicFluidTank tank, int lx, int ly, int lz, LocalSide localSide) {
        if (level == null || tank.isEmpty()) {
            return;
        }
        Direction side = toWorld(localSide);
        BlockPos target = worldPosition.offset(toWorld(lx, ly, lz)).relative(side);
        if (!level.isLoaded(target)) {
            return;
        }
        BlockEntity be = level.getBlockEntity(target);
        if (be == null) {
            return;
        }
        be.getCapability(ForgeCapabilities.FLUID_HANDLER, side.getOpposite()).ifPresent(h -> {
            net.minecraftforge.fluids.FluidStack offer = tank.getFluid().copy();
            offer.setAmount(Math.min(offer.getAmount(), 1000));
            int filled = h.fill(offer, net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
            if (filled > 0) {
                tank.extract(filled, mekanism.api.Action.EXECUTE, mekanism.api.AutomationType.INTERNAL);
            }
        });
    }

    @NotNull
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.offset(-radius, 0, -radius), worldPosition.offset(radius + 1, height, radius + 1));
    }

    public int getMultiblockRadius() {
        return radius;
    }

    public int getMultiblockHeight() {
        return height;
    }

    @Nullable
    protected static net.minecraft.world.level.material.Fluid fluid(String id) {
        return net.minecraftforge.registries.ForgeRegistries.FLUIDS.getValue(new net.minecraft.resources.ResourceLocation(id));
    }
}
