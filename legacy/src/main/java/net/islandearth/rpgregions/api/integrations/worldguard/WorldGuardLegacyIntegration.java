package net.islandearth.rpgregions.api.integrations.worldguard;

import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import net.islandearth.rpgregions.api.IRPGRegionsAPI;
import net.islandearth.rpgregions.api.events.RegionsEnterEvent;
import net.islandearth.rpgregions.api.integrations.IntegrationManager;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class WorldGuardLegacyIntegration implements IntegrationManager {

    private final IRPGRegionsAPI plugin;

    public WorldGuardLegacyIntegration(IRPGRegionsAPI plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean isInRegion(Location location) {
        return !this.getProtectedRegions(location).isEmpty();
    }

    @Override
    public void handleMove(PlayerMoveEvent pme) {
        Player player = pme.getPlayer();
        int oldX = pme.getFrom().getBlockX();
        int oldY = pme.getFrom().getBlockY();
        int oldZ = pme.getFrom().getBlockZ();
        int x = pme.getTo().getBlockX();
        int y = pme.getTo().getBlockY();
        int z = pme.getTo().getBlockZ();
        Set<ProtectedRegion> oldRegions = this.getProtectedRegions(new Location(player.getWorld(), oldX, oldY, oldZ));
        Set<ProtectedRegion> regions = this.getProtectedRegions(new Location(player.getWorld(), x, y, z));

        ConfiguredRegion prioritisedRegion = getPrioritisedRegion(pme.getTo());
        if (prioritisedRegion == null) return;
        List<String> stringRegions = new ArrayList<>();
        regions.forEach(region -> {
            if (!prioritisedRegion.getId().equals(region.getId())
                    && checkRequirements(pme, region.getId())) stringRegions.add(region.getId());
        });

        stringRegions.add(0, getPrioritisedRegion(pme.getTo()).getId());
        Bukkit.getPluginManager().callEvent(new RegionsEnterEvent(player, stringRegions, !oldRegions.equals(regions)));
    }

    @Override
    public ConfiguredRegion getPrioritisedRegion(Location location) {
        Set<ProtectedRegion> regions = this.getProtectedRegions(location);
        ProtectedRegion highest = null;
        for (ProtectedRegion region : regions) {
            if (highest == null) {
                highest = region;
                continue;
            }

            if (region.getPriority() >= highest.getPriority()) {
                highest = region;
            }
        }

        if (highest == null) return null;
        return plugin.getManagers().getRegionsCache().getConfiguredRegion(highest.getId());
    }

    @Override
    public boolean exists(World world, String region) {
        return WorldGuardPlugin.inst()
                .getRegionContainer()
                .get(world)
                .getRegions().containsKey(region);
    }

    private Set<ProtectedRegion> getProtectedRegions(Location location) {
        return WorldGuardPlugin.inst()
                .getRegionContainer()
                .get(location.getWorld())
                .getApplicableRegions(location)
                .getRegions();
    }

    @Override
    public Set<String> getAllRegionNames(org.bukkit.World world) {
        return WorldGuardPlugin.inst()
                .getRegionContainer()
                .get(world)
                .getRegions().keySet();
    }
}
