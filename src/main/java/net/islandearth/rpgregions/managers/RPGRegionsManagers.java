package net.islandearth.rpgregions.managers;

import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.managers.data.StorageManager;
import net.islandearth.rpgregions.managers.data.StorageType;
import net.islandearth.rpgregions.managers.integrations.IntegrationManager;
import net.islandearth.rpgregions.managers.integrations.IntegrationType;

public class RPGRegionsManagers {

	private StorageManager storageManager;
	private IntegrationManager integrationManager;

	public RPGRegionsManagers(RPGRegions plugin) {
		StorageType.valueOf(plugin.getConfig().getString("storage").toUpperCase())
				.get()
				.ifPresent(storageManager1 -> storageManager = storageManager1);
		if (storageManager == null) throw new IllegalStateException("Could not find StorageManager!");

		IntegrationType.valueOf(plugin.getConfig().getString("integration").toUpperCase())
				.get()
				.ifPresent(integrationManager1 -> integrationManager = integrationManager1);
		if (integrationManager == null) throw new IllegalStateException("Could not find StorageManager!");
	}

	public StorageManager getStorageManager() {
		return storageManager;
	}

	public IntegrationManager getIntegrationManager() {
		return integrationManager;
	}
}
