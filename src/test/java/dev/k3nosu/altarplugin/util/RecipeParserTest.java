package dev.k3nosu.altarplugin.util;

import dev.k3nosu.altarplugin.altar.RecipeIngredient;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecipeParserTest {
    private static final Set<Material> NOT_HOLDABLE = Set.of(Material.AIR, Material.WATER, Material.FIRE);
    private static final Predicate<Material> HOLDABLE = material -> !NOT_HOLDABLE.contains(material);

    private static RecipeParser.Result parse(String input) {
        return RecipeParser.parse(input, 9, HOLDABLE);
    }

    @Test
    void parsesTheDocumentedFormat() {
        RecipeParser.Result result = parse("REDSTONE_BLOCK x10, DIAMOND_BLOCK x10");
        assertTrue(result.ok());
        assertNull(result.error());
        assertEquals(List.of(
                new RecipeIngredient(Material.REDSTONE_BLOCK, 10),
                new RecipeIngredient(Material.DIAMOND_BLOCK, 10)), result.ingredients());
    }

    @Test
    void acceptsLenientSeparatorsAndCase() {
        RecipeParser.Result result = parse("stone 4,  minecraft:dirt *2 , GOLD_INGOT X1");
        assertTrue(result.ok(), result.error());
        assertEquals(List.of(
                new RecipeIngredient(Material.STONE, 4),
                new RecipeIngredient(Material.DIRT, 2),
                new RecipeIngredient(Material.GOLD_INGOT, 1)), result.ingredients());
    }

    @Test
    void mergesDuplicatesInFirstSeenOrder() {
        RecipeParser.Result result = parse("STONE x5, DIRT x1, stone x3");
        assertTrue(result.ok());
        assertEquals(List.of(
                new RecipeIngredient(Material.STONE, 8),
                new RecipeIngredient(Material.DIRT, 1)), result.ingredients());
    }

    @Test
    void skipsEmptyEntries() {
        RecipeParser.Result result = parse(",STONE x1,,");
        assertTrue(result.ok());
        assertEquals(1, result.ingredients().size());
    }

    @Test
    void rejectsEmptyInput() {
        assertFalse(parse(null).ok());
        assertFalse(parse("   ").ok());
        assertFalse(parse(", ,").ok());
    }

    @Test
    void rejectsMalformedEntries() {
        RecipeParser.Result result = parse("STONE x, DIRT x2");
        assertFalse(result.ok());
        assertEquals("'STONE x' is not valid.", result.error());
        assertFalse(parse("x10 STONE").ok());
        assertFalse(parse("STONE x-1").ok());
    }

    @Test
    void rejectsUnknownMaterials() {
        RecipeParser.Result result = parse("not_a_block x1");
        assertFalse(result.ok());
        assertEquals("'NOT_A_BLOCK' is not a Minecraft material.", result.error());
    }

    @Test
    void rejectsMaterialsThatCannotBeHeld() {
        RecipeParser.Result result = parse("WATER x1");
        assertFalse(result.ok());
        assertEquals("'WATER' cannot be held in an inventory.", result.error());
    }

    @Test
    void rejectsZeroAndOverflowingAmounts() {
        assertFalse(parse("STONE x0").ok());
        assertFalse(parse("STONE x99999999999").ok());
        assertFalse(parse("STONE x100001").ok());
        assertTrue(parse("STONE x100000").ok());
        assertFalse(parse("STONE x60000, STONE x50000").ok());
    }

    @Test
    void enforcesTheIngredientLimit() {
        RecipeParser.Result result = RecipeParser.parse("STONE x1, DIRT x1, SAND x1", 2, HOLDABLE);
        assertFalse(result.ok());
        assertEquals("A recipe can have at most 2 different items.", result.error());
        assertTrue(RecipeParser.parse("STONE x1, stone x1, DIRT x1", 2, HOLDABLE).ok());
    }

    @Test
    void describeRoundTrips() {
        RecipeParser.Result result = parse("redstone_block 10, DIAMOND_BLOCK x3");
        String described = RecipeParser.describe(result.ingredients());
        assertEquals("REDSTONE_BLOCK x10, DIAMOND_BLOCK x3", described);
        assertEquals(result.ingredients(), parse(described).ingredients());
    }

    @Test
    void ingredientDisplayNames() {
        RecipeIngredient ingredient = new RecipeIngredient(Material.REDSTONE_BLOCK, 10);
        assertEquals("REDSTONE_BLOCK x10", ingredient.serialize());
        assertEquals("Redstone Block", ingredient.displayName(true));
        assertEquals("REDSTONE_BLOCK", ingredient.displayName(false));
    }
}
