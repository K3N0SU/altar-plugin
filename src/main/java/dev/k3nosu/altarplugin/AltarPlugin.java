package dev.k3nosu.altarplugin;

import dev.k3nosu.altarplugin.altar.AltarManager;
import dev.k3nosu.altarplugin.altar.ClaimService;
import dev.k3nosu.altarplugin.altar.PlacedAltar;
import dev.k3nosu.altarplugin.altar.PlacedAltarManager;
import dev.k3nosu.altarplugin.command.AltarCommand;
import dev.k3nosu.altarplugin.config.PluginConfig;
import dev.k3nosu.altarplugin.create.CreationManager;
import dev.k3nosu.altarplugin.hologram.HologramProvider;
import dev.k3nosu.altarplugin.hologram.NoOpHologramProvider;
import dev.k3nosu.altarplugin.hologram.TextDisplayHologramProvider;
import dev.k3nosu.altarplugin.listener.AltarInteractListener;
import dev.k3nosu.altarplugin.listener.AltarProtectionListener;
import dev.k3nosu.altarplugin.listener.CreationListener;
import dev.k3nosu.altarplugin.util.Text;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Entity;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

public final class AltarPlugin extends JavaPlugin {
    private PluginConfig config;
    private AltarManager altarManager;
    private PlacedAltarManager placedAltarManager;
    private CreationManager creationManager;
    private ClaimService claimService;

    private static final HologramProvider NO_OP = new NoOpHologramProvider();

    private HologramProvider activeProvider;
    private HologramProvider textProvider;
    private HologramProvider decentProvider;

    private NamespacedKey placedKey;
    private NamespacedKey roleKey;

    @Override
    public void onEnable() {
        placedKey = new NamespacedKey(this, "placed_altar");
        roleKey = new NamespacedKey(this, "altar_role");

        saveDefaultConfig();
        config = new PluginConfig(this);
        config.load();

        altarManager = new AltarManager(this);
        altarManager.load();

        textProvider = new TextDisplayHologramProvider(this);
        decentProvider = createDecentProvider();
        chooseProvider();

        placedAltarManager = new PlacedAltarManager(this);
        creationManager = new CreationManager(this);
        claimService = new ClaimService(this);

        getServer().getPluginManager().registerEvents(new AltarInteractListener(this), this);
        getServer().getPluginManager().registerEvents(new CreationListener(this), this);
        getServer().getPluginManager().registerEvents(new AltarProtectionListener(this), this);

        PluginCommand command = getCommand("altarplugin");
        if (command != null) {
            AltarCommand executor = new AltarCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }

        placedAltarManager.load();
        placedAltarManager.cleanupInactiveBackend();
        placedAltarManager.sweepLoadedChunks();
        placedAltarManager.startTasks();
        creationManager.startTimeoutTask();

        getLogger().info("Hologram backend: " + activeProvider.name());
    }

    @Override
    public void onDisable() {
        if (creationManager != null) {
            creationManager.stopTimeoutTask();
            creationManager.closeAll();
        }
        if (placedAltarManager != null) {
            placedAltarManager.stopTasks();
            placedAltarManager.save();
        }
        if (decentProvider != null) {
            decentProvider.shutdown();
        }
    }

    private HologramProvider createDecentProvider() {
        if (!getServer().getPluginManager().isPluginEnabled("DecentHolograms")) {
            return null;
        }
        try {
            return (HologramProvider) Class
                    .forName("dev.k3nosu.altarplugin.hologram.DecentHologramsProvider")
                    .getConstructor(AltarPlugin.class)
                    .newInstance(this);
        } catch (Throwable throwable) {
            getLogger().log(Level.WARNING,
                    "DecentHolograms is installed but its API could not be used.", throwable);
            return null;
        }
    }

    private void chooseProvider() {
        activeProvider = switch (config.hologramBackend) {
            case TEXT_DISPLAY -> textProvider;
            case DECENT_HOLOGRAMS, AUTO -> decentProvider != null ? decentProvider : textProvider;
        };
        if (config.hologramBackend == PluginConfig.HologramBackend.DECENT_HOLOGRAMS
                && decentProvider == null) {
            getLogger().warning("hologram.provider is DECENT_HOLOGRAMS but the plugin is not "
                    + "installed — using vanilla text displays instead.");
        }
    }

    public HologramProvider hologramProvider() {
        if (!activeProvider.available()) {
            activeProvider = textProvider;
        }
        return activeProvider;
    }

    public HologramProvider otherHologramProvider() {
        HologramProvider active = hologramProvider();
        if (active == textProvider) {
            return decentProvider != null ? decentProvider : NO_OP;
        }
        return textProvider;
    }

    public PluginConfig config() {
        return config;
    }

    public AltarManager altarManager() {
        return altarManager;
    }

    public PlacedAltarManager placedAltarManager() {
        return placedAltarManager;
    }

    public CreationManager creationManager() {
        return creationManager;
    }

    public ClaimService claimService() {
        return claimService;
    }

    public NamespacedKey placedKey() {
        return placedKey;
    }

    public NamespacedKey roleKey() {
        return roleKey;
    }

    public void tagEntity(Entity entity, PlacedAltar altar, String role) {
        entity.getPersistentDataContainer()
                .set(placedKey, PersistentDataType.STRING, altar.id().toString());
        entity.getPersistentDataContainer()
                .set(roleKey, PersistentDataType.STRING, role);
    }

    public Component prefixed(Component body) {
        return Text.mm(config.prefix).append(body);
    }

    public void message(CommandSender recipient, String key, TagResolver... resolvers) {
        recipient.sendMessage(prefixed(Text.mm(config.message(key), resolvers)));
    }

    public void reloadEverything() {
        placedAltarManager.stopTasks();
        creationManager.stopTimeoutTask();

        config.load();
        altarManager.load();
        chooseProvider();

        placedAltarManager.redrawAll();
        placedAltarManager.startTasks();
        creationManager.startTimeoutTask();
    }
}
