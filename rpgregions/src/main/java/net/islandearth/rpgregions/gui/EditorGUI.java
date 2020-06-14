package net.islandearth.rpgregions.gui;

import com.github.stefvanschie.inventoryframework.Gui;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.translation.Translations;
import org.bukkit.entity.Player;

public class EditorGUI extends RPGRegionsGUI {

	private final Gui gui;

	public EditorGUI(RPGRegions plugin, Player player) {
		super(plugin, player);
		this.gui = new Gui(plugin, 6, Translations.REGIONS.get(player));
	}
	
	@Override
	public void open() {
	
	}
}
