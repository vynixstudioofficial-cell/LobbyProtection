package com.vynixstudio.lobbyprotection.utils;

import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.bukkit.WorldEditPlugin;
import com.sk89q.worldedit.regions.Region;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class WorldEditUtil {

    public static boolean isAvailable() {
        return Bukkit.getPluginManager().getPlugin("WorldEdit") != null;
    }

    public static Region getSelection(Player player) throws IncompleteRegionException {
        if (!isAvailable()) return null;
        WorldEditPlugin we = (WorldEditPlugin) Bukkit.getPluginManager().getPlugin("WorldEdit");
        if (we == null) return null;
        try {
            return we.getSession(player).getSelection(BukkitAdapter.adapt(player.getWorld()));
        } catch (Exception e) {
            throw new IncompleteRegionException();
        }
    }
}
