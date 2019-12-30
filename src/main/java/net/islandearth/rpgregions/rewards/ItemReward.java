package net.islandearth.rpgregions.rewards;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ItemReward extends DiscoveryReward {
	
	private final ItemStack item;
	
	ItemReward(String region, ItemStack item) {
		super(region);
		this.item = item;
	}
	
	@Override
	void award(Player player) {
		player.getInventory().addItem(item).forEach((pos, item) -> {
			player.getLocation().getWorld().dropItemNaturally(player.getLocation(), item);
		});
	}
}
