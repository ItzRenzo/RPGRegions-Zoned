package net.islandearth.rpgregions.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import com.github.stefvanschie.inventoryframework.Gui;
import com.github.stefvanschie.inventoryframework.GuiItem;
import com.github.stefvanschie.inventoryframework.pane.PaginatedPane;
import com.github.stefvanschie.inventoryframework.pane.StaticPane;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

@CommandAlias("rpgregions")
public class RPGRegionsCommand extends BaseCommand {

	private final RPGRegions plugin;

	public RPGRegionsCommand(RPGRegions plugin) {
		this.plugin = plugin;
	}

	@Default
	public void onDefault(Player player, String[] args) {
	
	}

	@Subcommand("add")
	public void onAdd(Player player, String[] args) {
		if (args.length == 1) {
			String region = args[0];
			ConfiguredRegion configuredRegion = new ConfiguredRegion(region, region, new ArrayList<>());
			plugin.getManagers().getRegionsCache().addConfiguredRegion(configuredRegion);
			player.sendMessage(ChatColor.GREEN + "Added configured region " + region + "!");
			player.sendMessage(ChatColor.YELLOW + "" + ChatColor.ITALIC + "Now use /rpgregions edit " + region + " to edit it!");
		} else {
			player.sendMessage(ChatColor.RED + "Usage: /rpgregions add <region>");
		}
	}

	@Subcommand("remove")
	public void onRemove(Player player, String[] args) {
		if (args.length == 1) {
			String region = args[0];
			ConfiguredRegion configuredRegion = plugin.getManagers().getRegionsCache().getConfiguredRegion(region);
			if (configuredRegion != null) {
				configuredRegion.delete(plugin);
				plugin.getManagers().getRegionsCache().removeConfiguredRegion(region);
				player.sendMessage(ChatColor.RED + "Removed configured region " + region + "!");
			} else {
				player.sendMessage(ChatColor.RED + "A region by that name is not yet configured.");
			}
		} else {
			player.sendMessage(ChatColor.RED + "Usage: /rpgregions add <region>");
		}
	}

	@Subcommand("edit")
	public void onEdit(Player player, String[] args) {
		if (args.length == 1) {//TODO gui
			String region = args[0];
			Gui gui = new Gui(plugin, 9, "Editing: " + region);
			player.openInventory(gui.getInventory());
		} else {
			player.sendMessage(ChatColor.RED + "Usage: /rpgregions edit <region>");
		}
	}

	@Subcommand("list")
	public void onList(Player player, String[] args) {
		Gui gui = new Gui(plugin, 45, "Regions");
		PaginatedPane pane = new PaginatedPane(0, 0, 9, 5);
		StaticPane back = new StaticPane(2, 5, 1, 1);
		StaticPane forward = new StaticPane(6, 5, 1, 1);

		back.addItem(new GuiItem(new ItemStack(Material.ARROW), event -> {
			pane.setPage(pane.getPage() - 1);

			if (pane.getPage() == 0) {
				back.setVisible(false);
			}

			forward.setVisible(true);
			gui.update();
		}), 0, 0);

		back.setVisible(false);

		forward.addItem(new GuiItem(new ItemStack(Material.ARROW), event -> {
			pane.setPage(pane.getPage() + 1);

			if (pane.getPage() == pane.getPages() - 1) {
				forward.setVisible(false);
			}

			back.setVisible(true);
			gui.update();
		}), 0, 0);

		gui.addPane(back);
		gui.addPane(forward);

		plugin.getManagers().getRegionsCache().getConfiguredRegions().forEach((id, config) -> {

		});
	}
}
