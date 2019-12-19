package net.islandearth.rpgregions.managers.data.yml;

import com.google.common.collect.ImmutableMap;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.managers.data.StorageManager;
import net.islandearth.rpgregions.managers.data.account.RPGRegionsAccount;
import net.islandearth.rpgregions.managers.data.region.Discovery;
import net.islandearth.rpgregions.managers.data.region.WorldDiscovery;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class YamlStorage implements StorageManager {

	private ConcurrentMap<UUID, RPGRegionsAccount> cachedAccounts = new ConcurrentHashMap<>();

	public YamlStorage() {
		RPGRegions plugin = JavaPlugin.getPlugin(RPGRegions.class);
		File dataFile = new File(plugin.getDataFolder() + "/accounts/");
		if (!dataFile.exists()) {
			if (!dataFile.mkdirs()) {
				plugin.getLogger().warning("Could not create " + plugin.getDataFolder() + "/accounts/ folder!");
			}
		}
	}

	@Override
	public CompletableFuture<RPGRegionsAccount> getAccount(UUID uuid) {
		CompletableFuture<RPGRegionsAccount> future = new CompletableFuture<>();
		if (cachedAccounts.containsKey(uuid)) {
			future.complete(cachedAccounts.get(uuid));
		} else {
			File file = new File(JavaPlugin.getPlugin(RPGRegions.class).getDataFolder() + "/accounts/" + uuid.toString() + ".yml");
			FileConfiguration config = YamlConfiguration.loadConfiguration(file);
			List<Discovery> regions = new ArrayList<>();
			for (String results : config.getStringList("Discoveries")) {
				String[] data = results.split(";");
				Date time = Date.valueOf(data[0]);
				String region = data[1];
				regions.add(new WorldDiscovery(time, region));
			}

			RPGRegionsAccount account = new RPGRegionsAccount(uuid, regions);
			cachedAccounts.put(uuid, account);
			future.complete(account);
		}
		return future;
	}

	@Override
	public ConcurrentMap<UUID, RPGRegionsAccount> getCachedAccounts() {
		return (ConcurrentMap<UUID, RPGRegionsAccount>) ImmutableMap.copyOf(cachedAccounts);
	}

	@Override
	public void removeCachedAccount(UUID uuid) {
		RPGRegionsAccount account = cachedAccounts.get(uuid);
		File file = new File(JavaPlugin.getPlugin(RPGRegions.class).getDataFolder() + "/accounts/" + uuid.toString() + ".yml");
		FileConfiguration config = YamlConfiguration.loadConfiguration(file);
		List<Discovery> current = new ArrayList<>();
		for (String results : config.getStringList("Discoveries")) {
			String[] data = results.split(";");
			Date time = Date.valueOf(data[0]);
			String region = data[1];
			current.add(new WorldDiscovery(time, region));
		}

		List<String> newData = config.getStringList("Discoveries");
		for (Discovery region : account.getDiscoveredRegions()) {
			if (!current.contains(region)) {
				newData.add(region.getDate().toString() + ";" + region.getRegion());
			}
		}

		config.set("Discoveries", newData);
		try {
			config.save(file);
		} catch (IOException e) {
			e.printStackTrace();
		}
		cachedAccounts.remove(uuid);
	}
}
