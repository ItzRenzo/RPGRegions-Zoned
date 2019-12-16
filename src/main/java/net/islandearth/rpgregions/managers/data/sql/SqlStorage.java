package net.islandearth.rpgregions.managers.data.sql;

import co.aikar.idb.*;
import com.google.common.collect.ImmutableMap;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.managers.data.StorageManager;
import net.islandearth.rpgregions.managers.data.account.RPGRegionsAccount;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class SqlStorage implements StorageManager {

	private ConcurrentMap<UUID, RPGRegionsAccount> cachedAccounts = new ConcurrentHashMap<>();

	public SqlStorage() {
		RPGRegions plugin = JavaPlugin.getPlugin(RPGRegions.class);
		DatabaseOptions options = DatabaseOptions.builder().mysql(plugin.getConfig().getString("sql.user"),
				plugin.getConfig().getString("sql.pass"),
				plugin.getConfig().getString("sql.db"),
				plugin.getConfig().getString("sql.host") + ":" + plugin.getConfig().getString("sql.port")).build();
		Database db = PooledDatabaseOptions.builder().options(options).createHikariDatabase();
		DB.setGlobalDatabase(db);
		try {
			db.executeUpdate("CREATE TABLE IF NOT EXISTS Discoveries (uuid varchar(32) NOT NULL, region varchar(32) NOT NULL, time datetime NOT NULL, PRIMARY KEY(uuid))");
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	@Override
	public CompletableFuture<RPGRegionsAccount> getAccount(UUID uuid) {
		CompletableFuture<RPGRegionsAccount> future = new CompletableFuture<>();
		if (cachedAccounts.containsKey(uuid)) {
			future.complete(cachedAccounts.get(uuid));
		} else {
			DB.getResultsAsync("SELECT region FROM Discoveries WHERE uuid = ?", getDatabaseUuid(uuid)).whenComplete((results, error) -> {
				List<String> regions = new ArrayList<>();
				for (DbRow row : results) {
					regions.add(row.getString("region"));
				}

				RPGRegionsAccount account = new RPGRegionsAccount(uuid, regions);
				cachedAccounts.put(uuid, account);
				future.complete(account);
			});
		}
		return future;
	}

	@Override
	public ConcurrentMap<UUID, RPGRegionsAccount> getCachedAccounts() {
		return (ConcurrentMap<UUID, RPGRegionsAccount>) ImmutableMap.copyOf(cachedAccounts);
	}

	@Override
	public void removeCachedAccount(UUID uuid) {
		//TODO save new regions
		cachedAccounts.remove(uuid);
	}
}
