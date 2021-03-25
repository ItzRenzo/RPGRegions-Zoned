package net.islandearth.rpgregions.rewards;

import net.islandearth.rpgregions.api.IRPGRegionsAPI;
import org.bukkit.entity.Player;

public abstract class DiscoveryReward {

	private final IRPGRegionsAPI api;

	public DiscoveryReward(IRPGRegionsAPI api) {
		this.api = api;
	}

	public IRPGRegionsAPI getAPI() {
		return api;
	}

	/**
	 * Awards this reward to the specified player
	 * @param player player to award to
	 */
	public abstract void award(Player player);

	/**
	 * User friendly name of this reward.
	 * @return name of reward
	 */
	public abstract String getName();
}
