package pl.sternik.mekrocketry.common.launchpad;

import earth.terrarium.adastra.common.blocks.LaunchPadBlock;
import earth.terrarium.adastra.common.blocks.properties.LaunchPadPartProperty;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Ad Astra launch pad with Mekanism fuel (orange) and energy (green) ports. Rockets are fuelled and charged only here. */
public class MekLaunchPadBlock extends LaunchPadBlock implements EntityBlock {

    public MekLaunchPadBlock(Properties props) {
        super(props);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LaunchPadBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || state.getValue(PART) != LaunchPadPartProperty.CENTER || type != LaunchPadRegistry.PAD_TILE.get()) {
            return null;
        }
        return (l, p, s, be) -> ((LaunchPadBlockEntity) be).serverTick();
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!player.getItemInHand(hand).isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level.getBlockEntity(getController(state, pos)) instanceof LaunchPadBlockEntity pad) {
            player.displayClientMessage(Component.literal(String.format("Fuel: %,d / %,d mB   Energy: %,d / %,d FE",
                  pad.getTank().getFluidAmount(), pad.getTank().getCapacity(), pad.getEnergy().getEnergyStored(), pad.getEnergy().getMaxEnergyStored()))
                  .withStyle(ChatFormatting.GRAY), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, java.util.List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Fuel the rocket through the orange port, charge it through the green port.").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Energy to launch: 250 kFE / 1 MFE / 4 MFE / 16 MFE (tier 1-4)").withStyle(ChatFormatting.GRAY));
    }
}
