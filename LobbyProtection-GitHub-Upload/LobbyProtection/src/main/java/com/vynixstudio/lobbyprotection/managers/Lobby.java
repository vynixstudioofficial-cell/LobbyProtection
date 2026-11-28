package com.vynixstudio.lobbyprotection.managers;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

import java.util.HashMap;
import java.util.Map;

public class Lobby {

    public enum Type { WORLD, REGION }

    private final String name;
    private Type type;
    private String worldName;
    private boolean enabled;
    private Location spawn;
    private int minX, minY, minZ, maxX, maxY, maxZ;
    private final Map<String, Boolean> protection = new HashMap<>();
    private boolean flightEnabled = true;
    private boolean hidePlayers = false;
    private double speed = 0.2;

    public Lobby(String name) {
        this.name = name;
        // Default protections
        protection.put("block-break", true);
        protection.put("block-place", true);
        protection.put("block-burn", true);
        protection.put("fire-spread", true);
        protection.put("pvp", true);
        protection.put("damage", true);
        protection.put("fall-damage", true);
        protection.put("hunger", true);
        protection.put("item-drop", true);
        protection.put("item-pickup", true);
        protection.put("explosions", true);
        protection.put("mob-spawn", true);
        protection.put("container", true);
        protection.put("itemframe", true);
        protection.put("armorstand", true);
        protection.put("painting", true);
        protection.put("vehicle", true);
    }

    public boolean contains(Location loc) {
        if (loc == null || loc.getWorld() == null) return false;
        if (!loc.getWorld().getName().equals(worldName)) return false;
        if (type == Type.WORLD) return true;
        return loc.getBlockX() >= minX && loc.getBlockX() <= maxX &&
               loc.getBlockY() >= minY && loc.getBlockY() <= maxY &&
               loc.getBlockZ() >= minZ && loc.getBlockZ() <= maxZ;
    }

    public void setRegion(int x1, int y1, int z1, int x2, int y2, int z2) {
        this.minX = Math.min(x1, x2);
        this.maxX = Math.max(x1, x2);
        this.minY = Math.min(y1, y2);
        this.maxY = Math.max(y1, y2);
        this.minZ = Math.min(z1, z2);
        this.maxZ = Math.max(z1, z2);
        this.type = Type.REGION;
    }

    public void loadFromConfig(ConfigurationSection section) {
        this.type = Type.valueOf(section.getString("type", "WORLD"));
        this.worldName = section.getString("world");
        this.enabled = section.getBoolean("enabled", true);
        if (section.contains("region")) {
            ConfigurationSection reg = section.getConfigurationSection("region");
            setRegion(
                reg.getInt("pos1.x"), reg.getInt("pos1.y"), reg.getInt("pos1.z"),
                reg.getInt("pos2.x"), reg.getInt("pos2.y"), reg.getInt("pos2.z")
            );
        }
        if (section.contains("spawn")) {
            World w = Bukkit.getWorld(worldName);
            if (w != null) {
                ConfigurationSection s = section.getConfigurationSection("spawn");
                this.spawn = new Location(w, s.getDouble("x"), s.getDouble("y"), s.getDouble("z"),
                        (float) s.getDouble("yaw"), (float) s.getDouble("pitch"));
            }
        }
        ConfigurationSection prot = section.getConfigurationSection("protection");
        if (prot != null) {
            for (String key : prot.getKeys(false)) {
                protection.put(key, prot.getBoolean(key));
            }
        }
        this.flightEnabled = section.getBoolean("player.flight", true);
        this.hidePlayers = section.getBoolean("player.hide-players", false);
        this.speed = section.getDouble("player.speed", 0.2);
    }

    public void saveToConfig(ConfigurationSection section) {
        section.set("type", type.name());
        section.set("world", worldName);
        section.set("enabled", enabled);
        if (type == Type.REGION) {
            section.set("region.pos1.x", minX);
            section.set("region.pos1.y", minY);
            section.set("region.pos1.z", minZ);
            section.set("region.pos2.x", maxX);
            section.set("region.pos2.y", maxY);
            section.set("region.pos2.z", maxZ);
        }
        if (spawn != null) {
            section.set("spawn.x", spawn.getX());
            section.set("spawn.y", spawn.getY());
            section.set("spawn.z", spawn.getZ());
            section.set("spawn.yaw", spawn.getYaw());
            section.set("spawn.pitch", spawn.getPitch());
        }
        for (Map.Entry<String, Boolean> e : protection.entrySet()) {
            section.set("protection." + e.getKey(), e.getValue());
        }
        section.set("player.flight", flightEnabled);
        section.set("player.hide-players", hidePlayers);
        section.set("player.speed", speed);
    }

    // Getters and setters
    public String getName() { return name; }
    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    public String getWorldName() { return worldName; }
    public void setWorldName(String worldName) { this.worldName = worldName; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public Location getSpawn() { return spawn; }
    public void setSpawn(Location spawn) { this.spawn = spawn; }
    public boolean isProtected(String key) { return protection.getOrDefault(key, true); }
    public void setProtected(String key, boolean value) { protection.put(key, value); }
    public Map<String, Boolean> getProtection() { return protection; }
    public boolean isFlightEnabled() { return flightEnabled; }
    public void setFlightEnabled(boolean flightEnabled) { this.flightEnabled = flightEnabled; }
    public boolean isHidePlayers() { return hidePlayers; }
    public void setHidePlayers(boolean hidePlayers) { this.hidePlayers = hidePlayers; }
    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }
    public int getMinX() { return minX; }
    public int getMaxX() { return maxX; }
    public int getMinY() { return minY; }
    public int getMaxY() { return maxY; }
    public int getMinZ() { return minZ; }
    public int getMaxZ() { return maxZ; }
}
