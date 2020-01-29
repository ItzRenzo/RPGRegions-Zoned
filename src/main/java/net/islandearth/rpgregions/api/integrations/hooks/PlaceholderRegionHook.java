package net.islandearth.rpgregions.api.integrations.hooks;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.managers.data.account.RPGRegionsAccount;
import org.bukkit.entity.Player;

import java.util.concurrent.ExecutionException;

public class PlaceholderRegionHook extends PlaceholderExpansion {
	
	private final RPGRegions plugin;
	
	public PlaceholderRegionHook(RPGRegions plugin) {
		this.plugin = plugin;
	}
	
	@Override
	public boolean persist() {
		return true;
	}
	
	@Override
	public boolean canRegister() {
		return true;
	}
	
	@Override
	public String getAuthor() {
		return plugin.getDescription().getAuthors().toString();
	}
	
	@Override
	public String getIdentifier() {
		return "rpgregions";
	}
	
	@Override
	public String getVersion() {
		return plugin.getDescription().getVersion();
	}
	
	@Override
	public String onPlaceholderRequest(Player player, String identifier) {
		if (player == null) return "";

		switch (identifier.toLowerCase()) {
			case "region":
				return plugin.getManagers().getIntegrationManager().getPrioritisedRegion(player.getLocation()).getCustomName();
			case "discovered_count":
				// We have to do a blocking operation :(
				try {
					RPGRegionsAccount account = plugin.getManagers().getStorageManager().getAccount(player.getUniqueId()).get();
					return String.valueOf(account.getDiscoveredRegions().size());
				} catch (InterruptedException | ExecutionException e) {
					e.printStackTrace();
				}
			default:
				return null;
		}
	}
}
