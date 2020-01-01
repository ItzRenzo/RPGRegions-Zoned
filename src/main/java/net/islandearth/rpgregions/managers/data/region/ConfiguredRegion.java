package net.islandearth.rpgregions.managers.data.region;

import net.islandearth.rpgregions.rewards.DiscoveryReward;

import java.util.List;

public class ConfiguredRegion {

	private String id;
	private List<DiscoveryReward> rewards;

	public void setId(String id) {
		this.id = id;
	}

	public String getId() {
		return id;
	}

	public void setRewards(List<DiscoveryReward> rewards) {
		this.rewards = rewards;
	}

	public List<DiscoveryReward> getRewards() {
		return rewards;
	}
}
