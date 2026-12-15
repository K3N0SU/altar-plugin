package dev.k3nosu.altarplugin.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Display;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class TextTest {
    @Test
    void prettyEnumTitleCasesWords() {
        assertEquals("Redstone Block", Text.prettyEnum("REDSTONE_BLOCK"));
        assertEquals("Netherite Sword", Text.prettyEnum("netherite_sword"));
        assertEquals("Stone", Text.prettyEnum("STONE"));
        assertEquals("A B", Text.prettyEnum("_A__B_"));
        assertEquals("___", Text.prettyEnum("___"));
    }

    @Test
    void formatsDurations() {
        assertEquals("0s", Text.formatDuration(0));
        assertEquals("0s", Text.formatDuration(-5));
        assertEquals("59s", Text.formatDuration(59));
        assertEquals("1m 0s", Text.formatDuration(60));
        assertEquals("30m 0s", Text.formatDuration(1800));
        assertEquals("1h 0m 0s", Text.formatDuration(3600));
        assertEquals("2h 3m 4s", Text.formatDuration(2 * 3600 + 3 * 60 + 4));
    }

    @Test
    void enumOfIsLenientWithFallback() {
        assertEquals(Display.Billboard.CENTER, Text.enumOf(Display.Billboard.class, " center ", Display.Billboard.FIXED));
        assertSame(Display.Billboard.FIXED, Text.enumOf(Display.Billboard.class, "sideways", Display.Billboard.FIXED));
        assertSame(Display.Billboard.FIXED, Text.enumOf(Display.Billboard.class, null, Display.Billboard.FIXED));
    }

    @Test
    void miniMessageDisablesItalicByDefault() {
        Component component = Text.mm("<red>Hello");
        assertEquals("Hello", Text.plain(component));
        assertEquals(TextDecoration.State.FALSE, component.decoration(TextDecoration.ITALIC));
        assertEquals(Component.empty(), Text.mm(null));
        assertEquals(Component.empty(), Text.mm(""));
    }

    @Test
    void stripColorRemovesColoursButKeepsStyle() {
        Component source = Component.text("Blade", NamedTextColor.RED, TextDecoration.BOLD)
                .append(Component.text(" of ", TextColor.color(0x123456)))
                .append(Component.text("Testing").append(Component.text("!", NamedTextColor.GOLD)));
        Component stripped = Text.stripColor(source);
        assertNull(stripped.color());
        assertEquals(TextDecoration.State.TRUE, stripped.decoration(TextDecoration.BOLD));
        assertNull(stripped.children().get(0).color());
        assertNull(stripped.children().get(1).children().get(0).color());
        assertEquals(Text.plain(source), Text.plain(stripped));
    }

    @Test
    void legacyKeepsHexColours() {
        String legacy = Text.legacy(Text.mm("<#ff8800>Hot"));
        assertEquals("§x§f§f§8§8§0§0Hot", legacy);
    }
}
