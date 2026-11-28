package com.vynixstudio.lobbyprotection;

import com.vynixstudio.lobbyprotection.commands.LobbyCommand;
import com.vynixstudio.lobbyprotection.commands.SetLobbyCommand;
import com.vynixstudio.lobbyprotection.config.ConfigManager;
import com.vynixstudio.lobbyprotection.gui.LobbyGUI;
import com.vynixstudio.lobbyprotection.listeners.ProtectionListener;
import com.vynixstudio.lobbyprotection.managers.LobbyManager;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

public class LobbyProtection extends JavaPlugin {

    private static LobbyProtection instance;
    private LobbyManager lobbyManager;
    private ConfigManager configManager;
    private MiniMessage miniMessage;

    @Override
    public void onEnable() {
        instance = this;
        miniMessage = MiniMessage.miniMessage();

        configManager = new ConfigManager(this);
        configManager.load();

        lobbyManager = new LobbyManager(this);
        lobbyManager.loadLobbies();

        // Auto-protect main overworld on first run
        setupDefaultLobby();

        getServer().getPluginManager().registerEvents(new ProtectionListener(this), this);
        getServer().getPluginManager().registerEvents(new LobbyGUI(this), this);

        LobbyCommand lobbyCommand = new LobbyCommand(this);
        getCommand("lobby").setExecutor(lobbyCommand);
        getCommand("lobby").setTabCompleter(lobbyCommand);
        getCommand("setlobby").setExecutor(new SetLobbyCommand(this));

        getLogger().info("LobbyProtection enabled! Your Lobby. Your Rules. Your Protection.");
    }

    @Override
    public void onDisable() {
        if (lobbyManager != null) {
            lobbyManager.saveLobbies();
        }
        getLogger().info("LobbyProtection disabled.");
    }

    private void setupDefaultLobby() {
        if (lobbyManager.hasLobby("main")) return;

        World overworld = Bukkit.getWorlds().stream()
                .filter(w -> w.getEnvironment() == World.Environment.NORMAL)
                .findFirst()
                .orElse(Bukkit.getWorlds().get(0));

        if (overworld == null) return;

        lobbyManager.createWorldLobby("main", overworld.getName());
        configManager.getConfig().set("settings.default-lobby", "main");
        configManager.saveConfig();
        getLogger().info("Automatically registered and protected main Overworld lobby: " + overworld.getName());
    }

    public static LobbyProtection getInstance() {
        return instance;
    }

    public LobbyManager getLobbyManager() {
        return lobbyManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public MiniMessage getMiniMessage() {
        return miniMessage;
    }

    public void reload() {
        configManager.load();
        lobbyManager.loadLobbies();
    }
}
