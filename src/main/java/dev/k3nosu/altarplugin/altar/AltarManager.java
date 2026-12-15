package dev.k3nosu.altarplugin.altar;

import dev.k3nosu.altarplugin.AltarPlugin;
import dev.k3nosu.altarplugin.util.ItemSerialization;
import dev.k3nosu.altarplugin.util.RecipeParser;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

public final class AltarManager {
    private final AltarPlugin plugin;
    private final File file;
    private final Map<String, Altar> altars = new LinkedHashMap<>();

    public AltarManager(AltarPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "altars.yml");
    }

    public void load() {
        altars.clear();
        if (!file.exists()) {
            return;
        }

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("altars");
        if (root == null) {
            return;
        }

        for (String key : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(key);
            if (section == null) {
                continue;
            }
            try {
                String name = section.getString("name", key);
                String encoded = section.getString("item");
                if (encoded == null) {
                    plugin.getLogger().warning("Altar '" + key + "' has no item, skipping.");
                    continue;
                }
                ItemStack result = ItemSerialization.decode(encoded);

                List<RecipeIngredient> recipe = new ArrayList<>();
                for (String entry : section.getStringList("recipe")) {
                    RecipeParser.Result parsed = RecipeParser.parse(entry, Integer.MAX_VALUE);
                    if (!parsed.ok()) {
                        plugin.getLogger().warning("Altar '" + key + "' has a bad recipe entry '" + entry
                                + "': " + parsed.error());
                        continue;
                    }
                    recipe.addAll(parsed.ingredients());
                }
                if (recipe.isEmpty()) {
                    plugin.getLogger().warning("Altar '" + key + "' has no usable recipe, skipping.");
                    continue;
                }

                long cooldown = section.getLong("cooldown-seconds", -1L);
                String titleColor = section.getString("title-color");
                Altar altar = new Altar(name, result, recipe, cooldown,
                        titleColor == null || titleColor.isBlank() ? null : titleColor);
                altars.put(altar.id(), altar);
            } catch (Exception exception) {
                plugin.getLogger().log(Level.WARNING, "Failed to load altar '" + key + "'.", exception);
            }
        }
        plugin.getLogger().info("Loaded " + altars.size() + " altar(s).");
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Altar altar : altars.values()) {
            String path = "altars." + altar.id();
            yaml.set(path + ".name", altar.name());
            yaml.set(path + ".item", ItemSerialization.encode(altar.result()));
            List<String> recipe = new ArrayList<>(altar.recipe().size());
            for (RecipeIngredient ingredient : altar.recipe()) {
                recipe.add(ingredient.serialize());
            }
            yaml.set(path + ".recipe", recipe);
            yaml.set(path + ".cooldown-seconds", altar.rawCooldownSeconds());
            yaml.set(path + ".title-color", altar.rawTitleColor());
        }

        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                plugin.getLogger().warning("Could not create " + parent.getAbsolutePath());
            }
            yaml.save(file);
        } catch (IOException exception) {
            plugin.getLogger().log(Level.SEVERE, "Could not save altars.yml", exception);
        }
    }

    public Altar get(String name) {
        return name == null ? null : altars.get(Altar.key(name));
    }

    public boolean exists(String name) {
        return get(name) != null;
    }

    public void add(Altar altar) {
        altars.put(altar.id(), altar);
        save();
    }

    public boolean remove(String name) {
        boolean removed = altars.remove(Altar.key(name)) != null;
        if (removed) {
            save();
        }
        return removed;
    }

    public Collection<Altar> all() {
        return altars.values();
    }

    public List<String> names() {
        List<String> names = new ArrayList<>(altars.size());
        for (Altar altar : altars.values()) {
            names.add(altar.name());
        }
        return names;
    }
}
