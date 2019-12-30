package net.islandearth.rpgregions.api.integrations.worldguard;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.api.integrations.IntegrationManager;
import org.bukkit.Location;

import java.util.HashSet;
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
	public Set<ProtectedRegion> getProtectedRegions(Location location) {
		Set<ProtectedRegion> regions = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(location.getWorld())).getApplicableRegions(BlockVector3.at(location.getX(), location.getY(), location.getZ())).getRegions();
		return regions;
	}
}
