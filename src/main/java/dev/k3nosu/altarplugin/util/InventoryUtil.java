package dev.k3nosu.altarplugin.util;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public final class InventoryUtil {
    private InventoryUtil() {
    }

    public static int count(Player player, Material material, boolean includeOffhand) {
        PlayerInventory inventory = player.getInventory();
        int found = 0;
        for (ItemStack stack : inventory.getStorageContents()) {
            if (stack != null && stack.getType() == material) {
                found += stack.getAmount();
            }
        }
        if (includeOffhand) {
            ItemStack offhand = inventory.getItemInOffHand();
            if (offhand.getType() == material) {
                found += offhand.getAmount();
            }
        }
        return found;
    }

    public static void remove(Player player, Material material, int amount, boolean includeOffhand) {
        PlayerInventory inventory = player.getInventory();
        int remaining = amount;

        ItemStack[] storage = inventory.getStorageContents();
        for (int slot = 0; slot < storage.length && remaining > 0; slot++) {
            ItemStack stack = storage[slot];
            if (stack == null || stack.getType() != material) {
                continue;
            }
            int taken = Math.min(remaining, stack.getAmount());
            remaining -= taken;
            if (stack.getAmount() - taken <= 0) {
                storage[slot] = null;
            } else {
                stack.setAmount(stack.getAmount() - taken);
            }
        }
        inventory.setStorageContents(storage);

        if (remaining > 0 && includeOffhand) {
            ItemStack offhand = inventory.getItemInOffHand();
            if (offhand.getType() == material) {
                int taken = Math.min(remaining, offhand.getAmount());
                remaining -= taken;
                if (offhand.getAmount() - taken <= 0) {
                    inventory.setItemInOffHand(null);
                } else {
                    offhand.setAmount(offhand.getAmount() - taken);
                }
            }
        }
    }

    public static boolean hasRoomFor(Player player, ItemStack item) {
        int needed = item.getAmount();
        int maxStack = item.getMaxStackSize();
        for (ItemStack stack : player.getInventory().getStorageContents()) {
            if (stack == null || stack.getType().isAir()) {
                needed -= maxStack;
            } else if (stack.isSimilar(item)) {
                needed -= Math.max(0, stack.getMaxStackSize() - stack.getAmount());
            }
            if (needed <= 0) {
                return true;
            }
        }
        return needed <= 0;
    }
}
