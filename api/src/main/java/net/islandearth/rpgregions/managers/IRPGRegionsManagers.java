package net.islandearth.rpgregions.managers;

import net.islandearth.rpgregions.api.integrations.IntegrationManager;
import net.islandearth.rpgregions.managers.data.IRPGRegionsCache;
import net.islandearth.rpgregions.managers.data.IStorageManager;

public interface IRPGRegionsManagers {

    IStorageManager getStorageManager();

    IntegrationManager getIntegrationManager();

    IRPGRegionsCache getRegionsCache();

    IRegenerationManager getRegenerationManager();
}
