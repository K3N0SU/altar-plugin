package dev.k3nosu.altarplugin.altar;

import dev.k3nosu.altarplugin.AltarPlugin;
import dev.k3nosu.altarplugin.config.PluginConfig;
import dev.k3nosu.altarplugin.hologram.HologramProvider;
import dev.k3nosu.altarplugin.util.Text;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public final class PlacedAltarManager {
    private final AltarPlugin plugin;
    private final File file;
    private final Map<UUID, PlacedAltar> placed = new LinkedHashMap<>();
    private final Map<UUID, PlacedAltar> byInteraction = new HashMap<>();

    private BukkitTask tickTask;
    private boolean dirty;

    public PlacedAltarManager(AltarPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "placed-altars.yml");
    }

    public void load() {
        placed.clear();
        byInteraction.clear();
        if (!file.exists()) {
            return;
        }

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("placed");
        if (root == null) {
            return;
        }

        for (String key : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(key);
            if (section == null) {
                continue;
            }
            try {
                UUID id = UUID.fromString(key);
                String altarId = section.getString("altar", "");
                String worldRaw = section.getString("world");
                if (worldRaw == null || altarId.isBlank()) {
                    plugin.getLogger().warning("Placed altar '" + key + "' has no world or altar id, skipping.");
                    continue;
                }
                UUID worldId = UUID.fromString(worldRaw);
                PlacedAltar altar = new PlacedAltar(id, altarId, worldId,
                        section.getDouble("x"), section.getDouble("y"), section.getDouble("z"));
                altar.cooldownUntil(section.getLong("cooldown-until", 0L));
                altar.itemDisplayId(readUuid(section.getString("item-display")));
                altar.interactionId(readUuid(section.getString("interaction")));
                altar.textHologramId(readUuid(section.getString("text-hologram")));
                altar.decentHologramName(section.getString("decent-hologram"));

                placed.put(id, altar);
                if (altar.interactionId() != null) {
                    byInteraction.put(altar.interactionId(), altar);
                }
            } catch (Exception exception) {
                plugin.getLogger().log(Level.WARNING, "Failed to load placed altar '" + key + "'.", exception);
            }
        }
        plugin.getLogger().info("Loaded " + placed.size() + " placed altar(s).");
    }

    private static UUID readUuid(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (PlacedAltar altar : placed.values()) {
            String path = "placed." + altar.id();
            yaml.set(path + ".altar", altar.altarId());
            yaml.set(path + ".world", altar.worldId().toString());
            yaml.set(path + ".x", altar.x());
            yaml.set(path + ".y", altar.y());
            yaml.set(path + ".z", altar.z());
            yaml.set(path + ".cooldown-until", altar.cooldownUntil());
            yaml.set(path + ".item-display", asString(altar.itemDisplayId()));
            yaml.set(path + ".interaction", asString(altar.interactionId()));
            yaml.set(path + ".text-hologram", asString(altar.textHologramId()));
            yaml.set(path + ".decent-hologram", altar.decentHologramName());
        }

        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                plugin.getLogger().warning("Could not create " + parent.getAbsolutePath());
            }
            yaml.save(file);
            dirty = false;
        } catch (IOException exception) {
            plugin.getLogger().log(Level.SEVERE, "Could not save placed-altars.yml", exception);
        }
    }

    private static String asString(UUID id) {
        return id == null ? null : id.toString();
    }

    public Collection<PlacedAltar> all() {
        return placed.values();
    }

    public PlacedAltar byInteraction(UUID entityId) {
        return byInteraction.get(entityId);
    }

    public int countOf(String altarId) {
        int count = 0;
        for (PlacedAltar altar : placed.values()) {
            if (altar.altarId().equalsIgnoreCase(altarId)) {
                count++;
            }
        }
        return count;
    }

    public PlacedAltar nearest(Location location, double radius) {
        return nearest(location, radius, null);
    }

    public PlacedAltar nearest(Location location, double radius, PlacedAltar ignore) {
        if (location.getWorld() == null) {
            return null;
        }
        UUID worldId = location.getWorld().getUID();
        double best = radius * radius;
        PlacedAltar found = null;
        for (PlacedAltar altar : placed.values()) {
            if (altar == ignore || !altar.worldId().equals(worldId)) {
                continue;
            }
            double dx = altar.x() - location.getX();
            double dy = altar.y() - location.getY();
            double dz = altar.z() - location.getZ();
            double distance = dx * dx + dy * dy + dz * dz;
            if (distance <= best) {
                best = distance;
                found = altar;
            }
        }
        return found;
    }

    public PlacedAltar place(Altar definition, Location anchor) {
        PlacedAltar altar = PlacedAltar.of(UUID.randomUUID(), definition.id(), anchor);
        placed.put(altar.id(), altar);
        spawnOrRefresh(altar, definition);
        save();
        return altar;
    }

    public void remove(PlacedAltar altar) {
        despawn(altar);
        placed.remove(altar.id());
        save();
    }

    public void move(PlacedAltar altar, Location destination) {
        despawn(altar);
        altar.relocate(destination);
        Altar definition = plugin.altarManager().get(altar.altarId());
        if (definition != null) {
            spawnOrRefresh(altar, definition);
        }
        save();
    }

    public int removeAllOf(String altarId) {
        List<PlacedAltar> victims = new ArrayList<>();
        for (PlacedAltar altar : placed.values()) {
            if (altar.altarId().equalsIgnoreCase(altarId)) {
                victims.add(altar);
            }
        }
        for (PlacedAltar altar : victims) {
            despawn(altar);
            placed.remove(altar.id());
        }
        if (!victims.isEmpty()) {
            save();
        }
        return victims.size();
    }

    public void despawn(PlacedAltar altar) {
        removeEntity(altar.itemDisplayId());
        removeEntity(altar.interactionId());
        if (altar.interactionId() != null) {
            byInteraction.remove(altar.interactionId());
        }
        plugin.hologramProvider().remove(altar);
        plugin.otherHologramProvider().remove(altar);
        altar.itemDisplayId(null);
        altar.interactionId(null);
    }

    private void removeEntity(UUID id) {
        if (id == null) {
            return;
        }
        Entity entity = plugin.getServer().getEntity(id);
        if (entity != null) {
            entity.remove();
        }
    }

    public void startTasks() {
        stopTasks();
        int interval = plugin.config().hologramUpdateTicks;
        tickTask = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 20L, interval);
    }

    public void stopTasks() {
        if (tickTask != null) {
            tickTask.cancel();
            tickTask = null;
        }
    }

    private void tick() {
        for (PlacedAltar altar : placed.values()) {
            Altar definition = plugin.altarManager().get(altar.altarId());
            if (definition == null || !altar.chunkLoaded()) {
                continue;
            }
            spawnOrRefresh(altar, definition);
        }
        if (dirty) {
            save();
        }
    }

    public void spawnOrRefresh(PlacedAltar altar, Altar definition) {
        Location anchor = altar.anchor();
        if (anchor == null || anchor.getWorld() == null) {
            return;
        }
        PluginConfig config = plugin.config();
        Location itemLocation = anchor.clone().add(0.0D, config.itemYOffset, 0.0D);

        ItemDisplay display = resolve(altar.itemDisplayId(), ItemDisplay.class);
        if (display == null) {
            display = anchor.getWorld().spawn(itemLocation, ItemDisplay.class, spawned -> {
                spawned.setItemStack(definition.result());
                plugin.tagEntity(spawned, altar, "item");
            });
            altar.itemDisplayId(display.getUniqueId());
            dirty = true;
        } else if (display.getLocation().distanceSquared(itemLocation) > 0.0001D) {
            display.teleport(itemLocation);
        }
        applyItemDisplay(display, definition, altar);

        Location hitbox = itemLocation.clone().subtract(0.0D, config.interactionHeight / 2.0D, 0.0D);
        Interaction interaction = resolve(altar.interactionId(), Interaction.class);
        if (interaction == null) {
            interaction = anchor.getWorld().spawn(hitbox, Interaction.class, spawned -> {
                spawned.setInteractionWidth(config.interactionWidth);
                spawned.setInteractionHeight(config.interactionHeight);
                spawned.setResponsive(true);
                plugin.tagEntity(spawned, altar, "interaction");
            });
            altar.interactionId(interaction.getUniqueId());
            byInteraction.put(interaction.getUniqueId(), altar);
            dirty = true;
        } else {
            if (interaction.getLocation().distanceSquared(hitbox) > 0.0001D) {
                interaction.teleport(hitbox);
            }
            interaction.setInteractionWidth(config.interactionWidth);
            interaction.setInteractionHeight(config.interactionHeight);
            interaction.setResponsive(true);
            byInteraction.putIfAbsent(interaction.getUniqueId(), altar);
        }
        interaction.setPersistent(true);

        plugin.hologramProvider().render(altar, anchor, buildLines(altar, definition));
    }

    private void applyItemDisplay(ItemDisplay display, Altar definition, PlacedAltar altar) {
        PluginConfig config = plugin.config();
        display.setItemStack(definition.result());
        display.setBillboard(config.itemBillboard);
        display.setViewRange(config.itemViewRange);
        display.setPersistent(true);
        display.setInvulnerable(true);
        display.setGlowing(config.itemGlow);
        if (config.itemGlow) {
            display.setGlowColorOverride(config.itemGlowColor);
        } else {
            display.setGlowColorOverride((Color) null);
        }
        if (config.itemBlockLight >= 0 || config.itemSkyLight >= 0) {
            display.setBrightness(new Display.Brightness(
                    Math.max(0, Math.min(15, config.itemBlockLight)),
                    Math.max(0, Math.min(15, config.itemSkyLight))));
        } else {
            display.setBrightness(null);
        }

        int interval = config.hologramUpdateTicks;
        float yaw = altar.spinYaw();
        if (config.spinEnabled) {
            yaw = (float) ((yaw + config.spinDegreesPerSecond * interval / 20.0D) % 360.0D);
            altar.spinYaw(yaw);
            display.setInterpolationDelay(0);
            display.setInterpolationDuration(Math.min(59, interval));
        }
        float scale = config.itemScale;
        display.setTransformation(new Transformation(
                new Vector3f(0.0F, 0.0F, 0.0F),
                new Quaternionf(new AxisAngle4f((float) Math.toRadians(yaw), 0.0F, 1.0F, 0.0F)),
                new Vector3f(scale, scale, scale),
                new Quaternionf()));
    }

    private <T extends Entity> T resolve(UUID id, Class<T> type) {
        if (id == null) {
            return null;
        }
        Entity entity = plugin.getServer().getEntity(id);
        if (type.isInstance(entity) && entity.isValid()) {
            return type.cast(entity);
        }
        return null;
    }

    public List<Component> buildLines(PlacedAltar altar, Altar definition) {
        PluginConfig config = plugin.config();
        List<Component> lines = new ArrayList<>();

        if (altar.onCooldown()) {
            lines.add(Text.mm(config.lineOnCooldown));
            lines.add(Text.mm(config.lineCooldownTimer,
                    Placeholder.unparsed("time", Text.formatDuration(altar.remainingSeconds()))));
        } else if (config.showReadyLine) {
            lines.add(Text.mm(config.lineReady));
        }
        if (config.showTitle) {
            String template = config.lineTitle.replace("<color>",
                    definition.titleColor(config.defaultTitleColor));
            lines.add(Text.mm(template,
                    Placeholder.component("item",
                            definition.titleName(config.prettyItemNames, config.keepItemNameColors)),
                    Placeholder.unparsed("amount", String.valueOf(definition.result().getAmount())),
                    Placeholder.unparsed("name", definition.name())));
        }
        if (config.showRecipeHeader) {
            lines.add(Text.mm(config.lineRecipeHeader));
        }
        for (RecipeIngredient ingredient : definition.recipe()) {
            lines.add(Text.mm(config.lineIngredient,
                    Placeholder.unparsed("amount", String.valueOf(ingredient.amount())),
                    Placeholder.unparsed("item", ingredient.displayName(config.prettyItemNames))));
        }
        if (config.showSpacer) {
            lines.add(Text.mm(config.lineSpacer));
        }
        return lines;
    }

    public void cleanupInactiveBackend() {
        for (PlacedAltar altar : placed.values()) {
            plugin.otherHologramProvider().remove(altar);
        }
        save();
    }

    public void redrawAll() {
        for (PlacedAltar altar : placed.values()) {
            plugin.hologramProvider().remove(altar);
            plugin.otherHologramProvider().remove(altar);
        }
        for (PlacedAltar altar : placed.values()) {
            Altar definition = plugin.altarManager().get(altar.altarId());
            if (definition != null && altar.chunkLoaded()) {
                spawnOrRefresh(altar, definition);
            }
        }
    }

    public void sweep(Iterable<Entity> entities) {
        for (Entity entity : entities) {
            String raw = entity.getPersistentDataContainer()
                    .get(plugin.placedKey(), PersistentDataType.STRING);
            if (raw == null) {
                continue;
            }
            PlacedAltar owner;
            try {
                owner = placed.get(UUID.fromString(raw));
            } catch (IllegalArgumentException ignored) {
                entity.remove();
                continue;
            }
            if (owner == null) {
                entity.remove();
                continue;
            }
            UUID entityId = entity.getUniqueId();
            boolean known = entityId.equals(owner.itemDisplayId())
                    || entityId.equals(owner.interactionId())
                    || entityId.equals(owner.textHologramId());
            if (!known) {
                entity.remove();
            }
        }
    }

    public void sweepLoadedChunks() {
        for (World world : plugin.getServer().getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                sweep(Arrays.asList(chunk.getEntities()));
            }
        }
    }
}
