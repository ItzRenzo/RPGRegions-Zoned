package net.islandearth.rpgregions.listener;

import net.islandearth.rpgregions.RPGRegions;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public class MoveListener implements Listener {

    private final RPGRegions plugin;

    public MoveListener(final RPGRegions plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        plugin.getManagers().getIntegrationManager().handleMove(event);
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent event) {
        plugin.getManagers().getIntegrationManager().handleMove(event);
    }
}