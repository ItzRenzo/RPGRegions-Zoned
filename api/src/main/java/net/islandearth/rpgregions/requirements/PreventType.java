package net.islandearth.rpgregions.requirements;

import io.papermc.lib.PaperLib;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;

public enum PreventType {
    TELEPORT,
    PUSH,
    CANCEL;

    public void prevent(PlayerMoveEvent event) {
        if (event.getTo() == null) return;
        Player player = event.getPlayer();
        switch (this) {
            case TELEPORT:
                PaperLib.teleportAsync(player, event.getFrom());
                break;
            case PUSH:
                player.setVelocity(event.getTo().toVector().subtract(event.getFrom().toVector()).multiply(-3));
                break;
            case CANCEL:
                event.setCancelled(true);
                break;
        }
        player.spawnParticle(Particle.BARRIER, event.getTo().getBlock().getLocation().add(0.5, 0.5, 0.5), 1);
    }
}
