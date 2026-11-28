package com.vynixstudio.lobbyprotection.listeners;

import com.vynixstudio.lobbyprotection.LobbyProtection;
import com.vynixstudio.lobbyprotection.managers.Lobby;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.vehicle.VehicleDamageEvent;

public class ProtectionListener implements Listener {

    private final LobbyProtection plugin;

    public ProtectionListener(LobbyProtection plugin) {
        this.plugin = plugin;
    }

    private boolean shouldCancel(Player player, Lobby lobby, String key) {
        if (player != null && (player.hasPermission("lobbyprotection.bypass") || player.hasPermission("lobbyprotection.build"))) {
            return false;
        }
        return lobby != null && lobby.isEnabled() && lobby.isProtected(key);
    }

    private Lobby getLobby(org.bukkit.Location loc) {
        return plugin.getLobbyManager().getLobbyAt(loc);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent e) {
        Lobby lobby = getLobby(e.getBlock().getLocation());
        if (shouldCancel(e.getPlayer(), lobby, "block-break")) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent e) {
        Lobby lobby = getLobby(e.getBlock().getLocation());
        if (shouldCancel(e.getPlayer(), lobby, "block-place")) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBurn(BlockBurnEvent e) {
        Lobby lobby = getLobby(e.getBlock().getLocation());
        if (lobby != null && lobby.isEnabled() && lobby.isProtected("block-burn")) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFireSpread(BlockSpreadEvent e) {
        if (e.getSource().getType().name().contains("FIRE")) {
            Lobby lobby = getLobby(e.getBlock().getLocation());
            if (lobby != null && lobby.isEnabled() && lobby.isProtected("fire-spread")) e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player player)) return;
        Lobby lobby = getLobby(player.getLocation());
        if (lobby == null || !lobby.isEnabled()) return;

        if (e instanceof EntityDamageByEntityEvent dbe && dbe.getDamager() instanceof Player) {
            if (shouldCancel(player, lobby, "pvp")) e.setCancelled(true);
            return;
        }
        if (e.getCause() == EntityDamageEvent.DamageCause.FALL && shouldCancel(player, lobby, "fall-damage")) {
            e.setCancelled(true);
            return;
        }
        if (shouldCancel(player, lobby, "damage")) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHunger(FoodLevelChangeEvent e) {
        if (!(e.getEntity() instanceof Player player)) return;
        Lobby lobby = getLobby(player.getLocation());
        if (shouldCancel(player, lobby, "hunger")) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent e) {
        Lobby lobby = getLobby(e.getPlayer().getLocation());
        if (shouldCancel(e.getPlayer(), lobby, "item-drop")) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPickup(PlayerAttemptPickupItemEvent e) {
        Lobby lobby = getLobby(e.getPlayer().getLocation());
        if (shouldCancel(e.getPlayer(), lobby, "item-pickup")) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onExplosion(EntityExplodeEvent e) {
        Lobby lobby = getLobby(e.getLocation());
        if (lobby != null && lobby.isEnabled() && lobby.isProtected("explosions")) {
            e.setCancelled(true);
            e.blockList().clear();
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMobSpawn(CreatureSpawnEvent e) {
        if (e.getSpawnReason() == CreatureSpawnEvent.SpawnReason.NATURAL ||
            e.getSpawnReason() == CreatureSpawnEvent.SpawnReason.SPAWNER) {
            Lobby lobby = getLobby(e.getLocation());
            if (lobby != null && lobby.isEnabled() && lobby.isProtected("mob-spawn")) e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent e) {
        if (e.getClickedBlock() == null) return;
        Lobby lobby = getLobby(e.getClickedBlock().getLocation());
        if (shouldCancel(e.getPlayer(), lobby, "container") &&
            e.getClickedBlock().getType().name().contains("CHEST") ||
            e.getClickedBlock().getType().name().contains("SHULKER") ||
            e.getClickedBlock().getType().name().contains("BARREL")) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHangingBreak(HangingBreakEvent e) {
        Lobby lobby = getLobby(e.getEntity().getLocation());
        if (lobby != null && lobby.isEnabled()) {
            if (e.getEntity().getType().name().contains("ITEM_FRAME") && lobby.isProtected("itemframe")) e.setCancelled(true);
            if (e.getEntity().getType().name().contains("PAINTING") && lobby.isProtected("painting")) e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onArmorStand(PlayerInteractEntityEvent e) {
        if (e.getRightClicked().getType().name().contains("ARMOR_STAND")) {
            Lobby lobby = getLobby(e.getRightClicked().getLocation());
            if (shouldCancel(e.getPlayer(), lobby, "armorstand")) e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onVehicleDamage(VehicleDamageEvent e) {
        Lobby lobby = getLobby(e.getVehicle().getLocation());
        if (lobby != null && lobby.isEnabled() && lobby.isProtected("vehicle")) e.setCancelled(true);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        Lobby defaultLobby = plugin.getLobbyManager().getDefaultLobby();
        if (defaultLobby != null && defaultLobby.getSpawn() != null) {
            // Optional join teleport - configurable
            if (plugin.getConfigManager().getConfig().getBoolean("settings.join-teleport", true)) {
                player.teleport(defaultLobby.getSpawn());
            }
        }
        // Flight
        Lobby lobby = getLobby(player.getLocation());
        if (lobby != null && lobby.isFlightEnabled() && player.hasPermission("lobbyprotection.fly")) {
            player.setAllowFlight(true);
            player.setFlying(true);
        }
    }
}
