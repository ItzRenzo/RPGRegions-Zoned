package net.islandearth.rpgregions.effects;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public abstract class RegionEffect {

	private final boolean wearingRequired;
	private final List<ItemStack> ignoreItems;

	public RegionEffect(boolean wearingRequired, List<ItemStack> ignoreItems) {
		this.wearingRequired = wearingRequired;
		this.ignoreItems = ignoreItems;
	}

	/**
	 * Effects the specified player
	 * @param player
	 */
	public abstract void effect(Player player);

	/**
	 * Whether the items are required to be worn in armour slots
	 * @return whether items should be worn in armour slots
	 */
	public boolean isWearingRequired() {
		return wearingRequired;
	}

	/**
	 * The items that a player should have to not be effected
	 * @return ignored items
	 */
	public List<ItemStack> getIgnoreItems() {
		return ignoreItems;
	}

	/**
	 * Whether the ItemStack is within #getIgnoreItems()
	 * @param item
	 * @return true if item is ignored
	 */
	public boolean shouldIgnore(ItemStack item) {
		return ignoreItems.contains(item);
	}
	/**
	 * User friendly name of this effect.
	 * @return name of effect
	 */
	public abstract String getName();
}
