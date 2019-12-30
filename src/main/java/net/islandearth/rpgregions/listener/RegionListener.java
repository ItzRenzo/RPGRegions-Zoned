package net.islandearth.rpgregions.listener;

import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.api.event.RegionDiscoverEvent;
import net.islandearth.rpgregions.api.event.RegionsEnterEvent;
import net.islandearth.rpgregions.managers.data.region.Discovery;
import net.islandearth.rpgregions.managers.data.region.WorldDiscovery;
import net.islandearth.rpgregions.translation.Translations;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.time.Instant;
import java.util.Date;

public class RegionListener implements Listener {

	private final RPGRegions plugin;

	public RegionListener(RPGRegions plugin) {
		this.plugin = plugin;
	}

	/**
	 * Handles region discoveries on enter (WG 7).
	 */
	@EventHandler
	public void onEnter(RegionsEnterEvent ree) {
		Player player = ree.getPlayer();
		plugin.getManagers().getStorageManager().getAccount(player.getUniqueId()).thenAccept(account -> {
			for (Discovery discovery : account.getDiscoveredRegions()) {
				String region = discovery.getRegion();
				boolean has = false;
				for (ProtectedRegion protectedRegion : ree.getRegions()) {
					if (protectedRegion.getId().equals(region)) {
						has = true;
						break;
					}
				}

				if (!has) {
					account.addDiscovery(new WorldDiscovery(Date.from(Instant.now()), region));
					Bukkit.getPluginManager().callEvent(new RegionDiscoverEvent(player, region));
				}
			}
		});
	}

	@EventHandler
	public void onDiscover(RegionDiscoverEvent rde) {
		Player player = rde.getPlayer();
		String region = rde.getRegion();
		player.sendTitle(
				Translations.DISCOVERED_TITLE.get(player, region),
				Translations.DISCOVERED_SUBTITLE.get(player, region),
				plugin.getConfig().getInt("settings.server.discoveries.discovered.title.fadein"),
				plugin.getConfig().getInt("settings.server.discoveries.discovered.title.stay"),
				plugin.getConfig().getInt("settings.server.discoveries.discovered.title.fadeout")
		);
		
		player.playSound(
				player.getLocation(),
				Sound.valueOf(plugin.getConfig().getString("settings.server.discoveries.discovered.sound.name")),
				1,
				plugin.getConfig().getInt("settings.server.discoveries.discovered.sound.pitch")
		);
	}
}
