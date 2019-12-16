package net.islandearth.rpgregions.managers.data;

import net.islandearth.rpgregions.managers.data.account.RPGRegionsAccount;
import org.bukkit.entity.Player;

public interface StorageManager {

	RPGRegionsAccount getAccount(Player player);
}
