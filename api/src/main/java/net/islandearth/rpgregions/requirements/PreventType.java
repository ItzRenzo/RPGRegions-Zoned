package net.islandearth.rpgregions.requirements;

import io.papermc.lib.PaperLib;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;

public enum PreventType {
    TELEPORT,
    TELEPORT_SYNC,
    PUSH,
    CANCEL;

    private static final String[] SPLIT_VERSION = Bukkit.getBukkitVersion().split("-")[0].split("\\.");
    private static final int VERSION_INT = Integer.parseInt(SPLIT_VERSION[1]);

    public void prevent(PlayerMoveEvent event) {
        if (event.getTo() == null) return;
        Player player = event.getPlayer();
        switch (this) {
            case TELEPORT -> PaperLib.teleportAsync(player, event.getFrom());
            case TELEPORT_SYNC -> player.teleport(event.getFrom());
            case PUSH -> player.setVelocity(event.getTo().toVector().subtract(event.getFrom().toVector()).multiply(-3));
            case CANCEL -> event.setCancelled(true);
        }

        if (VERSION_INT <= 17) {
            player.spawnParticle(Particle.valueOf("BARRIER"), event.getTo().getBlock().getLocation().add(0.5, 0.5, 0.5), 1);
        } else {
            player.spawnParticle(Particle.BLOCK_MARKER, event.getTo().getBlock().getLocation().add(0.5, 0.5, 0.5), 1, Material.BARRIER.createBlockData());
        }
    }
}
