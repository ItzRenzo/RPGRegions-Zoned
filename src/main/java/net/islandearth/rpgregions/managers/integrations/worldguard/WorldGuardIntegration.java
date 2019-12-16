package net.islandearth.rpgregions.managers.integrations.worldguard;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.WorldGuard;
import net.islandearth.rpgregions.managers.integrations.IntegrationManager;
import org.bukkit.Location;

public class WorldGuardIntegration implements IntegrationManager {

	@Override
	public boolean isInRegion(Location location) {
		return WorldGuard.getInstance().getPlatform()
				.getRegionContainer()
				.get(BukkitAdapter.adapt(location.getWorld()))
				.getApplicableRegions(BlockVector3.at(location.getX(), location.getY(), location.getZ())).size() > 0;
	}
}
