package dev.k3nosu.altarplugin.hologram;

import dev.k3nosu.altarplugin.altar.PlacedAltar;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;

import java.util.List;

public interface HologramProvider {
    String name();

    default boolean available() {
        return true;
    }

    void render(PlacedAltar altar, Location base, List<Component> lines);

    void remove(PlacedAltar altar);

    default void shutdown() {
    }
}
