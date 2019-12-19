package net.islandearth.rpgregions.api.event;

import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class RegionDiscoverEvent extends Event {

	private static final HandlerList HANDLER_LIST = new HandlerList();
	private final Player player;
	private final Set<ProtectedRegion> regions;
	
	public RegionDiscoverEvent(Player player, Set<ProtectedRegion> regions) {
		this.player = player;
		this.regions = regions;
	}
	
	public Player getPlayer() {
		return player;
	}

	public Set<ProtectedRegion> getRegion() {
		return regions;
	}

	@NotNull
	@Override
	public HandlerList getHandlers() {
		return HANDLER_LIST;
	}

	public static HandlerList getHandlerList() {
		return HANDLER_LIST;
	}

}