package net.islandearth.rpgregions.api.integrations.worldguard;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.api.events.RegionsEnterEvent;
import net.islandearth.rpgregions.api.integrations.IntegrationManager;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import net.islandearth.rpgregions.requirements.DependencyRequirement;
import net.islandearth.rpgregions.requirements.RegionRequirement;
import net.islandearth.rpgregions.translation.Translations;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class WorldGuardIntegration implements IntegrationManager {

    private final RPGRegions plugin;

    public WorldGuardIntegration(RPGRegions plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean isInRegion(Location location) {
        return this.getProtectedRegions(location).size() > 0;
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

        List<String> stringRegions = new ArrayList<>();
        regions.forEach(region -> {
            ConfiguredRegion configuredRegion = plugin.getManagers().getRegionsCache().getConfiguredRegion(region.getId());
            if (configuredRegion != null && configuredRegion.getRequirements() != null) {
                for (RegionRequirement requirement : configuredRegion.getRequirements()) {
                    if (requirement instanceof DependencyRequirement) {
                        DependencyRequirement dependencyRequirement = (DependencyRequirement) requirement;
                        List<String> discoveries = new ArrayList<>();
                        RPGRegions.getAPI().getManagers().getStorageManager().getAccount(player.getUniqueId()).whenComplete((account, error) -> {
                            discoveries.addAll(account.getDiscoveredRegions().keySet());
                        }).exceptionally(error -> {
                            error.printStackTrace();
                            return null;
                        });

                        if (!player.hasPermission("rpgregions.bypassentry") && !dependencyRequirement.meetsRequirements(player, discoveries)) {
                            requirement.getPreventType().prevent(pme);
                            Translations.CANNOT_ENTER.send(player, requirement.getText(player));
                            return;
                        }
                    } else {
                        if (!player.hasPermission("rpgregions.bypassentry") && !requirement.meetsRequirements(player)) {
                            requirement.getPreventType().prevent(pme);
                            Translations.CANNOT_ENTER.send(player, requirement.getText(player));
                            return;
                        }
                    }
                }
            }
            stringRegions.add(region.getId());
        });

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
        return WorldGuard.getInstance()
                .getPlatform()
                .getRegionContainer()
                .get(BukkitAdapter.adapt(world))
                .getRegions().containsKey(region);
    }

    @Override
    public Set<String> getAllRegionNames(World world) {
        return WorldGuard.getInstance()
                .getPlatform()
                .getRegionContainer()
                .get(BukkitAdapter.adapt(world))
                .getRegions().keySet();
    }

    private Set<ProtectedRegion> getProtectedRegions(Location location) {
        return WorldGuard.getInstance()
                .getPlatform()
                .getRegionContainer()
                .get(BukkitAdapter.adapt(location.getWorld()))
                .getApplicableRegions(BlockVector3.at(location.getX(), location.getY(), location.getZ()))
                .getRegions();
    }
}
