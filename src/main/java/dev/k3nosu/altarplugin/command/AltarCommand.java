package dev.k3nosu.altarplugin.command;

import dev.k3nosu.altarplugin.AltarPlugin;
import dev.k3nosu.altarplugin.altar.Altar;
import dev.k3nosu.altarplugin.altar.PlacedAltar;
import dev.k3nosu.altarplugin.util.Cooldowns;
import dev.k3nosu.altarplugin.util.Numbers;
import dev.k3nosu.altarplugin.util.RecipeParser;
import dev.k3nosu.altarplugin.util.Text;
import dev.k3nosu.altarplugin.util.TitleColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class AltarCommand implements CommandExecutor, TabCompleter {
    private static final List<String> SUBCOMMANDS = List.of(
            "createaltar", "placealtar", "moveTo", "deletealtar", "removeplaced", "resetcooldown",
            "setcooldown", "settitlecolor", "give", "list", "info", "cancel", "reload", "help");

    private static final List<String> COLOR_SUGGESTIONS = List.of(
            "default", "rainbow", "red", "gold", "yellow", "green", "aqua", "blue",
            "light_purple", "dark_purple", "white", "#ff5555", "#55ffff",
            "#ffd700:#ff8c00", "#ff5555:#aa0000", "#55ffff:#5555ff", "#00ff87:#0068ff");

    private final AltarPlugin plugin;

    public AltarCommand(AltarPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("altarplugin.admin")) {
            plugin.message(sender, "no-permission");
            return true;
        }
        if (args.length == 0) {
            sendHelp(sender, label);
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "createaltar", "create" -> createAltar(sender, args);
            case "placealtar", "place" -> placeAltar(sender, label, args);
            case "moveto", "move" -> moveTo(sender, args);
            case "deletealtar", "delete", "remove" -> deleteAltar(sender, label, args);
            case "removeplaced" -> removePlaced(sender, args);
            case "resetcooldown" -> resetCooldown(sender, args);
            case "setcooldown" -> setCooldown(sender, label, args);
            case "settitlecolor", "setcolor", "color" -> setTitleColor(sender, label, args);
            case "give" -> give(sender, label, args);
            case "list" -> list(sender);
            case "info" -> info(sender, label, args);
            case "cancel" -> cancel(sender);
            case "reload" -> reload(sender);
            case "help" -> sendHelp(sender, label);
            default -> plugin.message(sender, "unknown-subcommand");
        }
        return true;
    }

    private void createAltar(CommandSender sender, String[] args) {
        Player player = asPlayer(sender);
        if (player == null) {
            return;
        }
        String presetName = args.length > 1 ? args[1] : null;
        plugin.creationManager().start(player, presetName);
    }

    private void placeAltar(CommandSender sender, String label, String[] args) {
        Player player = asPlayer(sender);
        if (player == null) {
            return;
        }
        if (args.length < 2) {
            usage(sender, "/" + label + " placealtar <name>");
            return;
        }
        Altar definition = plugin.altarManager().get(args[1]);
        if (definition == null) {
            plugin.message(sender, "altar-not-found", Placeholder.unparsed("name", args[1]));
            return;
        }

        Location anchor = resolveAnchor(player);
        double spacing = plugin.config().minimumSpacing;
        if (spacing > 0.0D && plugin.placedAltarManager().nearest(anchor, spacing) != null) {
            plugin.message(sender, "altar-place-too-close",
                    Placeholder.unparsed("distance", trim(spacing)));
            return;
        }

        plugin.placedAltarManager().place(definition, anchor);
        plugin.message(sender, "altar-placed",
                Placeholder.unparsed("name", definition.name()),
                Placeholder.unparsed("x", trim(anchor.getX())),
                Placeholder.unparsed("y", trim(anchor.getY())),
                Placeholder.unparsed("z", trim(anchor.getZ())));
    }

    private void moveTo(CommandSender sender, String[] args) {
        Player player = asPlayer(sender);
        if (player == null) {
            return;
        }
        double radius = args.length > 1 ? Numbers.parseRadius(args[1], 10.0D) : 10.0D;
        PlacedAltar placed = plugin.placedAltarManager().nearest(player.getLocation(), radius);
        if (placed == null) {
            plugin.message(sender, "placed-none-nearby", Placeholder.unparsed("radius", trim(radius)));
            return;
        }

        Location destination = resolveAnchor(player);
        double spacing = plugin.config().minimumSpacing;
        if (spacing > 0.0D
                && plugin.placedAltarManager().nearest(destination, spacing, placed) != null) {
            plugin.message(sender, "altar-place-too-close",
                    Placeholder.unparsed("distance", trim(spacing)));
            return;
        }

        Altar definition = plugin.altarManager().get(placed.altarId());
        plugin.placedAltarManager().move(placed, destination);
        plugin.message(sender, "altar-moved",
                Placeholder.unparsed("name", definition != null ? definition.name() : placed.altarId()),
                Placeholder.unparsed("x", trim(destination.getX())),
                Placeholder.unparsed("y", trim(destination.getY())),
                Placeholder.unparsed("z", trim(destination.getZ())));
    }

    private Location resolveAnchor(Player player) {
        int range = plugin.config().targetBlockRange;
        boolean center = plugin.config().centerOnBlock;
        if (range > 0) {
            Block target = player.getTargetBlockExact(range);
            if (target != null) {
                Location location = target.getLocation().add(0.0D, 1.0D, 0.0D);
                return center ? location.add(0.5D, 0.0D, 0.5D) : location;
            }
        }
        Location location = player.getLocation();
        if (center) {
            return new Location(location.getWorld(),
                    location.getBlockX() + 0.5D, location.getBlockY(), location.getBlockZ() + 0.5D);
        }
        return new Location(location.getWorld(), location.getX(), location.getY(), location.getZ());
    }

    private void deleteAltar(CommandSender sender, String label, String[] args) {
        if (args.length < 2) {
            usage(sender, "/" + label + " deletealtar <name>");
            return;
        }
        Altar definition = plugin.altarManager().get(args[1]);
        if (definition == null) {
            plugin.message(sender, "altar-not-found", Placeholder.unparsed("name", args[1]));
            return;
        }
        int removed = plugin.placedAltarManager().removeAllOf(definition.id());
        plugin.altarManager().remove(definition.id());
        plugin.message(sender, "altar-deleted",
                Placeholder.unparsed("name", definition.name()),
                Placeholder.unparsed("count", String.valueOf(removed)));
    }

    private void removePlaced(CommandSender sender, String[] args) {
        Player player = asPlayer(sender);
        if (player == null) {
            return;
        }
        double radius = args.length > 1 ? Numbers.parseRadius(args[1], 5.0D) : 5.0D;
        PlacedAltar placed = plugin.placedAltarManager().nearest(player.getLocation(), radius);
        if (placed == null) {
            plugin.message(sender, "placed-none-nearby", Placeholder.unparsed("radius", trim(radius)));
            return;
        }
        Altar definition = plugin.altarManager().get(placed.altarId());
        plugin.placedAltarManager().remove(placed);
        plugin.message(sender, "placed-removed", Placeholder.unparsed("name",
                definition != null ? definition.name() : placed.altarId()));
    }

    private void resetCooldown(CommandSender sender, String[] args) {
        int count = 0;
        if (args.length > 1 && args[1].equalsIgnoreCase("all")) {
            for (PlacedAltar placed : plugin.placedAltarManager().all()) {
                placed.cooldownUntil(0L);
                count++;
            }
        } else {
            Player player = asPlayer(sender);
            if (player == null) {
                return;
            }
            double radius = args.length > 1 ? Numbers.parseRadius(args[1], 5.0D) : 5.0D;
            PlacedAltar placed = plugin.placedAltarManager().nearest(player.getLocation(), radius);
            if (placed == null) {
                plugin.message(sender, "placed-none-nearby", Placeholder.unparsed("radius", trim(radius)));
                return;
            }
            placed.cooldownUntil(0L);
            count = 1;
        }
        plugin.placedAltarManager().save();
        plugin.placedAltarManager().redrawAll();
        plugin.message(sender, "cooldown-reset", Placeholder.unparsed("count", String.valueOf(count)));
    }

    private void setCooldown(CommandSender sender, String label, String[] args) {
        if (args.length < 3) {
            usage(sender, "/" + label + " setcooldown <name> <seconds|default>");
            return;
        }
        Altar definition = plugin.altarManager().get(args[1]);
        if (definition == null) {
            plugin.message(sender, "altar-not-found", Placeholder.unparsed("name", args[1]));
            return;
        }

        long seconds;
        if (args[2].equalsIgnoreCase("default")) {
            seconds = -1L;
        } else {
            try {
                seconds = Long.parseLong(args[2]);
            } catch (NumberFormatException ignored) {
                usage(sender, "/" + label + " setcooldown <name> <seconds|default>");
                return;
            }
            seconds = Cooldowns.clampSeconds(seconds);
        }
        definition.rawCooldownSeconds(seconds);
        plugin.altarManager().save();
        plugin.message(sender, "cooldown-set",
                Placeholder.unparsed("name", definition.name()),
                Placeholder.unparsed("cooldown", describeCooldown(definition)));
    }

    private void setTitleColor(CommandSender sender, String label, String[] args) {
        if (args.length < 3) {
            usage(sender, "/" + label + " settitlecolor <name> <colour|default>");
            return;
        }
        Altar definition = plugin.altarManager().get(args[1]);
        if (definition == null) {
            plugin.message(sender, "altar-not-found", Placeholder.unparsed("name", args[1]));
            return;
        }

        String input = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
        if (TitleColor.isReset(input)) {
            definition.rawTitleColor(null);
            plugin.altarManager().save();
            plugin.placedAltarManager().redrawAll();
            plugin.message(sender, "title-color-cleared",
                    Placeholder.unparsed("name", definition.name()),
                    Placeholder.component("preview", preview(definition)));
            return;
        }

        String color = TitleColor.parse(input);
        if (color == null) {
            plugin.message(sender, "title-color-invalid", Placeholder.unparsed("input", input));
            return;
        }

        definition.rawTitleColor(color);
        plugin.altarManager().save();
        plugin.placedAltarManager().redrawAll();
        plugin.message(sender, "title-color-set",
                Placeholder.unparsed("name", definition.name()),
                Placeholder.unparsed("color", color),
                Placeholder.component("preview", preview(definition)));
    }

    private Component preview(Altar definition) {
        String template = plugin.config().lineTitle
                .replace("<color>", definition.titleColor(plugin.config().defaultTitleColor));
        return Text.mm(template,
                Placeholder.component("item", definition.titleName(
                        plugin.config().prettyItemNames, plugin.config().keepItemNameColors)),
                Placeholder.unparsed("amount", String.valueOf(definition.result().getAmount())),
                Placeholder.unparsed("name", definition.name()));
    }

    private void give(CommandSender sender, String label, String[] args) {
        if (args.length < 2) {
            usage(sender, "/" + label + " give <name> [player]");
            return;
        }
        Altar definition = plugin.altarManager().get(args[1]);
        if (definition == null) {
            plugin.message(sender, "altar-not-found", Placeholder.unparsed("name", args[1]));
            return;
        }

        Player target;
        if (args.length > 2) {
            target = plugin.getServer().getPlayerExact(args[2]);
            if (target == null) {
                plugin.message(sender, "player-not-found", Placeholder.unparsed("player", args[2]));
                return;
            }
        } else {
            target = asPlayer(sender);
            if (target == null) {
                return;
            }
        }

        ItemStack reward = definition.result();
        target.getInventory().addItem(reward).values().forEach(leftover ->
                target.getWorld().dropItemNaturally(target.getLocation(), leftover));
        plugin.message(sender, "item-given",
                Placeholder.unparsed("name", definition.name()),
                Placeholder.unparsed("player", target.getName()));
    }

    private void list(CommandSender sender) {
        var altars = plugin.altarManager().all();
        if (altars.isEmpty()) {
            plugin.message(sender, "list-empty");
            return;
        }
        plugin.message(sender, "list-header", Placeholder.unparsed("count", String.valueOf(altars.size())));
        for (Altar altar : altars) {
            plugin.message(sender, "list-entry",
                    Placeholder.unparsed("name", altar.name()),
                    Placeholder.unparsed("recipe", RecipeParser.describe(altar.recipe())));
        }
    }

    private void info(CommandSender sender, String label, String[] args) {
        if (args.length < 2) {
            usage(sender, "/" + label + " info <name>");
            return;
        }
        Altar definition = plugin.altarManager().get(args[1]);
        if (definition == null) {
            plugin.message(sender, "altar-not-found", Placeholder.unparsed("name", args[1]));
            return;
        }
        ItemStack item = definition.result();
        plugin.message(sender, "info-header", Placeholder.unparsed("name", definition.name()));
        plugin.message(sender, "info-item", Placeholder.unparsed("item",
                item.getAmount() + "x " + Text.prettyEnum(item.getType().name())));
        plugin.message(sender, "info-recipe", Placeholder.unparsed("recipe",
                RecipeParser.describe(definition.recipe())));
        plugin.message(sender, "info-cooldown", Placeholder.unparsed("cooldown",
                describeCooldown(definition)));
        plugin.message(sender, "info-title-color",
                Placeholder.unparsed("color", definition.rawTitleColor() == null
                        ? plugin.config().defaultTitleColor + " (default)"
                        : definition.rawTitleColor()),
                Placeholder.component("preview", preview(definition)));
        plugin.message(sender, "info-placed", Placeholder.unparsed("count",
                String.valueOf(plugin.placedAltarManager().countOf(definition.id()))));
    }

    private String describeCooldown(Altar definition) {
        long raw = definition.rawCooldownSeconds();
        long effective = definition.cooldownSeconds(plugin.config().defaultCooldownSeconds);
        String formatted = Text.formatDuration(effective);
        return raw < 0 ? formatted + " (default)" : formatted;
    }

    private void cancel(CommandSender sender) {
        Player player = asPlayer(sender);
        if (player == null) {
            return;
        }
        if (!plugin.creationManager().isCreating(player)) {
            plugin.message(sender, "not-creating");
            return;
        }
        plugin.creationManager().cancel(player, "creation-cancelled");
    }

    private void reload(CommandSender sender) {
        plugin.reloadEverything();
        plugin.message(sender, "reloaded");
    }

    private void sendHelp(CommandSender sender, String label) {
        String prefix = "<dark_gray>» <yellow>/" + label + " ";
        sender.sendMessage(Text.mm("<gradient:#ffd700:#ff8c00><bold>AltarPlugin</bold></gradient> <gray>commands:"));
        sendLine(sender, prefix + "createaltar <gray>[name] <dark_gray>- <gray>capture an item and build an altar");
        sendLine(sender, prefix + "placealtar <gray>[name] <dark_gray>- <gray>place it where you are looking");
        sendLine(sender, prefix + "moveTo <gray>[radius] <dark_gray>- <gray>move the nearest altar to where you look");
        sendLine(sender, prefix + "removeplaced <gray>[radius] <dark_gray>- <gray>delete the nearest placed altar");
        sendLine(sender, prefix + "deletealtar <gray>[name] <dark_gray>- <gray>delete the altar and every copy");
        sendLine(sender, prefix + "setcooldown <gray>[name] [seconds|default]");
        sendLine(sender, prefix + "settitlecolor <gray>[name] [colour] <dark_gray>- <gray>recolour its title");
        sendLine(sender, prefix + "resetcooldown <gray>[radius|all]");
        sendLine(sender, prefix + "give <gray>[name] [player] <dark_gray>- <gray>get the altar's item");
        sendLine(sender, prefix + "list <dark_gray>| <yellow>info <gray>[name] <dark_gray>| <yellow>cancel <dark_gray>| <yellow>reload");
    }

    private void sendLine(CommandSender sender, String raw) {
        sender.sendMessage(Text.mm(raw));
    }

    private Player asPlayer(CommandSender sender) {
        if (sender instanceof Player player) {
            return player;
        }
        plugin.message(sender, "players-only");
        return null;
    }

    private void usage(CommandSender sender, String usage) {
        plugin.message(sender, "usage", Placeholder.unparsed("usage", usage));
    }

    private static String trim(double value) {
        return Numbers.format(value);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("altarplugin.admin")) {
            return List.of();
        }
        if (args.length == 1) {
            return filter(SUBCOMMANDS, args[0]);
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        if (args.length == 2) {
            return switch (sub) {
                case "placealtar", "place", "deletealtar", "delete", "remove", "info", "give",
                     "setcooldown", "settitlecolor", "setcolor", "color" ->
                        filter(plugin.altarManager().names(), args[1]);
                case "removeplaced", "moveto", "move" -> filter(List.of("5", "10", "25"), args[1]);
                case "resetcooldown" -> filter(List.of("5", "10", "all"), args[1]);
                default -> List.of();
            };
        }
        if (args.length == 3) {
            return switch (sub) {
                case "give" -> filter(onlinePlayerNames(), args[2]);
                case "setcooldown" -> filter(List.of("default", "60", "300", "1800", "3600"), args[2]);
                case "settitlecolor", "setcolor", "color" -> filter(COLOR_SUGGESTIONS, args[2]);
                default -> List.of();
            };
        }
        return List.of();
    }

    private List<String> onlinePlayerNames() {
        List<String> names = new ArrayList<>();
        plugin.getServer().getOnlinePlayers().forEach(player -> names.add(player.getName()));
        return names;
    }

    private static List<String> filter(List<String> options, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(lower)) {
                matches.add(option);
            }
        }
        return matches;
    }
}
