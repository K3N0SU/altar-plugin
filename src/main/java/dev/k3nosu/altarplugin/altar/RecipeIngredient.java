package dev.k3nosu.altarplugin.altar;

import dev.k3nosu.altarplugin.util.Text;
import org.bukkit.Material;

public record RecipeIngredient(Material material, int amount) {
    public String serialize() {
        return material.name() + " x" + amount;
    }

    public String displayName(boolean pretty) {
        return pretty ? Text.prettyEnum(material.name()) : material.name();
    }
}
