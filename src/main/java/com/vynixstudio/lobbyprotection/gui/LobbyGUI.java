package com.vynixstudio.lobbyprotection.gui;

import com.vynixstudio.lobbyprotection.LobbyProtection;
import com.vynixstudio.lobbyprotection.managers.Lobby;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class LobbyGUI implements Listener {

    private final LobbyProtection plugin;

    public LobbyGUI(LobbyProtection plugin) {
        this.plugin = plugin;
    }

    public void openMain(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, Component.text("LobbyProtection - Main"));
        int slot = 10;
        for (Lobby lobby : plugin.getLobbyManager().getLobbies()) {
            if (slot > 43) break;
            ItemStack item = new ItemStack(lobby.isEnabled() ? Material.LIME_WOOL : Material.RED_WOOL);
            ItemMeta meta = item.getItemMeta();
            meta.displayName(Component.text(lobby.getName()));
            List<Component> lore = new ArrayList<>();
            lore.add(Component.text("World: " + lobby.getWorldName()));
            lore.add(Component.text("Type: " + lobby.getType()));
            lore.add(Component.text("Click to manage"));
            meta.lore(lore);
            item.setItemMeta(meta);
            inv.setItem(slot++, item);
            if (slot % 9 == 8) slot += 2;
        }
        player.openInventory(inv);
    }

    public void openProtectionGUI(Player player, Lobby lobby) {
        Inventory inv = Bukkit.createInventory(null, 54, Component.text("Protection - " + lobby.getName()));
        int slot = 10;
        for (var entry : lobby.getProtection().entrySet()) {
            ItemStack item = new ItemStack(entry.getValue() ? Material.LIME_DYE : Material.GRAY_DYE);
            ItemMeta meta = item.getItemMeta();
            meta.displayName(Component.text(entry.getKey()));
            meta.lore(List.of(Component.text(entry.getValue() ? "Enabled - Click to disable" : "Disabled - Click to enable")));
            item.setItemMeta(meta);
            inv.setItem(slot++, item);
            if (slot % 9 == 8) slot += 2;
        }
        // Store lobby name in title or use a map - for simplicity, title has name
        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;
        String title = e.getView().title().toString();
        if (!title.contains("LobbyProtection") && !title.contains("Protection")) return;
        e.setCancelled(true);

        if (title.contains("Protection - ")) {
            String lobbyName = title.substring(title.indexOf("Protection - ") + 13).replace("\"", "").trim();
            // Adventure title is Component, this is approximate - better to use holder but for demo
            Lobby lobby = plugin.getLobbyManager().getLobby(lobbyName.split(" ")[0]);
            if (lobby == null) return;
            ItemStack clicked = e.getCurrentItem();
            if (clicked == null || !clicked.hasItemMeta()) return;
            String key = clicked.getItemMeta().displayName().toString().replaceAll(".*>(.*)<.*", "$1").trim();
            // Simplified parsing
            for (String k : lobby.getProtection().keySet()) {
                if (clicked.getItemMeta().displayName().toString().contains(k)) {
                    lobby.setProtected(k, !lobby.isProtected(k));
                    plugin.getLobbyManager().saveLobbies();
                    openProtectionGUI(player, lobby);
                    break;
                }
            }
            return;
        }

        if (title.contains("LobbyProtection - Main")) {
            ItemStack clicked = e.getCurrentItem();
            if (clicked == null || !clicked.hasItemMeta()) return;
            String name = clicked.getItemMeta().displayName().toString().replaceAll(".*>(.*)<.*", "$1").trim();
            Lobby lobby = plugin.getLobbyManager().getLobby(name);
            if (lobby != null) {
                openProtectionGUI(player, lobby);
            }
        }
    }
}
