package me.moontimer.rTPZone;

import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.configuration.ConfigurationSection;

public final class Zone {

    private final String id;
    private final String name;
    private final String worldName;
    private final String permission;
    private final boolean enabled;
    private final int minX;
    private final int maxX;
    private final int minZ;
    private final int maxZ;
    private final Material icon;

    private Zone(String id, String name, String worldName, String permission, boolean enabled,
                 int minX, int maxX, int minZ, int maxZ, Material icon) {
        this.id = id;
        this.name = name;
        this.worldName = worldName;
        this.permission = permission == null ? "" : permission;
        this.enabled = enabled;
        this.minX = Math.min(minX, maxX);
        this.maxX = Math.max(minX, maxX);
        this.minZ = Math.min(minZ, maxZ);
        this.maxZ = Math.max(minZ, maxZ);
        this.icon = icon == null ? Material.ENDER_PEARL : icon;
    }

    public static Zone fromConfig(String id, ConfigurationSection section, Logger logger) {
        String name = section.getString("name", id);
        String worldName = section.getString("world", "");
        if (worldName.isBlank()) {
            logger.warning("Zone '" + id + "' hat keinen Weltnamen und wurde uebersprungen.");
            return null;
        }

        boolean enabled = section.getBoolean("enabled", true);
        String permission = section.getString("permission", "");
        int minX = section.getInt("minx");
        int maxX = section.getInt("maxx");
        int minZ = section.getInt("minz", minX);
        int maxZ = section.getInt("maxz", maxX);

        String iconName = section.getString("icon", "ENDER_PEARL");
        Material icon = Material.matchMaterial(iconName);
        if (icon == null) {
            logger.warning("Zone '" + id + "' hat ein ungueltiges Icon '" + iconName + "', nutze ENDER_PEARL.");
            icon = Material.ENDER_PEARL;
        }

        return new Zone(id, name, worldName, permission, enabled, minX, maxX, minZ, maxZ, icon);
    }

    public Location createRandomLocation(Logger logger) {
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            world = Bukkit.createWorld(new WorldCreator(worldName));
        }
        if (world == null) {
            logger.warning("Zone '" + id + "' konnte Welt '" + worldName + "' nicht laden.");
            return null;
        }

        int x = randomBetween(minX, maxX);
        int z = randomBetween(minZ, maxZ);
        world.getChunkAt(x >> 4, z >> 4).load(true);
        int y = world.getHighestBlockYAt(x, z) + 1;
        return new Location(world, x + 0.5, y, z + 0.5);
    }

    private int randomBetween(int min, int max) {
        if (min == max) {
            return min;
        }
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getWorldName() {
        return worldName;
    }

    public String getPermission() {
        return permission;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getMinX() {
        return minX;
    }

    public int getMaxX() {
        return maxX;
    }

    public int getMinZ() {
        return minZ;
    }

    public int getMaxZ() {
        return maxZ;
    }

    public Material getIcon() {
        return icon;
    }
}
