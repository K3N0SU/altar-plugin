package dev.k3nosu.altarplugin.hologram;

import eu.decentsoftware.holograms.api.DHAPI;
import eu.decentsoftware.holograms.api.holograms.Hologram;
import dev.k3nosu.altarplugin.AltarPlugin;
import dev.k3nosu.altarplugin.altar.PlacedAltar;
import dev.k3nosu.altarplugin.util.Text;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public final class DecentHologramsProvider implements HologramProvider {
    private final AltarPlugin plugin;
    private final Map<UUID, List<String>> rendered = new HashMap<>();
    private boolean available = true;

    public DecentHologramsProvider(AltarPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public String name() {
        return "DECENT_HOLOGRAMS";
    }

    public boolean available() {
        return available;
    }

    private static String hologramName(PlacedAltar altar) {
        return "altarplugin_" + altar.id().toString().replace("-", "");
    }

    @Override
    public void render(PlacedAltar altar, Location base, List<Component> lines) {
        if (!available || base.getWorld() == null) {
            return;
        }

        List<String> legacy = new ArrayList<>(lines.size());
        for (Component line : lines) {
            legacy.add(Text.legacy(line));
        }

        double lineHeight = plugin.config().hologramLineHeight;
        Location location = base.clone().add(0.0D,
                plugin.config().hologramYOffset + Math.max(0, legacy.size() - 1) * lineHeight, 0.0D);

        String name = hologramName(altar);
        try {
            Hologram hologram = DHAPI.getHologram(name);
            if (hologram == null) {
                hologram = DHAPI.createHologram(name, location, false, legacy);
                altar.decentHologramName(name);
                rendered.put(altar.id(), legacy);
                return;
            }

            Location current = hologram.getLocation();
            if (current == null || current.getWorld() != location.getWorld()
                    || current.distanceSquared(location) > 0.0001D) {
                DHAPI.moveHologram(hologram, location);
            }
            if (!legacy.equals(rendered.get(altar.id()))) {
                DHAPI.setHologramLines(hologram, legacy);
                rendered.put(altar.id(), legacy);
            }
            altar.decentHologramName(name);
        } catch (Throwable throwable) {
            available = false;
            plugin.getLogger().log(Level.WARNING,
                    "DecentHolograms failed, falling back to vanilla text displays.", throwable);
        }
    }

    @Override
    public void remove(PlacedAltar altar) {
        rendered.remove(altar.id());
        String name = altar.decentHologramName() != null ? altar.decentHologramName() : hologramName(altar);
        try {
            if (DHAPI.getHologram(name) != null) {
                DHAPI.removeHologram(name);
            }
        } catch (Throwable ignored) {
        }
        altar.decentHologramName(null);
    }

    @Override
    public void shutdown() {
        for (UUID id : List.copyOf(rendered.keySet())) {
            String name = "altarplugin_" + id.toString().replace("-", "");
            try {
                if (DHAPI.getHologram(name) != null) {
                    DHAPI.removeHologram(name);
                }
            } catch (Throwable ignored) {
            }
        }
        rendered.clear();
    }
}
