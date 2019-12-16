package net.islandearth.rpgregions.managers.data.sql;

import co.aikar.idb.DB;
import co.aikar.idb.Database;
import co.aikar.idb.DatabaseOptions;
import co.aikar.idb.PooledDatabaseOptions;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.managers.data.StorageManager;
import net.islandearth.rpgregions.managers.data.account.RPGRegionsAccount;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class SqlStorage implements StorageManager {

	public SqlStorage() {
		RPGRegions plugin = JavaPlugin.getPlugin(RPGRegions.class);
		DatabaseOptions options = DatabaseOptions.builder().mysql(plugin.getConfig().getString("sql.user"),
				plugin.getConfig().getString("sql.pass"),
				plugin.getConfig().getString("sql.db"),
				plugin.getConfig().getString("sql.host") + ":" + plugin.getConfig().getString("sql.port")).build();
		Database db = PooledDatabaseOptions.builder().options(options).createHikariDatabase();
		DB.setGlobalDatabase(db);
		//TODO make table
	}

	@Override
	public RPGRegionsAccount getAccount(Player player) {
		return null;
	}
}
