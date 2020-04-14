package net.islandearth.rpgregions.effects;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.List;

public class PotionRegionEffect extends RegionEffect {

	private final PotionEffect potionEffect;

	public PotionRegionEffect(PotionEffect potionEffect, boolean wearingRequired, List<ItemStack> ignoreItems) {
		super(wearingRequired, ignoreItems);
		this.potionEffect = potionEffect;
	}

	public PotionEffect getPotionEffect() {
		return potionEffect;
	}

	@Override
	public void effect(Player player) {
		if (this.isIgnorePerm() || player.hasPermission(this.getPermission())) {
			player.addPotionEffect(potionEffect);
		}
	}

	@Override
	public String getName() {
		return "PotionRegionEffect";
	}
}
