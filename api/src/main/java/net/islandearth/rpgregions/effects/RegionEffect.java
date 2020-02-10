package net.islandearth.rpgregions.effects;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public abstract class RegionEffect {

	private final List<ItemStack> ignoreItems;

	public RegionEffect(List<ItemStack> ignoreItems) {
		this.ignoreItems = ignoreItems;
	}

	public abstract void effect(Player player);

	public List<ItemStack> getIgnoreItems() {
		return ignoreItems;
	}

	public boolean shouldIgnore(ItemStack item) {
		return ignoreItems.contains(item);
	}

	public abstract String getName();
}
