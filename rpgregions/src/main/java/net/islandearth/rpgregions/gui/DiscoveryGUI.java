package net.islandearth.rpgregions.gui;

import com.github.stefvanschie.inventoryframework.Gui;
import com.github.stefvanschie.inventoryframework.GuiItem;
import com.github.stefvanschie.inventoryframework.pane.OutlinePane;
import com.github.stefvanschie.inventoryframework.pane.PaginatedPane;
import com.github.stefvanschie.inventoryframework.pane.StaticPane;
import com.github.stefvanschie.inventoryframework.pane.util.Mask;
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
		// I wish there was a cleaner way to do this :(
		int backX = plugin.getConfig().getInt("settings.server.gui.back.posX");
		int backY = plugin.getConfig().getInt("settings.server.gui.back.posY");
		int backL = plugin.getConfig().getInt("settings.server.gui.back.length");
		int backH = plugin.getConfig().getInt("settings.server.gui.back.height");
		int forwardX = plugin.getConfig().getInt("settings.server.gui.forward.posX");
		int forwardY = plugin.getConfig().getInt("settings.server.gui.forward.posY");
		int forwardL = plugin.getConfig().getInt("settings.server.gui.forward.length");
		int forwardH = plugin.getConfig().getInt("settings.server.gui.forward.height");
		int exitX = plugin.getConfig().getInt("settings.server.gui.exit.posX");
		int exitY = plugin.getConfig().getInt("settings.server.gui.exit.posY");
		int exitL = plugin.getConfig().getInt("settings.server.gui.exit.length");
		int exitH = plugin.getConfig().getInt("settings.server.gui.exit.height");
		int paneX = plugin.getConfig().getInt("settings.server.gui.pane.posX");
		int paneY = plugin.getConfig().getInt("settings.server.gui.pane.posY");
		int paneL = plugin.getConfig().getInt("settings.server.gui.pane.length");
		int paneH = plugin.getConfig().getInt("settings.server.gui.pane.height");
		int oPaneX = plugin.getConfig().getInt("settings.server.gui.outlinePane.posX");
		int oPaneY = plugin.getConfig().getInt("settings.server.gui.outlinePane.posY");
		int oPaneL = plugin.getConfig().getInt("settings.server.gui.outlinePane.length");
		int oPaneH = plugin.getConfig().getInt("settings.server.gui.outlinePane.height");
		int iPaneX = plugin.getConfig().getInt("settings.server.gui.innerPane.posX");
		int iPaneY = plugin.getConfig().getInt("settings.server.gui.innerPane.posY");
		int iPaneL = plugin.getConfig().getInt("settings.server.gui.innerPane.length");
		int iPaneH = plugin.getConfig().getInt("settings.server.gui.innerPane.height");
		PaginatedPane pane = new PaginatedPane(paneX, paneY, paneL, paneH);
		OutlinePane oPane = new OutlinePane(oPaneX, oPaneY, oPaneL, oPaneH);
		OutlinePane innerPane = new OutlinePane(iPaneX, iPaneY, iPaneL, iPaneH);
		StaticPane back = new StaticPane(backX, backY, backL, backH);
		StaticPane forward = new StaticPane(forwardX, forwardY, forwardL, forwardH);
		StaticPane exit = new StaticPane(exitX, exitY, exitL, exitH);

		// Inner pane
		if (plugin.getConfig().getBoolean("settings.server.gui.innerPane.show")) {
			innerPane.setRepeat(true);
			List<String> mask = plugin.getConfig().getStringList("settings.server.gui.innerPane.mask");
			innerPane.applyMask(new Mask(mask.toArray(new String[]{})));
			innerPane.setOnClick(inventoryClickEvent -> {
				inventoryClickEvent.setCancelled(true);
			});

			innerPane.addItem(new GuiItem(new ItemStackBuilder(XMaterial.valueOf(
					plugin.getConfig().getString("settings.server.gui.innerPane.innerPane")).parseMaterial())
					.withName(" ")
					.addFlags(ItemFlag.HIDE_ATTRIBUTES)
					.build()));

			gui.addPane(innerPane);
		}

		// Outline pane
		if (plugin.getConfig().getBoolean("settings.server.gui.outlinePane.show")) {
			oPane.setRepeat(true);
			List<String> mask = plugin.getConfig().getStringList("settings.server.gui.outlinePane.mask");
			oPane.applyMask(new Mask(mask.toArray(new String[]{})));
			oPane.setOnClick(inventoryClickEvent -> {
				inventoryClickEvent.setCancelled(true);
			});

			oPane.addItem(new GuiItem(new ItemStackBuilder(XMaterial.valueOf(
					plugin.getConfig().getString("settings.server.gui.outlinePane.outlinePane")).parseMaterial())
					.withName(" ")
					.addFlags(ItemFlag.HIDE_ATTRIBUTES)
					.build()));

			gui.addPane(oPane);
		}

		// Back item
		back.addItem(new GuiItem(new ItemStackBuilder(XMaterial.valueOf(
				plugin.getConfig().getString("settings.server.gui.back.back")).parseMaterial())
				.withName(Translations.PREVIOUS_PAGE.get(player))
				.addFlags(ItemFlag.HIDE_ATTRIBUTES)
				.build(), event -> {
			event.setCancelled(true);
			if (pane.getPages() == 0 || pane.getPages() == 1) return;
			
			pane.setPage(pane.getPage() - 1);
			
			forward.setVisible(true);
			gui.update();
		}), 0, 0);

		// Forward item
		forward.addItem(new GuiItem(new ItemStackBuilder(XMaterial.valueOf(
				plugin.getConfig().getString("settings.server.gui.forward.forward")).parseMaterial())
				.withName(Translations.NEXT_PAGE.get(player))
				.addFlags(ItemFlag.HIDE_ATTRIBUTES)
				.build(), event -> {
			event.setCancelled(true);
			if (pane.getPages() == 0 || pane.getPages() == 1) return;
			
			pane.setPage(pane.getPage() + 1);
			
			back.setVisible(true);
			gui.update();
		}), 0, 0);

		// Exit item
		if (plugin.getConfig().getBoolean("settings.server.gui.exit.show")) {
			exit.addItem(new GuiItem(new ItemStackBuilder(XMaterial.valueOf(
					plugin.getConfig().getString("settings.server.gui.exit.exit")).parseMaterial())
					.withName(Translations.EXIT.get(player))
					.addFlags(ItemFlag.HIDE_ATTRIBUTES)
					.build(), event -> {
				event.setCancelled(true);
				gui.update();
				player.closeInventory();
			}), 0, 0);

			gui.addPane(exit);
		}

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
