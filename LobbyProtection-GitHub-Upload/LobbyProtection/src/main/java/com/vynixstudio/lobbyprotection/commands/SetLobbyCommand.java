package com.vynixstudio.lobbyprotection.commands;

import com.vynixstudio.lobbyprotection.LobbyProtection;
import com.vynixstudio.lobbyprotection.managers.Lobby;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetLobbyCommand implements CommandExecutor {

    private final LobbyProtection plugin;

    public SetLobbyCommand(LobbyProtection plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players.");
            return true;
        }
        if (!player.hasPermission("lobbyprotection.setlobby")) {
            player.sendMessage(plugin.getMiniMessage().deserialize(
                    plugin.getConfigManager().getMessages().getString("permission-denied", "No permission")));
            return true;
        }

        String name = args.length > 0 ? args[0] : plugin.getLobbyManager().getDefaultLobbyName();
        Lobby lobby = plugin.getLobbyManager().getLobby(name);
        if (lobby == null) {
            player.sendMessage(plugin.getMiniMessage().deserialize(
                    plugin.getConfigManager().getMessages().getString("invalid-lobby", "Invalid lobby").replace("{lobby}", name)));
            return true;
        }

        lobby.setSpawn(player.getLocation());
        plugin.getLobbyManager().saveLobbies();

        String msg = plugin.getConfigManager().getMessages().getString("spawn-updated", "Spawn updated")
                .replace("{prefix}", plugin.getConfigManager().getMessages().getString("prefix", ""))
                .replace("{lobby}", name);
        player.sendMessage(plugin.getMiniMessage().deserialize(msg));

        if (lobby.getType() == Lobby.Type.REGION && !lobby.contains(player.getLocation())) {
            player.sendMessage(plugin.getMiniMessage().deserialize(
                    plugin.getConfigManager().getMessages().getString("outside-region", "Spawn outside region")));
        }
        return true;
    }
}
