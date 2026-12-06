package pl.sternik.mekrocketry.common.tank;

import com.jerry.meklm.common.tile.TileEntityMidChemicalTank;
import mekanism.api.providers.IBlockProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityExtraMidChemicalTank extends TileEntityMidChemicalTank {

    public TileEntityExtraMidChemicalTank(IBlockProvider block, BlockPos pos, BlockState state) {
        super(block, pos, state);
    }

    @Override
    protected void presetVariables() {
        TankTierHelper.apply(this, getBlockType());
        chemicalTank = com.jerry.meklm.common.capabilities.chemical.LargeChemicalTankChemicalTank.create(TankTierHelper.tierOf(getBlockType()), this);
    }
}
