package dev.k3nosu.altarplugin.create;

import dev.k3nosu.altarplugin.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public final class AltarCreationGui implements InventoryHolder {
    public static final int SLOT_CONFIRM = 11;
    public static final int SLOT_INPUT = 13;
    public static final int SLOT_CANCEL = 15;
    private static final int SIZE = 27;

    private final CreationSession session;
    private final Inventory inventory;

    public AltarCreationGui(CreationSession session, String title) {
        this.session = session;
        this.inventory = Bukkit.createInventory(this, SIZE, Text.mm(title));
        decorate();
    }

    private void decorate() {
        ItemStack filler = icon(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int slot = 0; slot < SIZE; slot++) {
            if (slot != SLOT_INPUT) {
                inventory.setItem(slot, filler);
            }
        }
        inventory.setItem(SLOT_CONFIRM, icon(Material.LIME_STAINED_GLASS_PANE,
                "<green><bold>CONFIRM",
                List.of("<gray>Save the item in the middle slot", "<gray>as this altar's reward.")));
        inventory.setItem(SLOT_CANCEL, icon(Material.RED_STAINED_GLASS_PANE,
                "<red><bold>CANCEL",
                List.of("<gray>Abort and give the item back.")));
    }

    private static ItemStack icon(Material material, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return stack;
        }
        meta.displayName(Text.mm(name));
        if (!lore.isEmpty()) {
            meta.lore(lore.stream().map(Text::mm).toList());
        }
        stack.setItemMeta(meta);
        return stack;
    }

    public CreationSession session() {
        return session;
    }

    public ItemStack input() {
        ItemStack stack = inventory.getItem(SLOT_INPUT);
        return stack == null || stack.getType().isAir() ? null : stack.clone();
    }

    public void clearInput() {
        inventory.setItem(SLOT_INPUT, null);
    }

    public boolean tryPutInput(ItemStack stack) {
        if (input() != null) {
            return false;
        }
        inventory.setItem(SLOT_INPUT, stack);
        return true;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
