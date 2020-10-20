package net.islandearth.rpgregions.managers.regeneration;

import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import net.islandearth.rpgregions.regenerate.Regenerate;
import net.islandearth.rpgregions.tasks.RegenerationTask;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.List;

public class RegenerationManager {

    private final List<Integer> tasks;

    public RegenerationManager(RPGRegions plugin) {
        this.tasks = new ArrayList<>();
    }

    public void reload(RPGRegions plugin) {
        tasks.forEach(task -> Bukkit.getScheduler().cancelTask(task));
        tasks.clear();
        for (ConfiguredRegion configuredRegion1 : plugin.getManagers().getRegionsCache().getConfiguredRegions().values()) {
            if (configuredRegion1.getRegenerate() != null) {
                Regenerate regenerate = configuredRegion1.getRegenerate();
                if (regenerate.isOnDiscover()) continue;
                if (regenerate.getRegenerateInterval() < 5000) plugin.getLogger().warning("Region " + configuredRegion1.getId() + " has a very low regenerate interval! This may lag your server.");
                tasks.add(Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, new RegenerationTask(plugin, configuredRegion1), 0L, regenerate.getRegenerateInterval()));
            }
        }
    }
}
