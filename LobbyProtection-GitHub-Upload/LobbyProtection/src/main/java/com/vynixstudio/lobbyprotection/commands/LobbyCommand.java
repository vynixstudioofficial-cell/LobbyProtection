package com.vynixstudio.lobbyprotection.commands;

import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.regions.Region;
import com.vynixstudio.lobbyprotection.LobbyProtection;
import com.vynixstudio.lobbyprotection.managers.Lobby;
import com.vynixstudio.lobbyprotection.utils.WorldEditUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class LobbyCommand implements CommandExecutor, TabCompleter {

    private final LobbyProtection plugin;

    public LobbyCommand(LobbyProtection plugin) {
        this.plugin = plugin;
    }

    private void send(CommandSender sender, String key, String... replacements) {
        String msg = plugin.getConfigManager().getMessages().getString(key, key);
        msg = msg.replace("{prefix}", plugin.getConfigManager().getMessages().getString("prefix", ""));
        for (int i = 0; i < replacements.length; i += 2) {
            msg = msg.replace("{" + replacements[i] + "}", replacements[i + 1]);
        }
        sender.sendMessage(plugin.getMiniMessage().deserialize(msg));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Only players can teleport.");
                return true;
            }
            if (!player.hasPermission("lobbyprotection.teleport")) {
                send(sender, "permission-denied");
                return true;
            }
            Lobby lobby = plugin.getLobbyManager().getDefaultLobby();
            if (lobby == null || lobby.getSpawn() == null) {
                send(sender, "spawn-not-set");
                return true;
            }
            player.teleport(lobby.getSpawn());
            send(sender, "teleport-success", "lobby", lobby.getName());
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "add" -> handleAdd(sender, args);
            case "remove" -> handleRemove(sender, args);
            case "list" -> handleList(sender);
            case "info" -> handleInfo(sender, args);
            case "tp" -> handleTp(sender, args);
            case "setdefault" -> handleSetDefault(sender, args);
            case "protection" -> handleProtection(sender, args);
            case "gui" -> handleGui(sender);
            case "fly" -> handleFly(sender);
            case "build" -> handleBuild(sender);
            case "players" -> handlePlayers(sender);
            case "reload" -> handleReload(sender);
            case "expand" -> handleExpand(sender, args);
            case "region" -> handleRegion(sender, args);
            case "enable" -> handleEnable(sender, args);
            case "disable" -> handleDisable(sender, args);
            default -> sender.sendMessage(plugin.getMiniMessage().deserialize("<red>Unknown subcommand. Use /lobby help"));
        }
        return true;
    }

    private void handleAdd(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return;
        if (!player.hasPermission("lobbyprotection.add")) {
            send(sender, "permission-denied");
            return;
        }
        if (args.length < 2) {
            player.sendMessage("Usage: /lobby add <name>");
            return;
        }
        String name = args[1];
        if (plugin.getLobbyManager().hasLobby(name)) {
            send(sender, "already-exists", "lobby", name);
            return;
        }
        if (!WorldEditUtil.isAvailable()) {
            send(sender, "worldedit-missing");
            return;
        }
        try {
            Region region = WorldEditUtil.getSelection(player);
            if (region == null) {
                send(sender, "selection-missing");
                return;
            }
            plugin.getLobbyManager().createRegionLobby(name, player.getWorld().getName(),
                    region.getMinimumPoint().getBlockX(), region.getMinimumPoint().getBlockY(), region.getMinimumPoint().getBlockZ(),
                    region.getMaximumPoint().getBlockX(), region.getMaximumPoint().getBlockY(), region.getMaximumPoint().getBlockZ());
            send(sender, "lobby-created", "lobby", name);
        } catch (IncompleteRegionException e) {
            send(sender, "selection-missing");
        } catch (Exception e) {
            send(sender, "invalid-selection");
        }
    }

    private void handleRemove(CommandSender sender, String[] args) {
        if (!sender.hasPermission("lobbyprotection.remove")) {
            send(sender, "permission-denied");
            return;
        }
        if (args.length < 2) return;
        String name = args[1];
        if (!plugin.getLobbyManager().hasLobby(name)) {
            send(sender, "invalid-lobby", "lobby", name);
            return;
        }
        plugin.getLobbyManager().removeLobby(name);
        send(sender, "lobby-removed", "lobby", name);
    }

    private void handleList(CommandSender sender) {
        sender.sendMessage(plugin.getMiniMessage().deserialize("<gradient:#00C6FF:#0072FF>Registered Lobbies:</gradient>"));
        for (Lobby lobby : plugin.getLobbyManager().getLobbies()) {
            String type = lobby.getType().name();
            String status = lobby.isEnabled() ? "<green>Enabled" : "<red>Disabled";
            sender.sendMessage(plugin.getMiniMessage().deserialize("- <white>" + lobby.getName() + "</white> (" + type + ") " + status));
        }
    }

    private void handleInfo(CommandSender sender, String[] args) {
        if (args.length < 2) return;
        Lobby lobby = plugin.getLobbyManager().getLobby(args[1]);
        if (lobby == null) {
            send(sender, "invalid-lobby", "lobby", args[1]);
            return;
        }
        sender.sendMessage(plugin.getMiniMessage().deserialize("<yellow>Lobby: <white>" + lobby.getName()));
        sender.sendMessage("World: " + lobby.getWorldName());
        sender.sendMessage("Type: " + lobby.getType());
        sender.sendMessage("Enabled: " + lobby.isEnabled());
        if (lobby.getType() == Lobby.Type.REGION) {
            sender.sendMessage("Region: " + lobby.getMinX() + "," + lobby.getMinY() + "," + lobby.getMinZ() +
                    " to " + lobby.getMaxX() + "," + lobby.getMaxY() + "," + lobby.getMaxZ());
        }
        sender.sendMessage("Spawn: " + (lobby.getSpawn() != null ? "Set" : "Not set"));
    }

    private void handleTp(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return;
        if (!player.hasPermission("lobbyprotection.teleport")) {
            send(sender, "permission-denied");
            return;
        }
        if (args.length < 2) return;
        Lobby lobby = plugin.getLobbyManager().getLobby(args[1]);
        if (lobby == null || lobby.getSpawn() == null) {
            send(sender, "invalid-lobby", "lobby", args[1]);
            return;
        }
        player.teleport(lobby.getSpawn());
        send(sender, "teleport-success", "lobby", lobby.getName());
    }

    private void handleSetDefault(CommandSender sender, String[] args) {
        if (!sender.hasPermission("lobbyprotection.admin")) {
            send(sender, "permission-denied");
            return;
        }
        if (args.length < 2) return;
        if (!plugin.getLobbyManager().hasLobby(args[1])) {
            send(sender, "invalid-lobby", "lobby", args[1]);
            return;
        }
        plugin.getLobbyManager().setDefaultLobby(args[1]);
        sender.sendMessage("Default lobby set to " + args[1]);
    }

    private void handleProtection(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return;
        if (!player.hasPermission("lobbyprotection.gui")) {
            send(sender, "permission-denied");
            return;
        }
        if (args.length < 2) return;
        Lobby lobby = plugin.getLobbyManager().getLobby(args[1]);
        if (lobby == null) return;
        new com.vynixstudio.lobbyprotection.gui.LobbyGUI(plugin).openProtectionGUI(player, lobby);
    }

    private void handleGui(CommandSender sender) {
        if (!(sender instanceof Player player)) return;
        if (!player.hasPermission("lobbyprotection.gui")) {
            send(sender, "permission-denied");
            return;
        }
        new com.vynixstudio.lobbyprotection.gui.LobbyGUI(plugin).openMain(player);
    }

    private void handleFly(CommandSender sender) {
        if (!(sender instanceof Player player)) return;
        if (!player.hasPermission("lobbyprotection.fly")) {
            send(sender, "permission-denied");
            return;
        }
        player.setAllowFlight(!player.getAllowFlight());
        player.setFlying(player.getAllowFlight());
        player.sendMessage(player.getAllowFlight() ? "Flight enabled" : "Flight disabled");
    }

    private void handleBuild(CommandSender sender) {
        // Toggle temporary build mode - simplified
        sender.sendMessage("Build bypass is permission-based. Use lobbyprotection.build");
    }

    private void handlePlayers(CommandSender sender) {
        if (!(sender instanceof Player player)) return;
        Lobby lobby = plugin.getLobbyManager().getLobbyAt(player.getLocation());
        if (lobby != null) {
            lobby.setHidePlayers(!lobby.isHidePlayers());
            plugin.getLobbyManager().saveLobbies();
            player.sendMessage("Player visibility toggled for lobby.");
        }
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("lobbyprotection.reload")) {
            send(sender, "permission-denied");
            return;
        }
        plugin.reload();
        send(sender, "reload-success");
    }

    private void handleExpand(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return;
        if (!player.hasPermission("lobbyprotection.region")) {
            send(sender, "permission-denied");
            return;
        }
        if (args.length < 2) return;
        Lobby lobby = plugin.getLobbyManager().getLobby(args[1]);
        if (lobby == null) {
            send(sender, "invalid-lobby", "lobby", args[1]);
            return;
        }
        if (!WorldEditUtil.isAvailable()) {
            send(sender, "worldedit-missing");
            return;
        }
        try {
            Region region = WorldEditUtil.getSelection(player);
            lobby.setRegion(region.getMinimumPoint().getBlockX(), region.getMinimumPoint().getBlockY(), region.getMinimumPoint().getBlockZ(),
                    region.getMaximumPoint().getBlockX(), region.getMaximumPoint().getBlockY(), region.getMaximumPoint().getBlockZ());
            lobby.setWorldName(player.getWorld().getName());
            plugin.getLobbyManager().saveLobbies();
            send(sender, "lobby-region-updated", "lobby", lobby.getName());
        } catch (Exception e) {
            send(sender, "invalid-selection");
        }
    }

    private void handleRegion(CommandSender sender, String[] args) {
        if (args.length < 2) return;
        Lobby lobby = plugin.getLobbyManager().getLobby(args[1]);
        if (lobby == null || lobby.getType() != Lobby.Type.REGION) {
            sender.sendMessage("No region lobby found.");
            return;
        }
        sender.sendMessage("Region for " + lobby.getName() + ": " +
                lobby.getMinX() + "," + lobby.getMinY() + "," + lobby.getMinZ() + " -> " +
                lobby.getMaxX() + "," + lobby.getMaxY() + "," + lobby.getMaxZ());
    }

    private void handleEnable(CommandSender sender, String[] args) {
        if (!sender.hasPermission("lobbyprotection.admin")) return;
        if (args.length < 2) return;
        Lobby lobby = plugin.getLobbyManager().getLobby(args[1]);
        if (lobby == null) return;
        lobby.setEnabled(true);
        plugin.getLobbyManager().saveLobbies();
        send(sender, "protection-enabled", "lobby", lobby.getName());
    }

    private void handleDisable(CommandSender sender, String[] args) {
        if (!sender.hasPermission("lobbyprotection.admin")) return;
        if (args.length < 2) return;
        Lobby lobby = plugin.getLobbyManager().getLobby(args[1]);
        if (lobby == null) return;
        lobby.setEnabled(false);
        plugin.getLobbyManager().saveLobbies();
        send(sender, "protection-disabled", "lobby", lobby.getName());
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("add", "remove", "list", "info", "tp", "setdefault", "protection", "gui", "fly", "reload", "expand", "enable", "disable", "region")
                    .stream().filter(s -> s.startsWith(args[0].toLowerCase())).collect(Collectors.toList());
        }
        if (args.length == 2 && Arrays.asList("remove", "info", "tp", "setdefault", "protection", "expand", "enable", "disable", "region").contains(args[0].toLowerCase())) {
            return plugin.getLobbyManager().getLobbies().stream()
                    .map(Lobby::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
