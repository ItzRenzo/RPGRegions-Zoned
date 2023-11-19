package net.islandearth.rpgregions.fauna;

import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.fauna.trigger.FaunaTrigger;
import net.islandearth.rpgregions.managers.data.region.WorldDiscovery;
import net.islandearth.rpgregions.translation.Translations;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.time.LocalDateTime;

public class FaunaDiscoverer implements Runnable {

    private final RPGRegions plugin;

    public FaunaDiscoverer(RPGRegions plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            final Audience audience = plugin.adventure().player(player);
            plugin.getManagers().getStorageManager().getAccount(player.getUniqueId()).thenAccept(account -> {
                for (FaunaInstance<?> fauna : plugin.getManagers().getFaunaCache().getFauna()) {
                    if (account.hasDiscovered(fauna.getIdentifier())) continue;
                    for (FaunaTrigger trigger : fauna.getTriggers()) {
                        if (trigger.testRepeatable(player, fauna)) {
                            WorldDiscovery discovery = new WorldDiscovery(LocalDateTime.now(), fauna.getIdentifier());
                            account.addDiscovery(discovery);
                            audience.showTitle(Title.title(Translations.FAUNA_DISCOVER_TITLE.get(player, fauna.getName()).get(0), Translations.FAUNA_DISCOVER_SUBTITLE.get(player, fauna.getName()).get(0)));
                            break;
                        }
                    }
                }
            });
        }
    }
}
