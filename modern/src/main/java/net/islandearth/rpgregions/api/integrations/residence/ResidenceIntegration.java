package net.islandearth.rpgregions.api.integrations.residence;

import com.bekvon.bukkit.residence.Residence;
import com.bekvon.bukkit.residence.protection.ClaimedResidence;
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

public class ResidenceIntegration implements IntegrationManager {

    private final RPGRegions plugin;

    public ResidenceIntegration(RPGRegions plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean isInRegion(Location location) {
        ClaimedResidence res = Residence.getInstance().getResidenceManager().getByLoc(location);
        return res != null;
    }

    @Override
    public void handleMove(PlayerMoveEvent pme) {
        Player player = pme.getPlayer();
        ClaimedResidence oldResidence = Residence.getInstance().getResidenceManager().getByLoc(pme.getFrom());
        ClaimedResidence residence = Residence.getInstance().getResidenceManager().getByLoc(pme.getTo());
        if (oldResidence == null || residence == null) return;

        List<String> stringResidence = new ArrayList<>();
        ConfiguredRegion configuredRegion = plugin.getManagers().getRegionsCache().getConfiguredRegion(residence.getName());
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
        stringResidence.add(residence.getName());

        Bukkit.getPluginManager().callEvent(new RegionsEnterEvent(player, stringResidence, !oldResidence.equals(residence)));
    }

    @Override
    public ConfiguredRegion getPrioritisedRegion(Location location) {
        ClaimedResidence res = Residence.getInstance().getResidenceManager().getByLoc(location);
        return plugin.getManagers().getRegionsCache().getConfiguredRegion(res.getName());
    }

    @Override
    public boolean exists(World location, String region) {
        ClaimedResidence res = Residence.getInstance().getResidenceManager().getByName(region);
        return res != null;
    }

    @Override
    public Set<String> getAllRegionNames(World world) {
        return Residence.getInstance().getResidenceManager().getResidences().keySet();
    }
}
