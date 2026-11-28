package com.vynixstudio.lobbyprotection.config;

import com.vynixstudio.lobbyprotection.LobbyProtection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class ConfigManager {

    private final LobbyProtection plugin;
    private FileConfiguration config;
    private FileConfiguration messages;
    private File configFile;
    private File messagesFile;
    private File lobbiesFile;

    public ConfigManager(LobbyProtection plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveDefaultConfig();
        config = plugin.getConfig();

        messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        if (!messagesFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        messages = YamlConfiguration.loadConfiguration(messagesFile);

        // Load defaults from jar
        InputStream defStream = plugin.getResource("messages.yml");
        if (defStream != null) {
            YamlConfiguration def = YamlConfiguration.loadConfiguration(new InputStreamReader(defStream, StandardCharsets.UTF_8));
            messages.setDefaults(def);
        }

        lobbiesFile = new File(plugin.getDataFolder(), "lobbies.yml");
        if (!lobbiesFile.exists()) {
            try {
                lobbiesFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create lobbies.yml");
            }
        }
    }

    public FileConfiguration getConfig() {
        return config;
    }

    public FileConfiguration getMessages() {
        return messages;
    }

    public FileConfiguration getLobbiesConfig() {
        return YamlConfiguration.loadConfiguration(lobbiesFile);
    }

    public void saveLobbies(FileConfiguration lobbies) {
        try {
            lobbies.save(lobbiesFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save lobbies.yml: " + e.getMessage());
        }
    }

    public void saveConfig() {
        plugin.saveConfig();
    }

    public void saveMessages() {
        try {
            messages.save(messagesFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save messages.yml");
        }
    }
}
