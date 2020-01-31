package net.islandearth.rpgregions.api.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class RegionDiscoverEvent extends Event {

	private static final HandlerList HANDLER_LIST = new HandlerList();
	private final Player player;
	private final String region;
	
	public RegionDiscoverEvent(Player player, String region) {
		this.player = player;
		this.region = region;
	}

	public Player getPlayer() {
		return player;
	}

	public String getRegion() {
		return region;
	}

	@Override
	public HandlerList getHandlers() {
		return HANDLER_LIST;
	}

	public static HandlerList getHandlerList() {
		return HANDLER_LIST;
	}

}