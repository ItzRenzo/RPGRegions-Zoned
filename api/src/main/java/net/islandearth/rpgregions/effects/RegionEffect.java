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

	public abstract void effect(Player player);

	public boolean isWearingRequired() {
		return wearingRequired;
	}

	public List<ItemStack> getIgnoreItems() {
		return ignoreItems;
	}

	public boolean shouldIgnore(ItemStack item) {
		return ignoreItems.contains(item);
	}

	public abstract String getName();
}
