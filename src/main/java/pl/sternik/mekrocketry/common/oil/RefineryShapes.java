package pl.sternik.mekrocketry.common.oil;

import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** wygenerowane przez rocketry/ - ksztalt kolizji rafinerii 5x3x3 (px, uklad modelu: x+ = lewo, z+ = tyl) */
public final class RefineryShapes {

    private static final double[][] BOXES = {
        {-31, 2, 1, 47, 10, 47},
        {18, 10, 17, 46, 44, 45},
        {17, 10, 16, 20, 45, 19},
        {44, 10, 16, 47, 45, 19},
        {17, 10, 43, 20, 45, 46},
        {44, 10, 43, 47, 45, 46},
        {-30, 10, 17, -2, 44, 45},
        {-31, 10, 16, -28, 45, 19},
        {-4, 10, 16, -1, 45, 19},
        {-31, 10, 43, -28, 45, 46},
        {-4, 10, 43, -1, 45, 46},
        {-1, 10, 17, 17, 38, 45},
        {-1.5, 18, 22, 17.5, 23, 40},
        {-1.5, 30, 22, 17.5, 35, 40},
        {-14, 10, 3, 30, 18, 13},
        {-7, 18, 8, -5, 21, 10},
        {-13, 21, 7, 1, 31, 9},
        {7, 18, 8, 9, 21, 10},
        {1, 21, 7, 15, 31, 9},
        {21, 18, 8, 23, 21, 10},
        {15, 21, 7, 29, 31, 9},
        {-30, 10, 2, -16, 34, 14},
        {-24, 34, 7, -22, 36, 9}
    };

    /** indeks: kierunek.ordinal() - 2 (NORTH, SOUTH, WEST, EAST) */
    public static final VoxelShape[] SHAPES = {build(0), build(180), build(270), build(90)};

    private static VoxelShape build(int rot) {
        VoxelShape s = Shapes.empty();
        for (double[] b : BOXES) {
            double x0 = b[0], y0 = b[1], z0 = b[2], x1 = b[3], y1 = b[4], z1 = b[5];
            double wx0, wx1, wz0, wz1;
            switch (rot) {
                case 90 -> { wx0 = 16 - z1; wx1 = 16 - z0; wz0 = x0; wz1 = x1; }
                case 180 -> { wx0 = 16 - x1; wx1 = 16 - x0; wz0 = 16 - z1; wz1 = 16 - z0; }
                case 270 -> { wx0 = z0; wx1 = z1; wz0 = 16 - x1; wz1 = 16 - x0; }
                default -> { wx0 = x0; wx1 = x1; wz0 = z0; wz1 = z1; }
            }
            s = Shapes.or(s, Shapes.box(wx0 / 16, y0 / 16, wz0 / 16, wx1 / 16, y1 / 16, wz1 / 16));
        }
        return s.optimize();
    }

    private RefineryShapes() {
    }
}
