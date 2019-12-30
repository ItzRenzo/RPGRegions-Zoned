package net.islandearth.rpgregions.rewards;

import org.bukkit.entity.Player;

public abstract class DiscoveryReward {
	
	private final String region;
	
	DiscoveryReward(String region) {
		this.region = region;
	}
	
	public String getRegion() {
		return region;
	}
	
	abstract void award(Player player);
}
