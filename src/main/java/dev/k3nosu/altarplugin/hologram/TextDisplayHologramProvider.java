package dev.k3nosu.altarplugin.hologram;

import dev.k3nosu.altarplugin.AltarPlugin;
import dev.k3nosu.altarplugin.altar.PlacedAltar;
import dev.k3nosu.altarplugin.config.PluginConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;
import java.util.UUID;

public final class TextDisplayHologramProvider implements HologramProvider {
    private final AltarPlugin plugin;

    public TextDisplayHologramProvider(AltarPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public String name() {
        return "TEXT_DISPLAY";
    }

    @Override
    public void render(PlacedAltar altar, Location base, List<Component> lines) {
        if (base.getWorld() == null) {
            return;
        }
        PluginConfig config = plugin.config();
        Location location = base.clone().add(0.0D, config.hologramYOffset, 0.0D);
        Component text = Component.join(JoinConfiguration.newlines(), lines);

        TextDisplay display = resolve(altar);
        if (display == null) {
            display = base.getWorld().spawn(location, TextDisplay.class, spawned -> {
                apply(spawned, text);
                plugin.tagEntity(spawned, altar, "hologram");
            });
            altar.textHologramId(display.getUniqueId());
            return;
        }

        if (display.getLocation().distanceSquared(location) > 0.0001D) {
            display.teleport(location);
        }
        apply(display, text);
    }

    private void apply(TextDisplay display, Component text) {
        PluginConfig config = plugin.config();
        display.text(text);
        display.setBillboard(config.textBillboard);
        display.setAlignment(config.textAlignment);
        display.setSeeThrough(config.textSeeThrough);
        display.setShadowed(config.textShadow);
        display.setViewRange(config.textViewRange);
        display.setDefaultBackground(false);
        display.setBackgroundColor(config.textBackground);
        display.setPersistent(true);
        display.setInvulnerable(true);
        display.setTransformation(new Transformation(
                new Vector3f(0.0F, 0.0F, 0.0F),
                new Quaternionf(),
                new Vector3f(config.textScale, config.textScale, config.textScale),
                new Quaternionf()));
    }

    private TextDisplay resolve(PlacedAltar altar) {
        UUID id = altar.textHologramId();
        if (id == null) {
            return null;
        }
        Entity entity = plugin.getServer().getEntity(id);
        if (entity instanceof TextDisplay display && display.isValid()) {
            return display;
        }
        return null;
    }

    @Override
    public void remove(PlacedAltar altar) {
        UUID id = altar.textHologramId();
        if (id == null) {
            return;
        }
        Entity entity = plugin.getServer().getEntity(id);
        if (entity != null) {
            entity.remove();
        }
        altar.textHologramId(null);
    }
}
