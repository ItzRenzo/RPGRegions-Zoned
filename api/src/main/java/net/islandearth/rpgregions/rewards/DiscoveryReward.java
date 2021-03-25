package net.islandearth.rpgregions.rewards;

import net.islandearth.rpgregions.api.IRPGRegionsAPI;
import net.islandearth.rpgregions.gui.IGuiEditable;
import org.bukkit.entity.Player;

public abstract class DiscoveryReward implements IGuiEditable {

	private final transient IRPGRegionsAPI api;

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
