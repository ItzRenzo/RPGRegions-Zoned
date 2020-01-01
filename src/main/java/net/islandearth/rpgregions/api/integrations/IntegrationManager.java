package net.islandearth.rpgregions.api.integrations;

import org.bukkit.Location;
import org.bukkit.event.player.PlayerMoveEvent;

public interface IntegrationManager {

	boolean isInRegion(Location location);

	void handleMove(PlayerMoveEvent pme);

}
