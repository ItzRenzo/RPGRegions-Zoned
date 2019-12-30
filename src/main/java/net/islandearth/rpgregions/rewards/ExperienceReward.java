package net.islandearth.rpgregions.rewards;

import org.bukkit.entity.Player;

public class ExperienceReward extends DiscoveryReward {
	
	private final int xp;
	
	ExperienceReward(String region, int xp) {
		super(region);
		this.xp = xp;
	}
	
	@Override
	void award(Player player) {
		player.giveExp(xp);
	}
}
