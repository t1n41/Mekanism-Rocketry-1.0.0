package pl.sternik.mekrocketry.common.launchpad;

import earth.terrarium.adastra.common.entities.vehicles.Rocket;

/** Energy a rocket needs to launch, kept in the rocket's persistent data. */
public final class RocketPower {

    public static final String KEY = "mekanism_rocketry_energy";

    private RocketPower() {
    }

    public static long required(Rocket rocket) {
        return 250_000L << (2 * (Math.max(1, Math.min(4, rocket.tier())) - 1));
    }

    public static long stored(Rocket rocket) {
        return rocket.getPersistentData().getLong(KEY);
    }

    public static void set(Rocket rocket, long energy) {
        rocket.getPersistentData().putLong(KEY, Math.max(0, energy));
    }
}
