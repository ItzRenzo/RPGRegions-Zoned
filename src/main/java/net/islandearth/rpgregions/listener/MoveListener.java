package net.islandearth.rpgregions.listener;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import net.islandearth.rpgregions.api.event.RegionEnterEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.Set;

public class MoveListener implements Listener {

	@EventHandler
	public void onMove(PlayerMoveEvent pme) {
		Player player = pme.getPlayer();
		int x = pme.getTo().getBlockX();
		int y = pme.getTo().getBlockY();
		int z = pme.getTo().getBlockZ();
		int oldX = pme.getFrom().getBlockX();
		int oldY = pme.getFrom().getBlockY();
		int oldZ = pme.getFrom().getBlockZ();
		Set<ProtectedRegion> prevRegions = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(player.getWorld())).getApplicableRegions(BlockVector3.at(oldX, oldY, oldZ)).getRegions();
		Set<ProtectedRegion> regions = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(player.getWorld())).getApplicableRegions(BlockVector3.at(x, y, z)).getRegions();
		if (prevRegions.equals(regions)) return;

		Bukkit.getPluginManager().callEvent(new RegionEnterEvent(player, regions));

	}
}