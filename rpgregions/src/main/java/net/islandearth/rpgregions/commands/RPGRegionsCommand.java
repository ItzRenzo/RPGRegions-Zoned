package net.islandearth.rpgregions.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.gui.DiscoveryGUI;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import net.islandearth.rpgregions.rewards.ItemReward;
import net.islandearth.rpgregions.utils.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;

@CommandAlias("rpgregions")
public class RPGRegionsCommand extends BaseCommand {

	private final RPGRegions plugin;

	public RPGRegionsCommand(RPGRegions plugin) {
		this.plugin = plugin;
	}

	@Default
	public void onDefault(CommandSender sender, String[] args) {
		sender.sendMessage(ChatColor.YELLOW + "Wiki > " + plugin.getDescription().getWebsite());
		sender.sendMessage(ChatColor.YELLOW + "Bugs > https://gitlab.com/SamB440/rpgregions-2");
		sender.sendMessage(ChatColor.YELLOW + "Discord > https://discord.gg/fh62mxU");
		int rewards = 0;
		for (ConfiguredRegion configuredRegion : plugin.getManagers().getRegionsCache().getConfiguredRegions().values()) {
			rewards += configuredRegion.getRewards().size();
		}
		sender.sendMessage(ChatColor.LIGHT_PURPLE + "" +
				plugin.getManagers().getRegionsCache().getConfiguredRegions().size()
				+ " regions are loaded with " + rewards + " rewards.");
	}

	@Subcommand("about")
	public void onAbout(CommandSender sender) {
		sender.sendMessage(StringUtils.colour("&eRPGRegions v" + plugin.getDescription().getVersion() + "."));
		sender.sendMessage(StringUtils.colour("&eOwner: https://www.spigotmc.org/members/%%__USER__%%/"));
		sender.sendMessage(StringUtils.colour("&eStorage: " + plugin.getManagers().getStorageManager().getClass().getName()));
		sender.sendMessage(StringUtils.colour("&eIntegration: " + plugin.getManagers().getIntegrationManager().getClass().getName()));
	}

	@Subcommand("add")
	@CommandPermission("rpgregions.add")
	public void onAdd(Player player, String[] args) {
		if (args.length == 1) {
			String region = args[0];
			if (!plugin.getManagers().getIntegrationManager().exists(player.getLocation().getWorld(), region)) {
				player.sendMessage(StringUtils.colour("&cThat region does not exist in your protection plugin."));
				return;
			}

			int x = player.getLocation().getBlockX();
			int y = player.getLocation().getBlockY();
			int z = player.getLocation().getBlockZ();
			ConfiguredRegion configuredRegion = new ConfiguredRegion(player.getWorld(), region, region, new ArrayList<>(),
					new ArrayList<>(), x, y, z);
			plugin.getManagers().getRegionsCache().addConfiguredRegion(configuredRegion);
			player.sendMessage(StringUtils.colour("&aAdded configured region " + region + "!"));
			//TODO add an editor <L105>
			/*player.sendMessage(StringUtils.colour("&e&oNow use /rpgregions edit "
					+ region
					+ " to edit it!"));*/
			player.sendMessage(StringUtils.colour("&e&oUse /rpgregions save to save this to file for editing."));
		} else {
			player.sendMessage(StringUtils.colour("&cUsage: /rpgregions add <region>"));
		}
	}

	@Subcommand("remove")
	@CommandPermission("rpgregions.remove")
	public void onRemove(CommandSender sender, String[] args) {
		if (args.length == 1) {
			String region = args[0];
			ConfiguredRegion configuredRegion = plugin.getManagers().getRegionsCache().getConfiguredRegion(region);
			if (configuredRegion != null) {
				configuredRegion.delete(plugin);
				plugin.getManagers().getRegionsCache().removeConfiguredRegion(region);
				sender.sendMessage(StringUtils.colour("&cRemoved configured region " + region + "!"));
			} else {
				sender.sendMessage(StringUtils.colour("&cA region by that name is not yet configured."));
			}
		} else {
			sender.sendMessage(StringUtils.colour("&cUsage: /rpgregions remove <region>"));
		}
	}

	@Subcommand("edit")
	@CommandPermission("rpgregions.edit")
	public void onEdit(Player player, String[] args) {
		if (args.length == 1) {//TODO gui
			String region = args[0];
			/*Gui gui = new Gui(plugin, 1, "Editing: " + region);
			OutlinePane pane = new OutlinePane(0, 0, 9, 1);
			GuiItem item = new GuiItem(new ItemStackBuilder(Material.BARRIER)
					.withName(ChatColor.RED + "Close")
					.withLore(StringUtils.colour("&f&oThe edit feature is currently not available."))
					.build(),
					e -> player.closeInventory());
			pane.insertItem(item, 8);
			gui.addPane(pane);
			player.openInventory(gui.getInventory());*/
			player.sendMessage(ChatColor.RED + "Not ready yet! Coming in a future update.");
		} else {
			player.sendMessage(ChatColor.RED + "Usage: /rpgregions edit <region>");
		}
	}

	@Subcommand("list|discoveries")
	@CommandPermission("rpgregions.list")
	public void onList(Player player) {
		new DiscoveryGUI(plugin, player).open();
	}

	@Subcommand("additem")
	@CommandPermission("rpgregions.additem")
	public void onAddItem(Player player, String[] args) {
		if (args.length > 0) {
			String region = args[0];
			ConfiguredRegion configuredRegion = plugin.getManagers().getRegionsCache().getConfiguredRegion(region);
			if (configuredRegion != null) {
				configuredRegion.getRewards().add(new ItemReward(player.getInventory().getItemInMainHand()));
				player.sendMessage(ChatColor.GREEN + "Item added to configuration!");
			} else {
				player.sendMessage(ChatColor.RED + "No region exists by that name.");
			}
		}
	}

	@Subcommand("reload")
	@CommandPermission("rpgregions.reload")
	public void onReload(CommandSender sender, String[] args) {
		sender.sendMessage(ChatColor.GREEN + "Reloading region files...");
		long startTime = System.currentTimeMillis();
		File folder = new File(plugin.getDataFolder() + "/regions/");
		plugin.getManagers().getRegionsCache().getConfiguredRegions().clear();

		for (File file : folder.listFiles()) {
			// Exclude non-json files
			if (file.getName().endsWith(".json")) {
				try {
					Reader reader = new FileReader(file);
					ConfiguredRegion region = plugin.getGson().fromJson(reader, ConfiguredRegion.class);
					if (!region.getId().equals("exampleconfig")) plugin.getManagers().getRegionsCache().addConfiguredRegion(region);
					reader.close();
				} catch (Exception e) {
					plugin.getLogger().severe("Error loading region config " + file.getName() + ":");
					e.printStackTrace();
				}
			}
		}

		plugin.reloadConfig();
		long endTime = System.currentTimeMillis();
		long totalTime = endTime - startTime;
		sender.sendMessage(ChatColor.GREEN + "Done! (" + totalTime + "ms)");
	}

	@Subcommand("save")
	@CommandPermission("rpgregions.save")
	public void onSave(CommandSender sender, String[] args) {
		sender.sendMessage(ChatColor.GREEN + "Saving data...");
		long startTime = System.currentTimeMillis();

		// Save all player data (quit event not called for shutdown)
		Bukkit.getOnlinePlayers().forEach(player -> {
			if (plugin.getManagers().getStorageManager().getCachedAccounts().containsKey(player.getUniqueId()))
				plugin.getManagers().getStorageManager().removeCachedAccount(player.getUniqueId());
		});

		// Save all region configs
		plugin.getManagers().getRegionsCache().getConfiguredRegions().forEach((id, region) -> {
			try {
				region.save(plugin);
			} catch (IOException e) {
				e.printStackTrace();
			}
		});

		long endTime = System.currentTimeMillis();
		long totalTime = endTime - startTime;
		sender.sendMessage(ChatColor.GREEN + "Done! (" + totalTime + "ms)");
	}
	
	@Subcommand("reset")
	@CommandPermission("rpgregions.reset")
	public void onReset(CommandSender sender, String[] args) {
		switch (args.length) {
			case 1: {
				Player player = Bukkit.getPlayer(args[0]);
				if (player != null) {
					plugin.getManagers().getStorageManager().clearDiscoveries(player.getUniqueId());
					sender.sendMessage(ChatColor.GREEN + "Players discoveries has been cleared.");
				} else {
					sender.sendMessage(ChatColor.RED + "That player cannot be found.");
				}
				break;
			}
			
			case 2: {
				Player player = Bukkit.getPlayer(args[0]);
				if (player != null) {
					String regionId = args[1];
					if (plugin.getManagers().getRegionsCache().getConfiguredRegions().containsKey(regionId)) {
						plugin.getManagers().getStorageManager().clearDiscovery(player.getUniqueId(), regionId);
						sender.sendMessage(ChatColor.GREEN + "Discovery cleared.");
					} else {
						sender.sendMessage(ChatColor.RED + "Region does not exist or is not configured.");
					}
				} else {
					sender.sendMessage(ChatColor.RED + "That player cannot be found.");
				}
				break;
			}
			
			default:
				sender.sendMessage(ChatColor.RED + "Usage: /rpgregions reset <player> [region_id]");
				break;
		}
	}
	
	@Subcommand("delete")
	@CommandPermission("rpgregions.delete")
	public void onDelete(CommandSender sender, String[] args) {
		if (args.length > 0) {
			Player player = Bukkit.getPlayer(args[0]);
			if (player != null) {
				plugin.getManagers().getStorageManager().deleteAccount(player.getUniqueId());
			} else {
				sender.sendMessage(ChatColor.RED + "That player cannot be found.");
			}
		} else {
			sender.sendMessage(ChatColor.RED + "Usage: /rpgregions delete <player>");
		}
	}
	
	@Subcommand("setlocation")
	@CommandPermission("rpgregions.setlocation")
	public void onSetLocation(Player player, String[] args) {
		if (args.length > 0) {
			ConfiguredRegion configuredRegion = plugin.getManagers().getRegionsCache().getConfiguredRegion(args[0]);
			if (configuredRegion != null) {
				Location location = player.getLocation();
				configuredRegion.setX(location.getBlockX());
				configuredRegion.setY(location.getBlockY());
				configuredRegion.setZ(location.getBlockZ());
				player.sendMessage(ChatColor.GREEN + "Location has been updated.");
			} else {
				player.sendMessage(StringUtils.colour("&cA region by that name is not yet configured."));
			}
		}
	}
}
