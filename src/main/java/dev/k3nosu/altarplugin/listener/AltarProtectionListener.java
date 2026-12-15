package dev.k3nosu.altarplugin.listener;

import dev.k3nosu.altarplugin.AltarPlugin;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.persistence.PersistentDataType;

public final class AltarProtectionListener implements Listener {
    private final AltarPlugin plugin;

    public AltarProtectionListener(AltarPlugin plugin) {
        this.plugin = plugin;
    }

    private boolean isAltarEntity(Entity entity) {
        return entity.getPersistentDataContainer().has(plugin.placedKey(), PersistentDataType.STRING);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (isAltarEntity(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntitiesLoad(EntitiesLoadEvent event) {
        plugin.placedAltarManager().sweep(event.getEntities());
    }
}
