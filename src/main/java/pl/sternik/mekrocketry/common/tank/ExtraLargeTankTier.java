package pl.sternik.mekrocketry.common.tank;

import com.jerry.meklm.common.tier.ILargeTankTier;
import com.jerry.meklm.common.tier.MaxChemicalTankTier;
import com.jerry.meklm.common.tier.MidChemicalTankTier;
import java.util.Locale;
import mekanism.api.tier.BaseTier;

/** Tiery Mekanism Extras dla tankow Mid/Max z More Machine. Pojemnosc = Ultimate z More Machine x mnoznik Extras (x16, potem x8 na tier). */
public enum ExtraLargeTankTier implements ILargeTankTier {
    ABSOLUTE_MID("absolute", false, 16), SUPREME_MID("supreme", false, 128), COSMIC_MID("cosmic", false, 1024), INFINITE_MID("infinite", false, 8192),
    ABSOLUTE_MAX("absolute", true, 16), SUPREME_MAX("supreme", true, 128), COSMIC_MAX("cosmic", true, 1024), INFINITE_MAX("infinite", true, 8192);

    public final String tierName;
    public final boolean max;
    private final long mult;

    ExtraLargeTankTier(String tierName, boolean max, long mult) {
        this.tierName = tierName;
        this.max = max;
        this.mult = mult;
    }

    private ILargeTankTier base() {
        return max ? MaxChemicalTankTier.ULTIMATE : MidChemicalTankTier.ULTIMATE;
    }

    public String registryName() {
        return tierName + (max ? "_max" : "_mid") + "_chemical_tank";
    }

    @Override
    public long getStorage() {
        return base().getStorage() * mult;
    }

    @Override
    public long getOutput() {
        return base().getOutput() * mult;
    }

    @Override
    public String type() {
        return base().type();
    }

    @Override
    public BaseTier getBaseTier() {
        return BaseTier.ULTIMATE;
    }

    public String getSimpleName() {
        return tierName.substring(0, 1).toUpperCase(Locale.ROOT) + tierName.substring(1);
    }
}
