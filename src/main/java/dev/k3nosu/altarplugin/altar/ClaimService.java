package dev.k3nosu.altarplugin.altar;

import dev.k3nosu.altarplugin.AltarPlugin;
import dev.k3nosu.altarplugin.config.PluginConfig;
import dev.k3nosu.altarplugin.util.Cooldowns;
import dev.k3nosu.altarplugin.util.InventoryUtil;
import dev.k3nosu.altarplugin.util.Text;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class ClaimService {
    private final AltarPlugin plugin;

    public ClaimService(AltarPlugin plugin) {
        this.plugin = plugin;
    }

    public void attemptClaim(Player player, PlacedAltar placed) {
        if (!player.hasPermission("altarplugin.use")) {
            plugin.message(player, "no-permission");
            deny(player, placed);
            return;
        }

        Altar definition = plugin.altarManager().get(placed.altarId());
        if (definition == null) {
            plugin.message(player, "altar-not-found", Placeholder.unparsed("name", placed.altarId()));
            deny(player, placed);
            return;
        }

        if (placed.onCooldown()) {
            plugin.message(player, "claim-on-cooldown",
                    Placeholder.unparsed("time", Text.formatDuration(placed.remainingSeconds())));
            deny(player, placed);
            return;
        }

        PluginConfig config = plugin.config();
        List<String> missing = new ArrayList<>();
        for (RecipeIngredient ingredient : definition.recipe()) {
            int have = InventoryUtil.count(player, ingredient.material(), config.includeOffhand);
            if (have < ingredient.amount()) {
                missing.add((ingredient.amount() - have) + "x "
                        + ingredient.displayName(config.prettyItemNames));
            }
        }
        if (!missing.isEmpty()) {
            plugin.message(player, "claim-missing-items",
                    Placeholder.unparsed("missing", String.join(", ", missing)));
            deny(player, placed);
            return;
        }

        ItemStack reward = definition.result();
        if (!config.dropIfInventoryFull && !InventoryUtil.hasRoomFor(player, reward)) {
            plugin.message(player, "claim-inventory-full");
            deny(player, placed);
            return;
        }

        if (config.consumeIngredients) {
            for (RecipeIngredient ingredient : definition.recipe()) {
                InventoryUtil.remove(player, ingredient.material(), ingredient.amount(),
                        config.includeOffhand);
            }
        }

        player.getInventory().addItem(reward).values().forEach(leftover ->
                player.getWorld().dropItemNaturally(player.getLocation(), leftover));

        long cooldownSeconds = definition.cooldownSeconds(config.defaultCooldownSeconds);
        placed.cooldownUntil(Cooldowns.expiresAt(System.currentTimeMillis(), cooldownSeconds));
        plugin.placedAltarManager().save();
        plugin.placedAltarManager().spawnOrRefresh(placed, definition);

        Component rewardName = definition.resultName(config.prettyItemNames);
        plugin.message(player, "claim-success", Placeholder.component("item", rewardName));
        celebrate(player, placed);
        broadcast(player, placed, rewardName);
    }

    private void broadcast(Player player, PlacedAltar placed, Component rewardName) {
        double radius = plugin.config().claimBroadcastRadius;
        if (radius <= 0.0D) {
            return;
        }
        Location anchor = placed.anchor();
        if (anchor == null) {
            return;
        }
        String template = plugin.config().message("claim-broadcast");
        Component message = plugin.prefixed(Text.mm(template,
                Placeholder.unparsed("player", player.getName()),
                Placeholder.component("item", rewardName)));
        for (Player nearby : player.getWorld().getPlayers()) {
            if (nearby.equals(player)) {
                continue;
            }
            if (nearby.getLocation().distanceSquared(anchor) <= radius * radius) {
                nearby.sendMessage(message);
            }
        }
    }

    private void celebrate(Player player, PlacedAltar placed) {
        PluginConfig config = plugin.config();
        Location center = center(placed);
        if (center == null) {
            return;
        }
        World world = center.getWorld();
        if (config.claimSound != null && !config.claimSound.isBlank()) {
            world.playSound(center, config.claimSound, config.claimSoundVolume, config.claimSoundPitch);
        }
        if (config.claimParticles) {
            world.spawnParticle(Particle.ENCHANT, center, 60, 0.4D, 0.5D, 0.4D, 0.6D);
            world.spawnParticle(Particle.END_ROD, center, 12, 0.2D, 0.3D, 0.2D, 0.02D);
        }
    }

    private void deny(Player player, PlacedAltar placed) {
        PluginConfig config = plugin.config();
        if (config.denySound == null || config.denySound.isBlank()) {
            return;
        }
        Location center = center(placed);
        Location at = center != null ? center : player.getLocation();
        player.playSound(at, config.denySound, config.denySoundVolume, config.denySoundPitch);
    }

    private Location center(PlacedAltar placed) {
        Location anchor = placed.anchor();
        return anchor == null ? null : anchor.add(0.0D, plugin.config().itemYOffset, 0.0D);
    }
}
