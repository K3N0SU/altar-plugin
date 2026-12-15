package dev.k3nosu.altarplugin.altar;

import dev.k3nosu.altarplugin.util.Cooldowns;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.UUID;

public final class PlacedAltar {
    private final UUID id;
    private final String altarId;
    private UUID worldId;
    private double x;
    private double y;
    private double z;

    private UUID itemDisplayId;
    private UUID interactionId;
    private UUID textHologramId;
    private String decentHologramName;

    private long cooldownUntil;
    private float spinYaw;

    public PlacedAltar(UUID id, String altarId, UUID worldId, double x, double y, double z) {
        this.id = id;
        this.altarId = altarId;
        this.worldId = worldId;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static PlacedAltar of(UUID id, String altarId, Location location) {
        return new PlacedAltar(id, altarId, location.getWorld().getUID(),
                location.getX(), location.getY(), location.getZ());
    }

    public UUID id() {
        return id;
    }

    public String altarId() {
        return altarId;
    }

    public UUID worldId() {
        return worldId;
    }

    public void relocate(Location destination) {
        this.worldId = destination.getWorld().getUID();
        this.x = destination.getX();
        this.y = destination.getY();
        this.z = destination.getZ();
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double z() {
        return z;
    }

    public Location anchor() {
        World world = Bukkit.getWorld(worldId);
        return world == null ? null : new Location(world, x, y, z);
    }

    public boolean chunkLoaded() {
        World world = Bukkit.getWorld(worldId);
        return world != null && world.isChunkLoaded((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4);
    }

    public UUID itemDisplayId() {
        return itemDisplayId;
    }

    public void itemDisplayId(UUID itemDisplayId) {
        this.itemDisplayId = itemDisplayId;
    }

    public UUID interactionId() {
        return interactionId;
    }

    public void interactionId(UUID interactionId) {
        this.interactionId = interactionId;
    }

    public UUID textHologramId() {
        return textHologramId;
    }

    public void textHologramId(UUID textHologramId) {
        this.textHologramId = textHologramId;
    }

    public String decentHologramName() {
        return decentHologramName;
    }

    public void decentHologramName(String decentHologramName) {
        this.decentHologramName = decentHologramName;
    }

    public long cooldownUntil() {
        return cooldownUntil;
    }

    public void cooldownUntil(long cooldownUntil) {
        this.cooldownUntil = cooldownUntil;
    }

    public boolean onCooldown() {
        return Cooldowns.active(cooldownUntil, System.currentTimeMillis());
    }

    public long remainingSeconds() {
        return Cooldowns.remainingSeconds(cooldownUntil, System.currentTimeMillis());
    }

    public float spinYaw() {
        return spinYaw;
    }

    public void spinYaw(float spinYaw) {
        this.spinYaw = spinYaw;
    }
}
