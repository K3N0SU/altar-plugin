package dev.k3nosu.altarplugin.util;

import org.bukkit.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ColorParserTest {
    @Test
    void parsesRgbWithOrWithoutHash() {
        assertEquals(Color.fromRGB(0xFF, 0xAA, 0x00), ColorParser.parse("#FFAA00", Color.BLACK));
        assertEquals(Color.fromRGB(0x12, 0x34, 0x56), ColorParser.parse(" 123456 ", Color.BLACK));
    }

    @Test
    void parsesArgb() {
        Color color = ColorParser.parse("#40000000", Color.BLACK);
        assertEquals(0x40, color.getAlpha());
        assertEquals(0, color.getRed());
        assertEquals(Color.fromARGB(0x80, 0x11, 0x22, 0x33), ColorParser.parse("80112233", Color.BLACK));
    }

    @Test
    void fallsBackOnBadInput() {
        assertSame(Color.ORANGE, ColorParser.parse(null, Color.ORANGE));
        assertSame(Color.ORANGE, ColorParser.parse("orange", Color.ORANGE));
        assertSame(Color.ORANGE, ColorParser.parse("#FFF", Color.ORANGE));
        assertSame(Color.ORANGE, ColorParser.parse("#GGGGGG", Color.ORANGE));
        assertSame(Color.ORANGE, ColorParser.parse("#1234567", Color.ORANGE));
    }
}
