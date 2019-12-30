package net.islandearth.rpgregions.managers;

import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.api.integrations.IntegrationManager;
import net.islandearth.rpgregions.api.integrations.IntegrationType;
import net.islandearth.rpgregions.managers.data.RPGRegionsCache;
import net.islandearth.rpgregions.managers.data.StorageManager;
import net.islandearth.rpgregions.managers.data.StorageType;

public class RPGRegionsManagers {

	private StorageManager storageManager;
	private IntegrationManager integrationManager;
	private RPGRegionsCache regionsCache;

	public RPGRegionsManagers(RPGRegions plugin) {
		StorageType.valueOf(plugin.getConfig().getString("settings.storage.mode").toUpperCase())
				.get()
				.ifPresent(storageManager1 -> storageManager = storageManager1);
		if (storageManager == null) throw new IllegalStateException("Could not find StorageManager!");

		IntegrationType.valueOf(plugin.getConfig().getString("integration").toUpperCase())
				.get()
				.ifPresent(integrationManager1 -> integrationManager = integrationManager1);
		if (integrationManager == null) throw new IllegalStateException("Could not find StorageManager!");
		
		this.regionsCache = new RPGRegionsCache(plugin);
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
