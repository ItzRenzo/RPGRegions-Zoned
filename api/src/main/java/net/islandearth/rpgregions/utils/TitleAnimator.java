package net.islandearth.rpgregions.utils;

import net.islandearth.rpgregions.api.IRPGRegionsAPI;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class TitleAnimator {

    public TitleAnimator(Player player, IRPGRegionsAPI plugin, List<String> titles, List<String> subtitles, int speed) {
        new BukkitRunnable() {
            int current = 0;
            @Override
            public void run() {
                String title = current < titles.size() ? titles.get(current) : "";
                String subtitle = current < subtitles.size() ? subtitles.get(current) : "";
                plugin.debug("Title is: " + title + " Subtitle is: " + subtitle);
                if (current >= titles.size()
                        && current >= subtitles.size()) {
                    plugin.debug("Cancelling! No more titles left to send.");
                    this.cancel();
                    return;
                }

                plugin.debug("Successful title send!");
                player.sendTitle(title,
                        subtitle,
                        plugin.getConfig().getInt("settings.server.discoveries.discovered.title.fadein"),
                        plugin.getConfig().getInt("settings.server.discoveries.discovered.title.stay"),
                        plugin.getConfig().getInt("settings.server.discoveries.discovered.title.fadeout"));
                current++;
            }
        }.runTaskTimer((JavaPlugin) plugin, 0L, speed);
    }
}
