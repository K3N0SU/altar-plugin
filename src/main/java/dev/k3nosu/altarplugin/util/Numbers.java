package dev.k3nosu.altarplugin.util;

import java.util.Locale;

public final class Numbers {
    public static final double MAX_RADIUS = 256.0D;

    private Numbers() {
    }

    public static double parseRadius(String raw, double fallback) {
        if (raw == null) {
            return fallback;
        }
        double value;
        try {
            value = Double.parseDouble(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
        if (!Double.isFinite(value) || value <= 0.0D) {
            return fallback;
        }
        return Math.min(MAX_RADIUS, value);
    }

    public static String format(double value) {
        return value == Math.floor(value) && !Double.isInfinite(value)
                ? String.valueOf((long) value)
                : String.format(Locale.ROOT, "%.2f", value);
    }
}
