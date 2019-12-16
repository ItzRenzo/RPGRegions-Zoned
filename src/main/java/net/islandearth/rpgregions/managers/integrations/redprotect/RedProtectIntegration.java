package net.islandearth.rpgregions.managers.integrations.redprotect;

import net.islandearth.rpgregions.managers.integrations.IntegrationManager;
import org.bukkit.Location;

public class RedProtectIntegration implements IntegrationManager {
	@Override
	public boolean isInRegion(Location location) {
		return false;
	}
}
