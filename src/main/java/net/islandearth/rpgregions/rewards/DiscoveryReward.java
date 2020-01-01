package net.islandearth.rpgregions.rewards;

import org.bukkit.entity.Player;

public abstract class DiscoveryReward {
	
	public abstract void award(Player player);

	public abstract String getName();
}
