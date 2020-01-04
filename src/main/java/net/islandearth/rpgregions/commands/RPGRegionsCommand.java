package net.islandearth.rpgregions.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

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
		switch (args.length) {
			case 1: {
				String region = args[0];
				ConfiguredRegion configuredRegion = new ConfiguredRegion(region, new ArrayList<>());
				plugin.getManagers().getRegionsCache().addConfiguredRegion(configuredRegion);
				player.sendMessage(ChatColor.GREEN + "Added configured region " + region + "!");
				player.sendMessage(ChatColor.YELLOW + "" + ChatColor.ITALIC+ "Now use /rpgregions edit " + region + " to edit it!");
				break;
			}

			default:
				player.sendMessage(ChatColor.RED + "Usage: /rpgregions add <region>");
				break;
		}
	}

	@Subcommand("edit")
	public void onEdit(Player player, String[] args) {
		switch (args.length) {
			case 1: {
				//TODO gui
				break;
			}

			default:
				player.sendMessage(ChatColor.RED + "Usage: /rpgregions edit <region>");
				break;
		}
	}
}
