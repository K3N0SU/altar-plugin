package dev.k3nosu.altarplugin.util;

import org.bukkit.Color;

public final class ColorParser {
    private ColorParser() {
    }

    public static Color parse(String raw, Color fallback) {
        if (raw == null) {
            return fallback;
        }
        String hex = raw.trim();
        if (hex.startsWith("#")) {
            hex = hex.substring(1);
        }
        if (hex.length() != 6 && hex.length() != 8) {
            return fallback;
        }
        try {
            long value = Long.parseLong(hex, 16);
            if (hex.length() == 6) {
                return Color.fromRGB((int) (value & 0xFFFFFFL));
            }
            return Color.fromARGB((int) ((value >> 24) & 0xFF), (int) ((value >> 16) & 0xFF),
                    (int) ((value >> 8) & 0xFF), (int) (value & 0xFF));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
