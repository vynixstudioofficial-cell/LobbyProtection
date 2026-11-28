package com.vynixstudio.lobbyprotection.managers;

import com.vynixstudio.lobbyprotection.LobbyProtection;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.*;

public class LobbyManager {

    private final LobbyProtection plugin;
    private final Map<String, Lobby> lobbies = new LinkedHashMap<>();
    private String defaultLobby = "main";

    public LobbyManager(LobbyProtection plugin) {
        this.plugin = plugin;
    }

    public void loadLobbies() {
        lobbies.clear();
        FileConfiguration config = plugin.getConfigManager().getLobbiesConfig();
        ConfigurationSection section = config.getConfigurationSection("lobbies");
        if (section == null) return;

        for (String name : section.getKeys(false)) {
            Lobby lobby = new Lobby(name);
            lobby.loadFromConfig(section.getConfigurationSection(name));
            lobbies.put(name.toLowerCase(), lobby);
        }
        defaultLobby = plugin.getConfigManager().getConfig().getString("settings.default-lobby", "main");
    }

    public void saveLobbies() {
        FileConfiguration config = plugin.getConfigManager().getLobbiesConfig();
        config.set("lobbies", null);
        ConfigurationSection section = config.createSection("lobbies");
        for (Lobby lobby : lobbies.values()) {
            ConfigurationSection ls = section.createSection(lobby.getName());
            lobby.saveToConfig(ls);
        }
        plugin.getConfigManager().saveLobbies(config);
        plugin.getConfigManager().getConfig().set("settings.default-lobby", defaultLobby);
        plugin.getConfigManager().saveConfig();
    }

    public boolean hasLobby(String name) {
        return lobbies.containsKey(name.toLowerCase());
    }

    public Lobby getLobby(String name) {
        return lobbies.get(name.toLowerCase());
    }

    public Collection<Lobby> getLobbies() {
        return lobbies.values();
    }

    public Lobby getLobbyAt(org.bukkit.Location loc) {
        for (Lobby lobby : lobbies.values()) {
            if (lobby.isEnabled() && lobby.contains(loc)) {
                return lobby;
            }
        }
        return null;
    }

    public void createWorldLobby(String name, String world) {
        Lobby lobby = new Lobby(name);
        lobby.setType(Lobby.Type.WORLD);
        lobby.setWorldName(world);
        lobby.setEnabled(true);
        lobbies.put(name.toLowerCase(), lobby);
        saveLobbies();
    }

    public void createRegionLobby(String name, String world, int x1, int y1, int z1, int x2, int y2, int z2) {
        Lobby lobby = new Lobby(name);
        lobby.setWorldName(world);
        lobby.setRegion(x1, y1, z1, x2, y2, z2);
        lobby.setEnabled(true);
        lobbies.put(name.toLowerCase(), lobby);
        saveLobbies();
    }

    public void removeLobby(String name) {
        lobbies.remove(name.toLowerCase());
        saveLobbies();
    }

    public String getDefaultLobbyName() {
        return defaultLobby;
    }

    public Lobby getDefaultLobby() {
        return getLobby(defaultLobby);
    }

    public void setDefaultLobby(String name) {
        this.defaultLobby = name;
        saveLobbies();
    }
}
