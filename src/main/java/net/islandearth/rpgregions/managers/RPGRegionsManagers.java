package net.islandearth.rpgregions.managers;

import com.google.gson.Gson;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.api.integrations.IntegrationManager;
import net.islandearth.rpgregions.api.integrations.IntegrationType;
import net.islandearth.rpgregions.managers.data.RPGRegionsCache;
import net.islandearth.rpgregions.managers.data.StorageManager;
import net.islandearth.rpgregions.managers.data.StorageType;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import net.islandearth.rpgregions.rewards.DiscoveryReward;
import net.islandearth.rpgregions.rewards.ExperienceReward;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RPGRegionsManagers {

	private StorageManager storageManager;
	private IntegrationManager integrationManager;
	private RPGRegionsCache regionsCache;

	public RPGRegionsManagers(RPGRegions plugin) {
		StorageType.valueOf(plugin.getConfig().getString("settings.storage.mode").toUpperCase())
				.get()
				.ifPresent(storageManager1 -> storageManager = storageManager1);
		if (storageManager == null) throw new IllegalStateException("Could not find StorageManager!");

		IntegrationType.valueOf(plugin.getConfig().getString("settings.integration.name").toUpperCase())
				.get()
				.ifPresent(integrationManager1 -> integrationManager = integrationManager1);
		if (integrationManager == null) throw new IllegalStateException("Could not find IntegrationManager!");
		
		this.regionsCache = new RPGRegionsCache(plugin);

		File folder = new File(plugin.getDataFolder() + "/regions/");
		if (!folder.exists()) folder.mkdirs();

		List<DiscoveryReward> rewards = new ArrayList<>();
		rewards.add(new ExperienceReward(10));
		ConfiguredRegion configuredRegion = new ConfiguredRegion("docks-1", rewards);
		regionsCache.addConfiguredRegion(configuredRegion);
		File file1 = new File(plugin.getDataFolder() + "/regions/" + "docks-1" + ".json");
		if (!file1.exists()) {
			try {
				file1.createNewFile();
				Gson gson = plugin.getGson();
				gson.toJson(configuredRegion, new FileWriter(file1));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

		for (File file : folder.listFiles()) {
			// Exclude non-json files
			if (file.getName().endsWith(".json")) {
				try {
					ConfiguredRegion region = plugin.getGson().fromJson(new FileReader(file), ConfiguredRegion.class);
					regionsCache.addConfiguredRegion(region);
				} catch (Exception e) {
					plugin.getLogger().severe("Error loading region config " + file.getName() + ":");
					e.printStackTrace();
				}
			}
		}
	}

	public StorageManager getStorageManager() {
		return storageManager;
	}

	public IntegrationManager getIntegrationManager() {
		return integrationManager;
	}
	
	public RPGRegionsCache getRegionsCache() {
		return regionsCache;
	}
}
