package net.islandearth.rpgregions.gui;

import net.islandearth.rpgregions.RPGRegions;
import org.bukkit.entity.Player;

public abstract class RPGRegionsGUI {

    private final RPGRegions plugin;
    private final Player player;

    public RPGRegionsGUI(RPGRegions plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }

    public abstract void open();
}
