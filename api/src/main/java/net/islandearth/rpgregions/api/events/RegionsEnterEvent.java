package net.islandearth.rpgregions.api.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.Collections;
import java.util.List;

public class RegionsEnterEvent extends Event {

	private static final HandlerList HANDLER_LIST = new HandlerList();
	private final Player player;
	private final List<String> regions;
	private final boolean hasChanged;

	public RegionsEnterEvent(Player player, List<String> regions, boolean hasChanged) {
		this.player = player;
		this.regions = regions;
		this.hasChanged = hasChanged;
	}

	public RegionsEnterEvent(Player player, String region, boolean hasChanged) {
		this.player = player;
		this.regions = Collections.singletonList(region);
		this.hasChanged = hasChanged;
	}

	public Player getPlayer() {
		return player;
	}

	public List<String> getRegions() {
		return regions;
	}

	public String getPriority() {
		return regions.get(0);
	}

	public boolean hasChanged() {
		return hasChanged;
	}

	@Override
	public HandlerList getHandlers() {
		return HANDLER_LIST;
	}

	public static HandlerList getHandlerList() {
		return HANDLER_LIST;
	}
}