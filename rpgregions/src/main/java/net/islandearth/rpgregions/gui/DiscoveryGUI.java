package net.islandearth.rpgregions.gui;

import com.github.stefvanschie.inventoryframework.Gui;
import com.github.stefvanschie.inventoryframework.GuiItem;
import com.github.stefvanschie.inventoryframework.pane.PaginatedPane;
import com.github.stefvanschie.inventoryframework.pane.StaticPane;
import io.papermc.lib.PaperLib;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import net.islandearth.rpgregions.translation.Translations;
import net.islandearth.rpgregions.utils.ItemStackBuilder;
import net.islandearth.rpgregions.utils.XMaterial;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.List;

public class DiscoveryGUI extends RPGRegionsGUI {
	
	private final Gui gui;
	
	public DiscoveryGUI(RPGRegions plugin, Player player) {
		super(plugin, player);
		this.gui = new Gui(plugin, 6, Translations.REGIONS.get(player));
		PaginatedPane pane = new PaginatedPane(0, 0, 9, 5);
		StaticPane back = new StaticPane(0, 5, 1, 1);
		StaticPane forward = new StaticPane(8, 5, 1, 1);
		
		back.addItem(new GuiItem(new ItemStackBuilder(XMaterial.valueOf(
				plugin.getConfig().getString("settings.server.gui.back")).parseMaterial())
				.withName(Translations.PREVIOUS_PAGE.get(player))
				.build(), event -> {
			event.setCancelled(true);
			if (pane.getPages() == 1) return;
			
			pane.setPage(pane.getPage() - 1);
			
			if (pane.getPage() == 0) {
				back.setVisible(false);
			}
			
			forward.setVisible(true);
			gui.update();
		}), 0, 0);
		
		back.setVisible(false);
		
		forward.addItem(new GuiItem(new ItemStackBuilder(XMaterial.valueOf(
				plugin.getConfig().getString("settings.server.gui.back")).parseMaterial())
				.withName(Translations.NEXT_PAGE.get(player))
				.build(), event -> {
			event.setCancelled(true);
			if (pane.getPages() == 1) return;
			
			pane.setPage(pane.getPage() + 1);
			
			if (pane.getPage() == pane.getPages() - 1) {
				forward.setVisible(false);
			}
			
			back.setVisible(true);
			gui.update();
		}), 0, 0);
		
		gui.addPane(back);
		gui.addPane(forward);
		
		plugin.getManagers().getStorageManager().getAccount(player.getUniqueId()).thenAccept(account -> {
			List<GuiItem> items = new ArrayList<>();
			for (ConfiguredRegion configuredRegion : plugin.getManagers().getRegionsCache().getConfiguredRegions().values()) {
				boolean hasDiscovered = account.getDiscoveredRegions().containsKey(configuredRegion.getId());
				if (!hasDiscovered && !player.hasPermission("rpgregions.show")) continue;
				if (configuredRegion.isHidden()) continue;
				
				ChatColor colour = hasDiscovered
						? ChatColor.GREEN
						: ChatColor.RED;
				String lore = account.getDiscoveredRegions().containsKey(configuredRegion.getId())
						? Translations.DISCOVERED_ON.get(player,
						account.getDiscoveredRegions().get(configuredRegion.getId()).getDate())
						: null;
				String lore2 = configuredRegion.isShowCoords()
						&& player.hasPermission("rpgregions.showloc")
						? ChatColor.GRAY + "" + configuredRegion.getX() + ", " + configuredRegion.getZ()
						: null;
				String hint = configuredRegion.isShowHint()
						&& player.hasPermission("rpgregions.showhint")
						&& !hasDiscovered
						? ChatColor.translateAlternateColorCodes('&', configuredRegion.getHint())
						: null;
				String teleport = configuredRegion.isTeleportable()
						&& player.hasPermission("rpgregions.teleport")
						&& hasDiscovered
						? Translations.TELEPORT.get(player)
						: null;
				items.add(new GuiItem(new ItemStackBuilder(configuredRegion.getIcon())
						.withName(colour + configuredRegion.getCustomName())
						.withLore(lore)
						.withLore(lore2)
						.withLore(hint)
						.withLore(" ")
						.withLore(teleport)
						.addFlags(ItemFlag.HIDE_ATTRIBUTES)
						.build(),
						event -> {
							if (configuredRegion.isTeleportable()
									&& player.hasPermission("rpgregions.teleport")
									&& hasDiscovered) {
								int x = configuredRegion.getX();
								int y = configuredRegion.getY();
								int z = configuredRegion.getZ();
								if (configuredRegion.getWorld() == null) Translations.CANNOT_TELEPORT.send(player);
								else PaperLib.teleportAsync(player, new Location(configuredRegion.getWorld(), x, y, z));
							}
							
							event.setCancelled(true);
						}));
			}
			
			
			
			pane.populateWithGuiItems(items);
			gui.addPane(pane);
		});
	}
	
	@Override
	public void open() {
		gui.show(getPlayer());
	}
}
