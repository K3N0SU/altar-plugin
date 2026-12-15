package dev.k3nosu.altarplugin.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import java.util.Locale;

public final class TitleColor {
    private static final String PROBE = "SAMPLE";

    private TitleColor() {
    }

    public static boolean isReset(String raw) {
        if (raw == null) {
            return false;
        }
        String lower = raw.trim().toLowerCase(Locale.ROOT);
        return lower.equals("default") || lower.equals("reset") || lower.equals("clear")
                || lower.equals("none") || lower.equals("skip");
    }

    public static String parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String input = raw.trim();
        String candidate;

        if (input.startsWith("<")) {
            candidate = input;
        } else if (input.contains(":")) {
            StringBuilder gradient = new StringBuilder("<gradient");
            for (String stop : input.split(":")) {
                if (stop.isBlank()) {
                    return null;
                }
                gradient.append(':').append(token(stop));
            }
            candidate = gradient.append('>').toString();
        } else {
            candidate = "<" + token(input) + ">";
        }

        return usable(candidate) ? candidate : null;
    }

    private static String token(String stop) {
        String value = stop.trim();
        if (value.startsWith("#")) {
            return value.toLowerCase(Locale.ROOT);
        }
        if (value.matches("(?i)[0-9a-f]{6}")) {
            return "#" + value.toLowerCase(Locale.ROOT);
        }
        return value.toLowerCase(Locale.ROOT);
    }

    private static boolean usable(String candidate) {
        try {
            Component rendered = MiniMessage.miniMessage().deserialize(candidate + PROBE);
            return PROBE.equals(PlainTextComponentSerializer.plainText().serialize(rendered));
        } catch (RuntimeException ignored) {
            return false;
        }
    }
}
