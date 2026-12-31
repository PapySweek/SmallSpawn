package fr.papysweek.smallspawn;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Reads and writes spawn.yml. The file is parsed again only when it changed on disk,
 * so manual edits apply without a restart.
 */
public final class SpawnStorage {

    private static final String DEFAULT_TELEPORTED = "&6You have been teleported to the spawn";
    private static final String DEFAULT_DEFINED = "&6You have defined a new server spawn point";

    private final File file;
    private final Logger logger;

    private YamlConfiguration config = new YamlConfiguration();
    private long loadedModified = -1;
    private long loadedLength = -1;
    private boolean valid = true;

    public SpawnStorage(File file, Logger logger) {
        this.file = file;
        this.logger = logger;
    }

    /** Creates spawn.yml on first start, using the main world's own spawn point. */
    public void createIfMissing() {
        if (file.exists()) {
            return;
        }
        World world = Bukkit.getWorlds().get(0);
        Location spawn = world.getSpawnLocation().add(0.5, 0, 0.5);
        writeLocation(spawn);
        config.set("respawn.useBed", true);
        config.set("messages.teleportedSpawn", DEFAULT_TELEPORTED);
        config.set("messages.definedSpawn", DEFAULT_DEFINED);
        save();
    }

    /** Returns the spawn, or null (with a console warning) if its world is not loaded. */
    public Location getSpawn() {
        refresh();
        String worldName = config.getString("spawn.world");
        World world = worldName == null ? null : Bukkit.getWorld(worldName);
        if (world == null) {
            logger.warning("Spawn world '" + worldName + "' is not loaded. Use /setspawn or fix spawn.yml.");
            return null;
        }
        return new Location(world,
                config.getDouble("spawn.x"),
                config.getDouble("spawn.y"),
                config.getDouble("spawn.z"),
                (float) config.getDouble("spawn.yaw"),
                (float) config.getDouble("spawn.pitch"));
    }

    /** Saves a new spawn. Returns false if it could not be written. */
    public boolean setSpawn(Location location) {
        refresh();
        if (!valid) {
            // Saving now would erase the user's broken but recoverable file.
            logger.warning("spawn.yml is invalid, fix it before using /setspawn.");
            return false;
        }
        writeLocation(location);
        return save();
    }

    /** Whether players with a bed or respawn anchor respawn there instead of at the spawn. */
    public boolean useBed() {
        refresh();
        return config.getBoolean("respawn.useBed", true);
    }

    public void sendTeleported(CommandSender target) {
        send(target, "messages.teleportedSpawn", DEFAULT_TELEPORTED);
    }

    public void sendDefined(CommandSender target) {
        send(target, "messages.definedSpawn", DEFAULT_DEFINED);
    }

    private void send(CommandSender target, String path, String fallback) {
        refresh();
        String message = config.getString(path, fallback);
        if (!message.isEmpty()) {
            target.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        }
    }

    private void writeLocation(Location location) {
        config.set("spawn.world", location.getWorld().getName());
        config.set("spawn.x", location.getX());
        config.set("spawn.y", location.getY());
        config.set("spawn.z", location.getZ());
        config.set("spawn.yaw", (double) location.getYaw());
        config.set("spawn.pitch", (double) location.getPitch());
    }

    private void refresh() {
        long modified = file.lastModified();
        long length = file.length();
        if (modified == loadedModified && length == loadedLength) {
            return;
        }
        loadedModified = modified;
        loadedLength = length;

        YamlConfiguration fresh = new YamlConfiguration();
        try {
            fresh.load(file);
            config = fresh;
            valid = true;
        } catch (IOException | InvalidConfigurationException e) {
            valid = false;
            logger.log(Level.SEVERE, "Could not read spawn.yml, keeping the previous values.", e);
        }
    }

    private boolean save() {
        try {
            config.save(file);
            loadedModified = file.lastModified();
            loadedLength = file.length();
            return true;
        } catch (IOException e) {
            // Forces a reload so memory matches the file again.
            loadedModified = -1;
            logger.log(Level.SEVERE, "Could not save spawn.yml", e);
            return false;
        }
    }
}
