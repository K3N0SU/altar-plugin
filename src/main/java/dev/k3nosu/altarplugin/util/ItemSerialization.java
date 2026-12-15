package dev.k3nosu.altarplugin.util;

import org.bukkit.inventory.ItemStack;

import java.util.Base64;

public final class ItemSerialization {
    private ItemSerialization() {
    }

    public static String encode(ItemStack item) {
        return Base64.getEncoder().encodeToString(item.serializeAsBytes());
    }

    public static ItemStack decode(String encoded) {
        return ItemStack.deserializeBytes(Base64.getDecoder().decode(encoded));
    }
}
