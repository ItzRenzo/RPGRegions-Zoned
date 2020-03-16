package net.islandearth.rpgregions.requirements;

import io.papermc.lib.PaperLib;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.util.Vector;

public enum PreventType {
    TELEPORT,
    PUSH;

    public void prevent(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        switch (this) {
            case TELEPORT:
                PaperLib.teleportAsync(player, event.getFrom());
                break;
            case PUSH:
                Vector vector = event.getTo().toVector().subtract(player.getLocation().toVector()).normalize();
                player.setVelocity(vector.multiply(0.5));
                break;
        }
    }
}
