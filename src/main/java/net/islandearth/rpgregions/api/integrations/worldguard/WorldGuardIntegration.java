package net.islandearth.rpgregions.api.integrations.worldguard;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.api.event.RegionsEnterEvent;
import net.islandearth.rpgregions.api.integrations.IntegrationManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.Set;

public class WorldGuardIntegration implements IntegrationManager {

	private final RPGRegions plugin;
	
	public WorldGuardIntegration(RPGRegions plugin) {
		this.plugin = plugin;
	}
	
	@Override
	public boolean isInRegion(Location location) {
		return WorldGuard.getInstance().getPlatform()
				.getRegionContainer()
				.get(BukkitAdapter.adapt(location.getWorld()))
				.getApplicableRegions(BlockVector3.at(location.getX(), location.getY(), location.getZ())).size() > 0;
	}

	@Override
	public void handleMove(PlayerMoveEvent pme) {
		Player player = pme.getPlayer();
		int x = pme.getTo().getBlockX();
		int y = pme.getTo().getBlockY();
		int z = pme.getTo().getBlockZ();
		int oldX = pme.getFrom().getBlockX();
		int oldY = pme.getFrom().getBlockY();
		int oldZ = pme.getFrom().getBlockZ();
		Set<ProtectedRegion> prevRegions = this.getProtectedRegions(new Location(player.getWorld(), oldX, oldY, oldZ));
		Set<ProtectedRegion> regions = this.getProtectedRegions(new Location(player.getWorld(), x, y, z));
		if (prevRegions.equals(regions)) return;

		Bukkit.getPluginManager().callEvent(new RegionsEnterEvent(player, regions));
	}

	private Set<ProtectedRegion> getProtectedRegions(Location location) {
		Set<ProtectedRegion> regions = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(location.getWorld())).getApplicableRegions(BlockVector3.at(location.getX(), location.getY(), location.getZ())).getRegions();
		return regions;
	}
}
