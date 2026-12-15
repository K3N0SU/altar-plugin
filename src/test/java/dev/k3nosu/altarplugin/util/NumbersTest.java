package dev.k3nosu.altarplugin.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NumbersTest {
    @Test
    void parsesPositiveRadii() {
        assertEquals(7.5D, Numbers.parseRadius("7.5", 5.0D));
        assertEquals(12.0D, Numbers.parseRadius(" 12 ", 5.0D));
    }

    @Test
    void rejectsInvalidRadii() {
        assertEquals(5.0D, Numbers.parseRadius("abc", 5.0D));
        assertEquals(5.0D, Numbers.parseRadius("-3", 5.0D));
        assertEquals(5.0D, Numbers.parseRadius("0", 5.0D));
        assertEquals(5.0D, Numbers.parseRadius("NaN", 5.0D));
        assertEquals(5.0D, Numbers.parseRadius("Infinity", 5.0D));
        assertEquals(5.0D, Numbers.parseRadius(null, 5.0D));
    }

    @Test
    void capsLargeRadii() {
        assertEquals(Numbers.MAX_RADIUS, Numbers.parseRadius("100000", 5.0D));
    }

    @Test
    void formatsWholeAndFractionalNumbers() {
        assertEquals("10", Numbers.format(10.0D));
        assertEquals("-3", Numbers.format(-3.0D));
        assertEquals("1.50", Numbers.format(1.5D));
        assertEquals("100.25", Numbers.format(100.25D));
    }
}
