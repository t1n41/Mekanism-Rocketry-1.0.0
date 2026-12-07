package pl.sternik.mekrocketry.common.oil;

import java.util.ArrayList;
import java.util.List;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeHasBounding;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;
import pl.sternik.mekrocketry.common.MRBlocks;

/**
 * Rafineria 5x3x3 (uklad jak w IE) skladana jak w Immersive Engineering: gracz stawia bloki wg schematu i klika kontroler Configuratorem.
 * Uklad lokalny: kontroler w (0,0,0) na srodku przedniej krawedzi, x+ = lewo (patrzac na front), z+ = do tylu.
 */
public final class RefineryStructure {

    public static final int MIN_X = -2, MAX_X = 2, HEIGHT = 3, DEPTH = 3;

    public enum Part {CONTROLLER, CASING, PIPE, AIR}

    private RefineryStructure() {
    }

    public static Part expected(int lx, int ly, int lz) {
        if (lx == 0 && ly == 0 && lz == 0) {
            return Part.CONTROLLER;
        }
        if (ly == 0) {
            return Part.CASING; // podstawa 5x3
        }
        if ((lx == 1 || lx == 2 || lx == -1 || lx == -2) && lz >= 1) {
            return Part.PIPE; // dwa zbiorniki 2x2x2
        }
        if (ly == 1 && lx == 0 && lz == 1) {
            return Part.CASING; // nagrzewnica miedzy zbiornikami
        }
        if (ly == 1 && lx == -2 && lz == 0) {
            return Part.CASING; // szafa sterownicza
        }
        return Part.AIR;
    }

    public static int count(Part part) {
        int n = 0;
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = MIN_X; x <= MAX_X; x++) {
                for (int z = 0; z < DEPTH; z++) {
                    if (expected(x, y, z) == part) {
                        n++;
                    }
                }
            }
        }
        return n;
    }

    public static BlockPos toWorld(BlockPos origin, Direction facing, int lx, int ly, int lz) {
        Direction left = facing.getClockWise(), back = facing.getOpposite();
        return origin.offset(left.getStepX() * lx + back.getStepX() * lz, ly, left.getStepZ() * lx + back.getStepZ() * lz);
    }

    /** wszystkie pozycje struktury oprocz kontrolera (= bounding blocki po zlozeniu) */
    public static void boundingPositions(BlockPos origin, Direction facing, java.util.stream.Stream.Builder<BlockPos> builder) {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = MIN_X; x <= MAX_X; x++) {
                for (int z = 0; z < DEPTH; z++) {
                    if (x != 0 || y != 0 || z != 0) {
                        builder.add(toWorld(origin, facing, x, y, z));
                    }
                }
            }
        }
    }

    private static boolean matches(BlockState state, Part part, Level level, BlockPos pos) {
        return switch (part) {
            case CONTROLLER -> state.is(MRBlocks.REFINERY_CONTROLLER.getBlock());
            case CASING -> state.is(mekanism.common.registries.MekanismBlocks.STEEL_CASING.getBlock());
            case PIPE -> state.is(MRBlocks.REFINERY_PIPE.getBlock());
            case AIR -> state.isAir() || state.canBeReplaced();
        };
    }

    private static Component partName(Part part) {
        return switch (part) {
            case CONTROLLER -> MRBlocks.REFINERY_CONTROLLER.getBlock().getName();
            case CASING -> mekanism.common.registries.MekanismBlocks.STEEL_CASING.getBlock().getName();
            case PIPE -> MRBlocks.REFINERY_PIPE.getBlock().getName();
            case AIR -> Component.literal("air");
        };
    }

    /** proba zlozenia; zwraca true jesli sie udalo */
    public static boolean tryForm(ServerLevel level, BlockPos controller, ServerPlayer player) {
        BlockState cs = level.getBlockState(controller);
        if (!cs.is(MRBlocks.REFINERY_CONTROLLER.getBlock())) {
            return false;
        }
        Direction facing = cs.getValue(BlockRefineryController.FACING);
        List<BlockPos> wrong = new ArrayList<>();
        Part firstPart = null;
        BlockPos firstPos = null;
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = MIN_X; x <= MAX_X; x++) {
                for (int z = 0; z < DEPTH; z++) {
                    BlockPos p = toWorld(controller, facing, x, y, z);
                    Part part = expected(x, y, z);
                    if (!matches(level.getBlockState(p), part, level, p)) {
                        wrong.add(p);
                        if (firstPart == null) {
                            firstPart = part;
                            firstPos = p;
                        }
                    }
                }
            }
        }
        if (!wrong.isEmpty()) {
            for (BlockPos p : wrong) {
                level.sendParticles(new DustParticleOptions(new Vector3f(1, 0.15F, 0.15F), 1.5F), p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0);
            }
            BlockPos fp = firstPos;
            Component expectedName = partName(firstPart);
            player.displayClientMessage(Component.literal("§cIncomplete refinery: " + wrong.size() + " wrong block(s). First: " + fp.getX() + " " + fp.getY() + " " + fp.getZ()
                  + " should be ").append(expectedName.copy().withStyle(net.minecraft.ChatFormatting.YELLOW)), false);
            return false;
        }
        // zlozenie: usun bloki skladowe, postaw rafinerie + bounding blocki
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = MIN_X; x <= MAX_X; x++) {
                for (int z = 0; z < DEPTH; z++) {
                    BlockPos p = toWorld(controller, facing, x, y, z);
                    if (expected(x, y, z) != Part.AIR) {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    }
                }
            }
        }
        BlockState formed = Attribute.setFacing(MRBlocks.OIL_REFINERY.getBlock().defaultBlockState(), facing);
        level.setBlock(controller, formed, Block.UPDATE_ALL);
        AttributeHasBounding bounding = Attribute.get(formed, AttributeHasBounding.class);
        if (bounding != null) {
            bounding.placeBoundingBlocks(level, controller, formed);
        }
        if (level.getBlockEntity(controller) instanceof TileEntityOilRefinery tile) {
            tile.getSecurity().setOwnerUUID(player.getUUID());
        }
        level.playSound(null, controller, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1, 0.8F);
        player.displayClientMessage(Component.literal("§aOil Refinery formed."), true);
        return true;
    }
}
