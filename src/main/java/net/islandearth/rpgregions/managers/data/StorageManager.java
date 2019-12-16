package net.islandearth.rpgregions.managers.data;

import net.islandearth.rpgregions.managers.data.account.RPGRegionsAccount;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentMap;

public interface StorageManager {

	CompletableFuture<RPGRegionsAccount> getAccount(UUID uuid);

	ConcurrentMap<UUID, RPGRegionsAccount> getCachedAccounts();

	void removeCachedAccount(UUID uuid);

	default String getDatabaseUuid(UUID uuid) {
		return uuid.toString().replace("-", "");
	}
}
