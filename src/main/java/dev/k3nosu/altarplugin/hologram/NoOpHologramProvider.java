package dev.k3nosu.altarplugin.hologram;

import dev.k3nosu.altarplugin.altar.PlacedAltar;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;

import java.util.List;

public final class NoOpHologramProvider implements HologramProvider {
    @Override
    public String name() {
        return "NONE";
    }

    @Override
    public void render(PlacedAltar altar, Location base, List<Component> lines) {
    }

    @Override
    public void remove(PlacedAltar altar) {
    }
}
