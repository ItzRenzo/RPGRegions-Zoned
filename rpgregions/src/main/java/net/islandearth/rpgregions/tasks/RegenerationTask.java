package net.islandearth.rpgregions.tasks;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.world.World;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.api.integrations.IntegrationType;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;

public class RegenerationTask implements Runnable {

    private final RPGRegions plugin;
    private final ConfiguredRegion region;

    public RegenerationTask(RPGRegions plugin, ConfiguredRegion region) {
        this.plugin = plugin;
        this.region = region;
    }

    @Override
    public void run() {
        if (region.doesRegenerate()) {
            IntegrationType integrationType = IntegrationType.valueOf(plugin.getConfig().getString("settings.integration.name").toUpperCase());
            if (integrationType == IntegrationType.WORLDGUARD) {
                ProtectedRegion protectedRegion = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(region.getWorld())).getRegion(region.getId());
                World world = BukkitAdapter.adapt(region.getWorld());
                EditSession session = WorldEdit.getInstance().getEditSessionFactory().getEditSession(world, Integer.MAX_VALUE);
                boolean result = world.regenerate(new CuboidRegion(world, protectedRegion.getMinimumPoint(), protectedRegion.getMaximumPoint()), session);
                if (!result) {
                    plugin.getLogger().severe("Could not regenerate region " + region.getId() + "!");
                }
                session.flushSession();
            } else {
                plugin.getLogger().warning("Regeneration only supports WorldGuard. Set regenerate to false in " + region.getId() + ".json to disable this message.");
            }
        }
    }
}
