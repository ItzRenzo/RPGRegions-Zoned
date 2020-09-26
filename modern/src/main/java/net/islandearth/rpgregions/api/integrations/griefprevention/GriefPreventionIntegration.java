package net.islandearth.rpgregions.api.integrations.griefprevention;

import me.ryanhamshire.GriefPrevention.Claim;
import me.ryanhamshire.GriefPrevention.GriefPrevention;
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
import java.util.Set;

public class GriefPreventionIntegration implements IntegrationManager {

    private final RPGRegions plugin;

    public GriefPreventionIntegration(RPGRegions plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean isInRegion(Location location) {
        Claim claim = GriefPrevention.instance.dataStore.getClaimAt(location, false, null);
        return claim != null;
    }

    @Override
    public void handleMove(PlayerMoveEvent pme) {
        Player player = pme.getPlayer();
        Claim oldClaim = GriefPrevention.instance.dataStore.getClaimAt(pme.getFrom(), false, null);
        Claim claim = GriefPrevention.instance.dataStore.getClaimAt(pme.getTo(), false, null);
        if (oldClaim == null || claim == null) return;

        List<String> stringClaim = new ArrayList<>();
        ConfiguredRegion configuredRegion = plugin.getManagers().getRegionsCache().getConfiguredRegion("" + claim.getID());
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
        stringClaim.add("" + claim.getID());

        Bukkit.getPluginManager().callEvent(new RegionsEnterEvent(player, stringClaim, !oldClaim.equals(claim)));
    }

    @Override
    public ConfiguredRegion getPrioritisedRegion(Location location) {
        Claim claim = GriefPrevention.instance.dataStore.getClaimAt(location, false, null);
        return plugin.getManagers().getRegionsCache().getConfiguredRegions().get("" + claim.getID());
    }

    @Override
    public boolean exists(World location, String region) {
        Claim claim = GriefPrevention.instance.dataStore.getClaim(Long.parseLong(region));
        return claim != null;
    }

    @Override
    public Set<String> getAllRegionNames(World world) {
        Set<String> claims = new HashSet<>();
        for (Claim claim : GriefPrevention.instance.dataStore.getClaims()) {
            claims.add("" + claim.getID());
        }
        return claims;
    }
}
