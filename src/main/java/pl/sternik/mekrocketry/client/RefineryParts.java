package pl.sternik.mekrocketry.client;

import java.util.List;

/** wygenerowane przez rocketry/oilmodels6.py - czesci modelu: rafineria 5x3x3 */
public final class RefineryParts {

    public record Part(String name, int x, int y, int z, boolean hasActive) {
    }

    public static final List<Part> PARTS = List.of(
        new Part("oil_refinery_part_0", -2, 1, -1, true),
        new Part("oil_refinery_part_1", -2, 1, 1, false),
        new Part("oil_refinery_part_2", -2, 1, 2, false),
        new Part("oil_refinery_part_3", -2, 2, -1, false),
        new Part("oil_refinery_part_4", -2, 2, 1, false),
        new Part("oil_refinery_part_5", 1, 1, -1, true),
        new Part("oil_refinery_part_6", 1, 1, 1, false),
        new Part("oil_refinery_part_7", 1, 1, 2, false),
        new Part("oil_refinery_part_8", 1, 2, 1, false),
        new Part("oil_refinery_part_9", 2, 1, -1, false),
        new Part("oil_refinery_part_10", 2, 1, 1, false),
        new Part("oil_refinery_part_11", 2, 1, 2, false)
    );

    private RefineryParts() {
    }
}
