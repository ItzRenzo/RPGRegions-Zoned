package net.islandearth.rpgregions.managers;

import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.api.integrations.IntegrationManager;
import net.islandearth.rpgregions.api.integrations.IntegrationType;
import net.islandearth.rpgregions.managers.data.RPGRegionsCache;
import net.islandearth.rpgregions.managers.data.StorageManager;
import net.islandearth.rpgregions.managers.data.StorageType;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;

import java.io.File;
import java.io.FileReader;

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

		for (File file : folder.listFiles()) {
			// Exclude non-json files
			if (file.getName().endsWith(".json")) {
				try {
					ConfiguredRegion region = plugin.getGson().fromJson(new FileReader(file), ConfiguredRegion.class);
					plugin.getManagers().getRegionsCache().addConfiguredRegion(region);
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
