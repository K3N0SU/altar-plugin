package dev.k3nosu.altarplugin.listener;

import io.papermc.paper.event.player.AsyncChatEvent;
import dev.k3nosu.altarplugin.AltarPlugin;
import dev.k3nosu.altarplugin.create.AltarCreationGui;
import dev.k3nosu.altarplugin.create.CreationSession;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class CreationListener implements Listener {
    private final AltarPlugin plugin;

    public CreationListener(AltarPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof AltarCreationGui gui)) {
            return;
        }
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        CreationSession session = gui.session();
        session.touch();

        Inventory clicked = event.getClickedInventory();
        if (clicked == null) {
            event.setCancelled(true);
            return;
        }

        if (clicked.equals(gui.getInventory())) {
            int slot = event.getSlot();
            if (slot == AltarCreationGui.SLOT_INPUT) {
                return;
            }
            event.setCancelled(true);
            if (slot == AltarCreationGui.SLOT_CONFIRM) {
                plugin.creationManager().confirmItem(player, session);
            } else if (slot == AltarCreationGui.SLOT_CANCEL) {
                plugin.creationManager().cancel(player, "creation-cancelled");
            }
            return;
        }

        if (event.isShiftClick()) {
            event.setCancelled(true);
            ItemStack current = event.getCurrentItem();
            if (current == null || current.getType().isAir()) {
                return;
            }
            if (gui.tryPutInput(current.clone())) {
                event.setCurrentItem(null);
            }
        }
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getInventory().getHolder() instanceof AltarCreationGui gui)) {
            return;
        }
        gui.session().touch();
        int size = gui.getInventory().getSize();
        for (int rawSlot : event.getRawSlots()) {
            if (rawSlot < size && rawSlot != AltarCreationGui.SLOT_INPUT) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof AltarCreationGui gui)) {
            return;
        }
        CreationSession session = gui.session();
        if (session.closingForPrompt()) {
            session.closingForPrompt(false);
            return;
        }
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        plugin.getServer().getScheduler().runTask(plugin,
                () -> plugin.creationManager().cancel(player, "creation-cancelled"));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        CreationSession session = plugin.creationManager().session(player);
        if (session == null || session.stage() == CreationSession.Stage.ITEM) {
            return;
        }
        event.setCancelled(true);
        String message = PlainTextComponentSerializer.plainText().serialize(event.message());
        plugin.getServer().getScheduler().runTask(plugin,
                () -> plugin.creationManager().handleChat(player, message));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        plugin.creationManager().discard(event.getPlayer().getUniqueId());
    }
}
