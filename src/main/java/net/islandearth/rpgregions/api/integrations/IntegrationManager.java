package net.islandearth.rpgregions.api.integrations;

import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.Location;

import java.util.Set;

public interface IntegrationManager {

	boolean isInRegion(Location location);

	Set<ProtectedRegion> getProtectedRegions(Location location);
}
