package dev.k3nosu.altarplugin.config;

import dev.k3nosu.altarplugin.AltarPlugin;
import dev.k3nosu.altarplugin.util.ColorParser;
import dev.k3nosu.altarplugin.util.Cooldowns;
import dev.k3nosu.altarplugin.util.Text;
import org.bukkit.Color;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;

public final class PluginConfig {
    public enum HologramBackend {
        AUTO,
        DECENT_HOLOGRAMS,
        TEXT_DISPLAY
    }

    private final AltarPlugin plugin;
    private FileConfiguration config;

    public long defaultCooldownSeconds;
    public boolean consumeIngredients;
    public boolean dropIfInventoryFull;
    public boolean includeOffhand;
    public double claimBroadcastRadius;

    public String claimSound;
    public float claimSoundVolume;
    public float claimSoundPitch;
    public String denySound;
    public float denySoundVolume;
    public float denySoundPitch;
    public boolean claimParticles;

    public float interactionWidth;
    public float interactionHeight;

    public double itemYOffset;
    public float itemScale;
    public Display.Billboard itemBillboard;
    public boolean itemGlow;
    public Color itemGlowColor;
    public int itemBlockLight;
    public int itemSkyLight;
    public float itemViewRange;
    public boolean spinEnabled;
    public double spinDegreesPerSecond;

    public HologramBackend hologramBackend;
    public double hologramYOffset;
    public double hologramLineHeight;
    public int hologramUpdateTicks;
    public boolean prettyItemNames;

    public Display.Billboard textBillboard;
    public boolean textSeeThrough;
    public boolean textShadow;
    public float textScale;
    public float textViewRange;
    public Color textBackground;
    public TextDisplay.TextAlignment textAlignment = TextDisplay.TextAlignment.CENTER;

    public String lineOnCooldown;
    public String lineCooldownTimer;
    public boolean showReadyLine;
    public String lineReady;
    public boolean showTitle;
    public String lineTitle;
    public String defaultTitleColor;
    public boolean keepItemNameColors;
    public boolean showRecipeHeader;
    public String lineRecipeHeader;
    public String lineIngredient;
    public boolean showSpacer;
    public String lineSpacer;

    public long creationTimeoutSeconds;
    public String creationGuiTitle;
    public String creationNamePattern;
    public int maxRecipeIngredients;

    public int targetBlockRange;
    public boolean centerOnBlock;
    public double minimumSpacing;

    public String prefix;

    public PluginConfig(AltarPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.reloadConfig();
        plugin.getConfig().options().copyDefaults(true);
        plugin.saveConfig();
        config = plugin.getConfig();

        defaultCooldownSeconds = Cooldowns.clampSeconds(config.getLong("altar.default-cooldown-seconds", 1800L));
        consumeIngredients = config.getBoolean("altar.consume-ingredients", true);
        dropIfInventoryFull = config.getBoolean("altar.drop-if-inventory-full", true);
        includeOffhand = config.getBoolean("altar.include-offhand", false);
        claimBroadcastRadius = Math.max(0.0D, config.getDouble("altar.claim-broadcast-radius", 0.0D));

        claimSound = config.getString("altar.effects.claim-sound", "block.beacon.activate");
        claimSoundVolume = (float) config.getDouble("altar.effects.claim-sound-volume", 1.0D);
        claimSoundPitch = (float) config.getDouble("altar.effects.claim-sound-pitch", 1.2D);
        denySound = config.getString("altar.effects.deny-sound", "block.note_block.bass");
        denySoundVolume = (float) config.getDouble("altar.effects.deny-sound-volume", 1.0D);
        denySoundPitch = (float) config.getDouble("altar.effects.deny-sound-pitch", 0.6D);
        claimParticles = config.getBoolean("altar.effects.claim-particles", true);

        interactionWidth = (float) Math.max(0.1D, config.getDouble("altar.interaction.width", 1.0D));
        interactionHeight = (float) Math.max(0.1D, config.getDouble("altar.interaction.height", 1.0D));

        itemYOffset = config.getDouble("altar.item-display.y-offset", 1.0D);
        itemScale = (float) config.getDouble("altar.item-display.scale", 0.7D);
        itemBillboard = Text.enumOf(Display.Billboard.class,
                config.getString("altar.item-display.billboard"), Display.Billboard.FIXED);
        itemGlow = config.getBoolean("altar.item-display.glow", false);
        itemGlowColor = ColorParser.parse(config.getString("altar.item-display.glow-color", "#FFAA00"), Color.ORANGE);
        itemBlockLight = config.getInt("altar.item-display.block-light", -1);
        itemSkyLight = config.getInt("altar.item-display.sky-light", -1);
        itemViewRange = (float) config.getDouble("altar.item-display.view-range", 1.0D);
        spinEnabled = config.getBoolean("altar.item-display.spin.enabled", true);
        spinDegreesPerSecond = config.getDouble("altar.item-display.spin.degrees-per-second", 40.0D);

        hologramBackend = Text.enumOf(HologramBackend.class,
                config.getString("hologram.provider"), HologramBackend.AUTO);
        hologramYOffset = config.getDouble("hologram.y-offset", 1.9D);
        hologramLineHeight = config.getDouble("hologram.line-height", 0.3D);
        hologramUpdateTicks = Math.max(5, config.getInt("hologram.update-interval-ticks", 20));
        prettyItemNames = config.getBoolean("hologram.pretty-item-names", true);

        textBillboard = Text.enumOf(Display.Billboard.class,
                config.getString("hologram.text-display.billboard"), Display.Billboard.CENTER);
        textSeeThrough = config.getBoolean("hologram.text-display.see-through", false);
        textShadow = config.getBoolean("hologram.text-display.text-shadow", true);
        textScale = (float) config.getDouble("hologram.text-display.scale", 1.0D);
        textViewRange = (float) config.getDouble("hologram.text-display.view-range", 1.0D);
        String background = config.getString("hologram.text-display.background", "#40000000");
        textBackground = background == null || background.equalsIgnoreCase("none")
                ? Color.fromARGB(0, 0, 0, 0)
                : ColorParser.parse(background, Color.fromARGB(64, 0, 0, 0));

        lineOnCooldown = config.getString("hologram.lines.on-cooldown", "<red><bold>ON COOLDOWN</bold>");
        lineCooldownTimer = config.getString("hologram.lines.cooldown-timer", "<red><time>");
        showReadyLine = config.getBoolean("hologram.lines.show-ready-line", true);
        lineReady = config.getString("hologram.lines.ready", "<green><bold>READY</bold>");
        showTitle = config.getBoolean("hologram.lines.show-title", true);
        lineTitle = config.getString("hologram.lines.title", "<color><bold><item></bold>");
        defaultTitleColor = config.getString("hologram.lines.default-title-color",
                "<gradient:#ffd700:#ff8c00>");
        keepItemNameColors = config.getBoolean("hologram.lines.keep-item-name-colors", false);
        showRecipeHeader = config.getBoolean("hologram.lines.show-recipe-header", true);
        lineRecipeHeader = config.getString("hologram.lines.recipe-header", "<gray>Recipe");
        lineIngredient = config.getString("hologram.lines.ingredient", "<white><amount>x <yellow><item>");
        showSpacer = config.getBoolean("hologram.lines.show-spacer", false);
        lineSpacer = config.getString("hologram.lines.spacer", " ");

        creationTimeoutSeconds = Math.max(0L, config.getLong("creation.timeout-seconds", 180L));
        creationGuiTitle = config.getString("creation.gui-title", "<dark_gray>Altar");
        creationNamePattern = config.getString("creation.name-pattern", "[A-Za-z0-9_-]{1,32}");
        maxRecipeIngredients = Math.max(1, config.getInt("creation.max-recipe-ingredients", 9));

        targetBlockRange = Math.max(0, config.getInt("placement.target-block-range", 6));
        centerOnBlock = config.getBoolean("placement.center-on-block", true);
        minimumSpacing = Math.max(0.0D, config.getDouble("placement.minimum-spacing", 1.0D));

        prefix = config.getString("messages.prefix", "");
    }

    public String message(String key) {
        return config.getString("messages." + key, "<red>Missing message: " + key);
    }
}
