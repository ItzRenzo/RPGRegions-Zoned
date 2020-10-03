package net.islandearth.rpgregions.api.integrations.ultraregions;

import me.TechsCode.UltraRegions.UltraRegions;
import me.TechsCode.UltraRegions.selection.XYZ;
import me.TechsCode.UltraRegions.storage.ManagedWorld;
import me.TechsCode.UltraRegions.storage.Region;
import me.TechsCode.UltraRegions.storage.RegionQuery;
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
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class UltraRegionsIntegration implements IntegrationManager {

    private final RPGRegions plugin;

    public UltraRegionsIntegration(RPGRegions plugin) {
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
        List<Region> oldRegions = this.getProtectedRegions(new Location(player.getWorld(), oldX, oldY, oldZ));
        List<Region> regions = this.getProtectedRegions(new Location(player.getWorld(), x, y, z));

        List<String> stringRegions = new ArrayList<>();
        regions.forEach(region -> {
            ConfiguredRegion configuredRegion = plugin.getManagers().getRegionsCache().getConfiguredRegion(region.getName());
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
            stringRegions.add(region.getName());
        });

        Bukkit.getPluginManager().callEvent(new RegionsEnterEvent(player, stringRegions, !oldRegions.equals(regions)));
    }

    @Override
    public ConfiguredRegion getPrioritisedRegion(Location location) {
        List<Region> regions = this.getProtectedRegions(location);
        if (regions.isEmpty()) return null;
        return plugin.getManagers().getRegionsCache().getConfiguredRegion(regions.get(0).getName());
    }

    @Override
    public boolean exists(World location, String region) {
        Optional<ManagedWorld> world = UltraRegions.getAPI().getWorlds().find(location);
        if (world.isPresent()) {
            List<Region> regions = UltraRegions.getAPI().newRegionQuery(world.get()).getRegions().stream()
                    .filter(region1 -> !region1.getName().equals("Global") && region1.getName().equals(region))
                    .collect(Collectors.toList());
            return !regions.isEmpty();
        }
        return false;
    }

    @Override
    public Set<String> getAllRegionNames(World world) {
        Optional<ManagedWorld> managedWorld = UltraRegions.getAPI().getWorlds().find(world);
        Set<String> regions = new HashSet<>();
        if (managedWorld.isPresent()) {
            for (Region region : UltraRegions.getAPI().newRegionQuery(managedWorld.get()).getRegions()) {
                regions.add(region.getName());
            }
        }
        return regions;
    }

    private List<Region> getProtectedRegions(Location location) {
        Optional<ManagedWorld> world = UltraRegions.getAPI().getWorlds().find(location.getWorld());
        if (world.isPresent()) {
            RegionQuery query = UltraRegions.getAPI().newRegionQuery(world.get()).location(new XYZ(location.getX(), location.getY(), location.getZ()));
            return query.getRegions().stream().filter(region -> !region.getName().equals("Global")).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
