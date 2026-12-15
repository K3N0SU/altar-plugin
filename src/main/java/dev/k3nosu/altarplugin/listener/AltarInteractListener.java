package dev.k3nosu.altarplugin.listener;

import dev.k3nosu.altarplugin.AltarPlugin;
import dev.k3nosu.altarplugin.altar.PlacedAltar;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

public final class AltarInteractListener implements Listener {
    private final AltarPlugin plugin;

    public AltarInteractListener(AltarPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onInteract(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Entity clicked = event.getRightClicked();
        PlacedAltar placed = plugin.placedAltarManager().byInteraction(clicked.getUniqueId());
        if (placed == null) {
            return;
        }
        event.setCancelled(true);
        plugin.claimService().attemptClaim(event.getPlayer(), placed);
    }
}
