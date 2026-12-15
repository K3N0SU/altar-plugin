package dev.k3nosu.altarplugin.util;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TitleColorTest {
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "red|<red>",
            "  GOLD  |<gold>",
            "#FF5555|<#ff5555>",
            "ff5555|<#ff5555>",
            "#ff5555:#aa0000|<gradient:#ff5555:#aa0000>",
            "gold:red:dark_red|<gradient:gold:red:dark_red>",
            "ff5555:aa0000|<gradient:#ff5555:#aa0000>",
            "rainbow|<rainbow>",
            "<gradient:#00ff87:#0068ff>|<gradient:#00ff87:#0068ff>"
    })
    void parsesSupportedInputs(String input, String expected) {
        assertEquals(expected, TitleColor.parse(input));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "notacolour", "#zzzzzz", "red:", ":red", "red::blue", "<bogus>", "hello world"})
    void rejectsUnusableInputs(String input) {
        assertNull(TitleColor.parse(input));
    }

    @ParameterizedTest
    @ValueSource(strings = {"default", "RESET", " clear ", "none", "skip"})
    void recognisesResetWords(String input) {
        assertTrue(TitleColor.isReset(input));
    }

    @ParameterizedTest
    @ValueSource(strings = {"red", "defaults", ""})
    void otherWordsAreNotResets(String input) {
        assertFalse(TitleColor.isReset(input));
        assertFalse(TitleColor.isReset(null));
    }
}
