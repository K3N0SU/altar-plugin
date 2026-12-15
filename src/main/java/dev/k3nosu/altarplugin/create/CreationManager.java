package dev.k3nosu.altarplugin.create;

import dev.k3nosu.altarplugin.AltarPlugin;
import dev.k3nosu.altarplugin.altar.Altar;
import dev.k3nosu.altarplugin.config.PluginConfig;
import dev.k3nosu.altarplugin.util.RecipeParser;
import dev.k3nosu.altarplugin.util.TitleColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public final class CreationManager {
    private final AltarPlugin plugin;
    private final Map<UUID, CreationSession> sessions = new ConcurrentHashMap<>();
    private BukkitTask timeoutTask;

    public CreationManager(AltarPlugin plugin) {
        this.plugin = plugin;
    }

    public CreationSession session(Player player) {
        return sessions.get(player.getUniqueId());
    }

    public boolean isCreating(Player player) {
        return sessions.containsKey(player.getUniqueId());
    }

    public void start(Player player, String presetName) {
        if (isCreating(player)) {
            plugin.message(player, "already-creating");
            return;
        }

        CreationSession session = new CreationSession(presetName);
        AltarCreationGui gui = new AltarCreationGui(session, plugin.config().creationGuiTitle);
        session.gui(gui);
        sessions.put(player.getUniqueId(), session);
        player.openInventory(gui.getInventory());
        plugin.message(player, "creation-cancel-hint");
    }

    public void cancel(Player player, String messageKey) {
        CreationSession session = sessions.remove(player.getUniqueId());
        if (session == null) {
            return;
        }
        returnItems(player, session);
        if (session.gui() != null && player.getOpenInventory().getTopInventory()
                .equals(session.gui().getInventory())) {
            session.closingForPrompt(true);
            player.closeInventory();
        }
        if (messageKey != null) {
            plugin.message(player, messageKey);
        }
    }

    public void discard(UUID playerId) {
        CreationSession session = sessions.remove(playerId);
        if (session == null || session.gui() == null) {
            return;
        }
        ItemStack inGui = session.gui().input();
        if (inGui == null) {
            return;
        }
        session.gui().clearInput();
        Player player = plugin.getServer().getPlayer(playerId);
        if (player != null) {
            player.getWorld().dropItemNaturally(player.getLocation(), inGui);
        }
    }

    private void returnItems(Player player, CreationSession session) {
        if (session.gui() != null) {
            ItemStack inGui = session.gui().input();
            if (inGui != null) {
                session.gui().clearInput();
                give(player, inGui);
            }
        }
    }

    private void give(Player player, ItemStack stack) {
        player.getInventory().addItem(stack).values()
                .forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
    }

    public void confirmItem(Player player, CreationSession session) {
        ItemStack input = session.gui() == null ? null : session.gui().input();
        if (input == null) {
            plugin.message(player, "creation-no-item");
            return;
        }

        session.captured(input);
        session.gui().clearInput();
        give(player, input);

        session.closingForPrompt(true);
        player.closeInventory();
        plugin.message(player, "creation-item-captured");
        plugin.message(player, "creation-item-returned");

        if (session.name() != null) {
            if (applyName(player, session, session.name())) {
                return;
            }
            session.name(null);
        }
        session.stage(CreationSession.Stage.NAME);
    }

    private boolean applyName(Player player, CreationSession session, String name) {
        PluginConfig config = plugin.config();
        if (!matchesNamePattern(name, config.creationNamePattern)) {
            plugin.message(player, "creation-name-invalid",
                    Placeholder.unparsed("pattern", config.creationNamePattern));
            return false;
        }
        if (plugin.altarManager().exists(name)) {
            plugin.message(player, "creation-name-taken", Placeholder.unparsed("name", name));
            return false;
        }

        session.name(name);
        session.stage(CreationSession.Stage.RECIPE);
        plugin.message(player, "creation-name-set", Placeholder.unparsed("name", name));
        plugin.message(player, "creation-recipe-prompt");
        plugin.message(player, "creation-recipe-format");
        return true;
    }

    private boolean matchesNamePattern(String name, String pattern) {
        try {
            return Pattern.matches(pattern, name);
        } catch (PatternSyntaxException exception) {
            plugin.getLogger().warning("creation.name-pattern is not a valid regex: " + pattern);
            return !name.isBlank() && name.length() <= 32 && !name.contains(" ");
        }
    }

    public void handleChat(Player player, String rawMessage) {
        CreationSession session = session(player);
        if (session == null) {
            return;
        }
        String message = rawMessage.trim();
        session.touch();

        if (message.equalsIgnoreCase("cancel")) {
            cancel(player, "creation-cancelled");
            return;
        }

        switch (session.stage()) {
            case NAME -> applyName(player, session, message);
            case RECIPE -> applyRecipe(player, session, message);
            case COLOR -> applyColor(player, session, message);
            case ITEM -> {
            }
        }
    }

    private void applyRecipe(Player player, CreationSession session, String message) {
        RecipeParser.Result result = RecipeParser.parse(message, plugin.config().maxRecipeIngredients);
        if (!result.ok()) {
            plugin.message(player, "creation-recipe-invalid", Placeholder.unparsed("error", result.error()));
            plugin.message(player, "creation-recipe-format-reminder");
            return;
        }

        session.recipe(result.ingredients());
        session.stage(CreationSession.Stage.COLOR);
        plugin.message(player, "creation-color-prompt");
        plugin.message(player, "creation-color-format");
    }

    private void applyColor(Player player, CreationSession session, String message) {
        String color = null;
        if (!TitleColor.isReset(message)) {
            color = TitleColor.parse(message);
            if (color == null) {
                plugin.message(player, "creation-color-invalid", Placeholder.unparsed("input", message));
                plugin.message(player, "creation-color-format");
                return;
            }
        }

        Altar altar = new Altar(session.name(), session.captured(), session.recipe(), -1L, color);
        plugin.altarManager().add(altar);
        sessions.remove(player.getUniqueId());
        plugin.message(player, "creation-complete", Placeholder.unparsed("name", altar.name()));
    }

    public void startTimeoutTask() {
        stopTimeoutTask();
        timeoutTask = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            long timeout = plugin.config().creationTimeoutSeconds;
            if (timeout <= 0L) {
                return;
            }
            long cutoff = System.currentTimeMillis() - timeout * 1000L;
            for (UUID id : Map.copyOf(sessions).keySet()) {
                CreationSession session = sessions.get(id);
                if (session == null || session.lastActivity() > cutoff) {
                    continue;
                }
                Player player = plugin.getServer().getPlayer(id);
                if (player == null) {
                    discard(id);
                } else {
                    cancel(player, "creation-timed-out");
                }
            }
        }, 100L, 100L);
    }

    public void stopTimeoutTask() {
        if (timeoutTask != null) {
            timeoutTask.cancel();
            timeoutTask = null;
        }
    }

    public void closeAll() {
        for (UUID id : Map.copyOf(sessions).keySet()) {
            Player player = plugin.getServer().getPlayer(id);
            if (player != null) {
                cancel(player, null);
            } else {
                discard(id);
            }
        }
        sessions.clear();
    }
}
