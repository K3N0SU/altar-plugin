package dev.k3nosu.altarplugin.util;

import dev.k3nosu.altarplugin.altar.RecipeIngredient;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public final class RecipeParser {
    private static final Pattern ENTRY = Pattern.compile("^([A-Za-z0-9_:]+)\\s*[xX*]?\\s*(\\d+)$");

    private static final int MAX_AMOUNT = 100_000;

    private RecipeParser() {
    }

    public record Result(List<RecipeIngredient> ingredients, String error) {
        public boolean ok() {
            return error == null;
        }

        static Result fail(String message) {
            return new Result(List.of(), message);
        }
    }

    public static Result parse(String input, int maxIngredients) {
        return parse(input, maxIngredients, material -> material.isItem() && !material.isAir());
    }

    static Result parse(String input, int maxIngredients, Predicate<Material> holdable) {
        if (input == null || input.isBlank()) {
            return Result.fail("The recipe cannot be empty.");
        }

        Map<Material, Integer> merged = new LinkedHashMap<>();
        for (String rawEntry : input.split(",")) {
            String entry = rawEntry.trim();
            if (entry.isEmpty()) {
                continue;
            }

            Matcher matcher = ENTRY.matcher(entry);
            if (!matcher.matches()) {
                return Result.fail("'" + entry + "' is not valid.");
            }

            String materialName = matcher.group(1);
            Material material = Material.matchMaterial(materialName);
            if (material == null) {
                return Result.fail("'" + materialName.toUpperCase(Locale.ROOT) + "' is not a Minecraft material.");
            }
            if (!holdable.test(material)) {
                return Result.fail("'" + material.name() + "' cannot be held in an inventory.");
            }

            int amount;
            try {
                amount = Integer.parseInt(matcher.group(2));
            } catch (NumberFormatException ignored) {
                return Result.fail("'" + matcher.group(2) + "' is not a valid amount.");
            }
            if (amount <= 0) {
                return Result.fail("The amount for " + material.name() + " must be at least 1.");
            }

            int total = merged.getOrDefault(material, 0) + amount;
            if (total > MAX_AMOUNT) {
                return Result.fail("The amount for " + material.name() + " is too large (max " + MAX_AMOUNT + ").");
            }
            merged.put(material, total);
        }

        if (merged.isEmpty()) {
            return Result.fail("The recipe cannot be empty.");
        }
        if (merged.size() > maxIngredients) {
            return Result.fail("A recipe can have at most " + maxIngredients + " different items.");
        }

        List<RecipeIngredient> ingredients = new ArrayList<>(merged.size());
        merged.forEach((material, amount) -> ingredients.add(new RecipeIngredient(material, amount)));
        return new Result(List.copyOf(ingredients), null);
    }

    public static String describe(List<RecipeIngredient> ingredients) {
        StringBuilder out = new StringBuilder();
        for (RecipeIngredient ingredient : ingredients) {
            if (out.length() > 0) {
                out.append(", ");
            }
            out.append(ingredient.serialize());
        }
        return out.toString();
    }
}
