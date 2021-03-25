package net.islandearth.rpgregions.rewards;

import net.islandearth.rpgregions.api.IRPGRegionsAPI;
import org.bukkit.entity.Player;

public class ExperienceReward extends DiscoveryReward {
	
	private final int xp;

	public ExperienceReward(IRPGRegionsAPI api) {
		super(api);
		this.xp = 20;
	}

	public ExperienceReward(IRPGRegionsAPI api, int xp) {
		super(api);
		this.xp = xp;
	}
	
	@Override
	public void award(Player player) {
		player.giveExp(xp);
	}

	@Override
	public String getName() {
		return "Experience";
	}
}
