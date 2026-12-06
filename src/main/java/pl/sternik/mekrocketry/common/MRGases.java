package pl.sternik.mekrocketry.common;

import mekanism.api.chemical.gas.Gas;
import mekanism.common.registration.impl.GasDeferredRegister;
import mekanism.common.registration.impl.GasRegistryObject;
import pl.sternik.mekrocketry.MekRocketry;

/** Lancuch paliwa rakietowego: ropa -> crude oil (gaz) -> naphtha -> hydrotreated naphtha (-> oxygenated propellant) -> rafineria */
public class MRGases {

    private MRGases() {
    }

    public static final GasDeferredRegister GASES = new GasDeferredRegister(MekRocketry.MODID);

    public static final GasRegistryObject<Gas> CRUDE_OIL = GASES.register("crude_oil", 0x2B2118);
    public static final GasRegistryObject<Gas> NAPHTHA = GASES.register("naphtha", 0x8A5A2B);
    public static final GasRegistryObject<Gas> HYDROTREATED_NAPHTHA = GASES.register("hydrotreated_naphtha", 0xD9B45A);
    public static final GasRegistryObject<Gas> FUEL_BLEND = GASES.register("rocket_fuel_blend", 0xC98A2E);
    public static final GasRegistryObject<Gas> OXYGENATED_PROPELLANT = GASES.register("oxygenated_propellant", 0x7FC8F0);
}
