package dev.kurai.uhc.world;

final class LegacyMath {

    static final float PI = 3.1415927F;

    private static final float[] SIN_TABLE = new float[65536];

    static {
        for (int i = 0; i < SIN_TABLE.length; i++) {
            SIN_TABLE[i] = (float) Math.sin(i * Math.PI * 2.0 / 65536.0);
        }
    }

    private LegacyMath() {
    }

    static float sin(final float value) {
        return SIN_TABLE[(int) (value * 10430.378F) & 0xFFFF];
    }

    static float cos(final float value) {
        return SIN_TABLE[(int) (value * 10430.378F + 16384.0F) & 0xFFFF];
    }

    static int floor(final double value) {
        final int truncated = (int) value;
        return value < truncated ? truncated - 1 : truncated;
    }
}
