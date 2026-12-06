package pl.sternik.mekrocketry.common.tank;

import com.jerry.meklm.common.tile.prefab.TileEntityLargeChemicalTank;
import java.lang.reflect.Field;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeTier;
import net.minecraft.world.level.block.Block;

final class TankTierHelper {

    private static Field TIER;

    private TankTierHelper() {
    }

    static com.jerry.meklm.common.tier.ILargeTankTier tierOf(Block block) {
        return (com.jerry.meklm.common.tier.ILargeTankTier) Attribute.get(block, AttributeTier.class).tier();
    }

    static void apply(TileEntityLargeChemicalTank<?> tile, Block block) {
        AttributeTier<?> attr = Attribute.get(block, AttributeTier.class);
        try {
            if (TIER == null) {
                TIER = TileEntityLargeChemicalTank.class.getDeclaredField("tier");
                TIER.setAccessible(true);
            }
            TIER.set(tile, attr.tier());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not set tank tier", e);
        }
    }
}
