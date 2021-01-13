package net.islandearth.rpgregions.gui;

import net.islandearth.rpgregions.RPGRegions;
import org.bukkit.entity.Player;

public abstract class RPGRegionsGUI {

    private final RPGRegions plugin;
    private final Player player;

    protected RPGRegionsGUI(RPGRegions plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    public RPGRegions getPlugin() {
        return plugin;
    }

    public Player getPlayer() {
        return player;
    }

    public abstract void open();
}
