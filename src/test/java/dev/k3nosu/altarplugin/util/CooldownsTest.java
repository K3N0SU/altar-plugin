package dev.k3nosu.altarplugin.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CooldownsTest {
    private static final long NOW = 1_700_000_000_000L;

    @Test
    void expiryIsNowPlusSeconds() {
        assertEquals(NOW + 1_800_000L, Cooldowns.expiresAt(NOW, 1800));
        assertEquals(NOW, Cooldowns.expiresAt(NOW, 0));
        assertEquals(NOW, Cooldowns.expiresAt(NOW, -10));
    }

    @Test
    void hugeCooldownsDoNotOverflow() {
        long until = Cooldowns.expiresAt(NOW, Long.MAX_VALUE);
        assertTrue(until > NOW);
        assertEquals(NOW + Cooldowns.MAX_SECONDS * 1000L, until);
    }

    @Test
    void activeOnlyBeforeExpiry() {
        assertTrue(Cooldowns.active(NOW + 1, NOW));
        assertFalse(Cooldowns.active(NOW, NOW));
        assertFalse(Cooldowns.active(0L, NOW));
    }

    @Test
    void remainingSecondsRoundsUp() {
        assertEquals(0L, Cooldowns.remainingSeconds(NOW - 5000, NOW));
        assertEquals(0L, Cooldowns.remainingSeconds(NOW, NOW));
        assertEquals(1L, Cooldowns.remainingSeconds(NOW + 1, NOW));
        assertEquals(1L, Cooldowns.remainingSeconds(NOW + 1000, NOW));
        assertEquals(2L, Cooldowns.remainingSeconds(NOW + 1001, NOW));
        assertEquals(1800L, Cooldowns.remainingSeconds(Cooldowns.expiresAt(NOW, 1800), NOW));
    }
}
