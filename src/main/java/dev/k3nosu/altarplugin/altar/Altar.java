package dev.k3nosu.altarplugin.altar;

import dev.k3nosu.altarplugin.util.Text;
import net.kyori.adventure.text.Component;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Locale;

public final class Altar {
    private final String id;
    private final String name;
    private final ItemStack result;
    private final List<RecipeIngredient> recipe;
    private long cooldownSeconds;
    private String titleColor;

    public Altar(String name, ItemStack result, List<RecipeIngredient> recipe, long cooldownSeconds,
                 String titleColor) {
        this.id = key(name);
        this.name = name;
        this.result = result.clone();
        this.recipe = List.copyOf(recipe);
        this.cooldownSeconds = cooldownSeconds;
        this.titleColor = titleColor;
    }

    public static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public ItemStack result() {
        return result.clone();
    }

    public Component resultName(boolean pretty) {
        ItemMeta meta = result.getItemMeta();
        if (meta != null && meta.hasDisplayName()) {
            Component custom = meta.displayName();
            if (custom != null) {
                return custom;
            }
        }
        String type = result.getType().name();
        return Component.text(pretty ? Text.prettyEnum(type) : type);
    }

    public Component titleName(boolean pretty, boolean keepItemNameColors) {
        Component name = resultName(pretty);
        return keepItemNameColors ? name : Text.stripColor(name);
    }

    public List<RecipeIngredient> recipe() {
        return recipe;
    }

    public long rawCooldownSeconds() {
        return cooldownSeconds;
    }

    public void rawCooldownSeconds(long cooldownSeconds) {
        this.cooldownSeconds = cooldownSeconds;
    }

    public long cooldownSeconds(long fallback) {
        return cooldownSeconds < 0 ? fallback : cooldownSeconds;
    }

    public String rawTitleColor() {
        return titleColor;
    }

    public void rawTitleColor(String titleColor) {
        this.titleColor = titleColor;
    }

    public String titleColor(String fallback) {
        return titleColor == null ? fallback : titleColor;
    }
}
