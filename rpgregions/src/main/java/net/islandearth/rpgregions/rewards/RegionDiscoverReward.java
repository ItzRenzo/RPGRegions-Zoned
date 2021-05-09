package net.islandearth.rpgregions.rewards;

import net.islandearth.rpgregions.api.IRPGRegionsAPI;
import net.islandearth.rpgregions.api.RPGRegionsAPI;
import net.islandearth.rpgregions.gui.GuiEditable;
import net.islandearth.rpgregions.managers.data.region.WorldDiscovery;
import org.bukkit.entity.Player;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RegionDiscoverReward extends DiscoveryReward {

    @GuiEditable("Region")
    private String region;

    public RegionDiscoverReward(IRPGRegionsAPI api) {
        super(api);
    }

    @Override
    public String getName() {
        return "Region Discovery";
    }

    @Override
    public void award(Player player) {
        IRPGRegionsAPI api = RPGRegionsAPI.getAPI();
        api.getManagers().getStorageManager().getAccount(player.getUniqueId()).thenAccept(account -> {
            LocalDateTime date = LocalDateTime.now();
            DateTimeFormatter format = DateTimeFormatter.ofPattern(api.getConfig().getString("settings.server.discoveries.date.format"));

            String formattedDate = date.format(format);
            account.addDiscovery(new WorldDiscovery(formattedDate, region));
        });
    }
}
