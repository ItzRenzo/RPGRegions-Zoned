package net.islandearth.rpgregions.managers.data.yml;

import net.islandearth.rpgregions.managers.data.StorageManager;
import net.islandearth.rpgregions.managers.data.account.RPGRegionsAccount;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentMap;

public class YamlStorage implements StorageManager {

	@Override
	public CompletableFuture<RPGRegionsAccount> getAccount(UUID uuid) {
		return null;
	}

	@Override
	public ConcurrentMap<UUID, RPGRegionsAccount> getCachedAccounts() {
		return null;
	}

	@Override
	public void removeCachedAccount(UUID uuid) {

	}
}
