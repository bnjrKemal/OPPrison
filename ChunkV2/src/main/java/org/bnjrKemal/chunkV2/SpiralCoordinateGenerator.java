package org.bnjrKemal.chunkV2;

public class SpiralCoordinateGenerator {

    public static int[] getSpiralCoordinates(int index) {
        int x = 0, z = 0;
        int dx = 0, dz = -1;

        for (int i = 0; i < index; i++) {
            if (x == z || (x < 0 && x == -z) || (x > 0 && x == 1 - z)) {
                int temp = dx;
                dx = -dz;
                dz = temp;
            }
            x += dx;
            z += dz;
        }

        return new int[] { x, z };
    }
}
