package net.islandearth.rpgregions.listener;

import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.api.events.RegionDiscoverEvent;
import net.islandearth.rpgregions.api.events.RegionsEnterEvent;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import net.islandearth.rpgregions.managers.data.region.Discovery;
import net.islandearth.rpgregions.managers.data.region.WorldDiscovery;
import net.islandearth.rpgregions.utils.TitleAnimator;
import net.islandearth.rpgregions.utils.XSound;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RegionListener implements Listener {

	private final RPGRegions plugin;

	public RegionListener(RPGRegions plugin) {
		this.plugin = plugin;
	}

	/**
	 * Handles region discoveries on enter.
	 */
	@EventHandler
	public void onEnter(RegionsEnterEvent ree) {
		Player player = ree.getPlayer();
		plugin.getManagers().getStorageManager().getAccount(player.getUniqueId()).thenAccept(account -> {
			for (String region : ree.getRegions()) {
				if (plugin.getManagers().getRegionsCache().getConfiguredRegions().containsKey(region)) {
					boolean has = false;
					for (Discovery discoveredRegion : account.getDiscoveredRegions().values()) {
						if (discoveredRegion.getRegion().equals(region)) {
							has = true;
							break;
						}
					}

					ConfiguredRegion configuredRegion = plugin.getManagers().getRegionsCache().getConfiguredRegions().get(region);
					if (configuredRegion.getEffects() != null) {
						configuredRegion.getEffects().forEach(regionEffect -> {
							boolean canEffect = true;
							if (regionEffect.isWearingRequired()) {
								for (ItemStack itemStack : player.getInventory().getArmorContents()) {
									if (regionEffect.shouldIgnore(itemStack)) {
										canEffect = false;
										break;
									}
								}

								if (canEffect) regionEffect.effect(player);
								return;
							}

							for (ItemStack itemStack : player.getInventory()) {
								if (regionEffect.shouldIgnore(itemStack)) {
									canEffect = false;
									break;
								}
							}

							if (canEffect) regionEffect.effect(player);
						});
					}

					if (configuredRegion.alwaysShowTitles() && ree.hasChanged() && has) {
						this.sendTitles(player, configuredRegion, false);
					}

					if (!has && configuredRegion.isDiscoverable()) {
						LocalDateTime date = LocalDateTime.now();
						DateTimeFormatter format = DateTimeFormatter.ofPattern(plugin.getConfig().getString("settings.server.discoveries.date.format"));

						String formattedDate = date.format(format);
						account.addDiscovery(new WorldDiscovery(formattedDate, region));
						Bukkit.getPluginManager().callEvent(new RegionDiscoverEvent(player, region));
					}
				}
			}
		});
	}

	@EventHandler
	public void onDiscover(RegionDiscoverEvent rde) {
		Player player = rde.getPlayer();
		String region = rde.getRegion();
		if (plugin.getManagers().getRegionsCache().getConfiguredRegions().containsKey(region)) {
			ConfiguredRegion configuredRegion = plugin.getManagers().getRegionsCache().getConfiguredRegion(region);
			this.sendTitles(player, configuredRegion, true);

			if (configuredRegion.getSound() == null) {
				player.playSound(
						player.getLocation(),
						XSound.valueOf(plugin.getConfig().getString("settings.server.discoveries.discovered.sound.name")).parseSound(),
						1,
						plugin.getConfig().getInt("settings.server.discoveries.discovered.sound.pitch")
				);
			} else {
				player.playSound(
						player.getLocation(),
						configuredRegion.getSound(),
						1,
						plugin.getConfig().getInt("settings.server.discoveries.discovered.sound.pitch")
				);
			}

			if (configuredRegion.getRewards() != null) configuredRegion.getRewards().forEach(reward -> reward.award(player));
		}
	}

	private void sendTitles(Player player, ConfiguredRegion configuredRegion, boolean discovered) {
		if (!discovered) {
			List<String> discoveredTitle = configuredRegion.getDiscoveredTitle(player);
			List<String> discoveredSubtitle = configuredRegion.getDiscoveredSubtitle(player);
			new TitleAnimator(player,
					plugin,
					discoveredTitle,
					discoveredSubtitle,
					plugin.getConfig().getInt("settings.server.discoveries.discovered.title.animation_speed"));
			return;
		}
		
		List<String> title = configuredRegion.getTitle(player);
		List<String> subtitle = configuredRegion.getSubtitle(player);
		new TitleAnimator(player,
				plugin,
				title,
				subtitle,
				plugin.getConfig().getInt("settings.server.discoveries.discovered.title.animation_speed"));
	}
}
