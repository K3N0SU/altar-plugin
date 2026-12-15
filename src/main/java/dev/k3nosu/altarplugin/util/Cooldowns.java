package dev.k3nosu.altarplugin.util;

public final class Cooldowns {
    public static final long MAX_SECONDS = 315_360_000L;

    private Cooldowns() {
    }

    public static long clampSeconds(long seconds) {
        return Math.max(0L, Math.min(MAX_SECONDS, seconds));
    }

    public static long expiresAt(long nowMillis, long seconds) {
        return nowMillis + clampSeconds(seconds) * 1000L;
    }

    public static boolean active(long untilMillis, long nowMillis) {
        return untilMillis > nowMillis;
    }

    public static long remainingSeconds(long untilMillis, long nowMillis) {
        long millis = untilMillis - nowMillis;
        return millis <= 0L ? 0L : (millis + 999L) / 1000L;
    }
}
