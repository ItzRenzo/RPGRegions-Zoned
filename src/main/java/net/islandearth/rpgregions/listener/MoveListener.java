package net.islandearth.rpgregions.listener;

import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.api.event.RegionsEnterEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.Set;

public class MoveListener implements Listener {

	private final RPGRegions plugin;

	public MoveListener(RPGRegions plugin) {
		this.plugin = plugin;
	}

	@EventHandler
	public void onMove(PlayerMoveEvent pme) {
		Player player = pme.getPlayer();
		int x = pme.getTo().getBlockX();
		int y = pme.getTo().getBlockY();
		int z = pme.getTo().getBlockZ();
		int oldX = pme.getFrom().getBlockX();
		int oldY = pme.getFrom().getBlockY();
		int oldZ = pme.getFrom().getBlockZ();
		Set<ProtectedRegion> prevRegions = plugin.getManagers().getIntegrationManager().getProtectedRegions(new Location(player.getWorld(), oldX, oldY, oldZ));
		Set<ProtectedRegion> regions = plugin.getManagers().getIntegrationManager().getProtectedRegions(new Location(player.getWorld(), x, y, z));
		if (prevRegions.equals(regions)) return;

		Bukkit.getPluginManager().callEvent(new RegionsEnterEvent(player, regions));

	}
}