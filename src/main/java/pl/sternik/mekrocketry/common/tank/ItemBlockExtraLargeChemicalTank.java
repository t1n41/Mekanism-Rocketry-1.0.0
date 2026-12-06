package pl.sternik.mekrocketry.common.tank;

import com.jerry.meklm.common.item.block.ItemBlockLargeChemicalTank;
import com.jerry.meklm.common.tile.prefab.TileEntityLargeChemicalTank;
import java.util.List;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeTier;
import mekanism.common.block.prefab.BlockTile.BlockTileModel;
import mekanism.common.content.blocktype.Machine;
import mekanism.common.util.text.TextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class ItemBlockExtraLargeChemicalTank<TILE extends TileEntityLargeChemicalTank<?>> extends ItemBlockLargeChemicalTank<TILE> {

    public ItemBlockExtraLargeChemicalTank(BlockTileModel<TILE, Machine<TILE>> block) {
        super(block);
    }

    public ExtraLargeTankTier getTier() {
        return (ExtraLargeTankTier) Attribute.get(getBlock(), AttributeTier.class).tier();
    }

    @Override
    public Component getName(ItemStack stack) {
        ChatFormatting color = switch (getTier().tierName) {
            case "absolute" -> ChatFormatting.YELLOW;
            case "supreme" -> ChatFormatting.RED;
            case "cosmic" -> ChatFormatting.LIGHT_PURPLE;
            default -> ChatFormatting.GREEN;
        };
        return Component.translatable(getDescriptionId(stack)).withStyle(color);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag flag) {
        ExtraLargeTankTier tier = getTier();
        tooltip.add(Component.literal("Capacity: ").withStyle(ChatFormatting.BLUE)
              .append(Component.literal(TextUtils.format(tier.getStorage()) + " mB").withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("Output: ").withStyle(ChatFormatting.BLUE)
              .append(Component.literal(TextUtils.format(tier.getOutput()) + " mB/t").withStyle(ChatFormatting.GRAY)));
        super.appendHoverText(stack, world, tooltip, flag);
    }
}
