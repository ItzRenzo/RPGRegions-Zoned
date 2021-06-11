package net.islandearth.rpgregions;

import co.aikar.commands.InvalidCommandArgument;
import co.aikar.commands.PaperCommandManager;
import co.aikar.idb.DB;
import com.google.common.collect.ImmutableList;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.islandearth.languagy.api.language.Language;
import net.islandearth.languagy.api.language.LanguagyImplementation;
import net.islandearth.languagy.api.language.LanguagyPluginHook;
import net.islandearth.languagy.api.language.Translator;
import net.islandearth.rpgregions.api.IRPGRegionsAPI;
import net.islandearth.rpgregions.api.RPGRegionsAPI;
import net.islandearth.rpgregions.commands.DiscoveriesCommand;
import net.islandearth.rpgregions.commands.RPGRegionsCommand;
import net.islandearth.rpgregions.commands.RPGRegionsDebugCommand;
import net.islandearth.rpgregions.effects.PotionRegionEffect;
import net.islandearth.rpgregions.effects.RegionEffect;
import net.islandearth.rpgregions.effects.RegionEffectRegistry;
import net.islandearth.rpgregions.exception.CouldNotStartException;
import net.islandearth.rpgregions.gson.AbstractAdapter;
import net.islandearth.rpgregions.gson.ItemStackAdapter;
import net.islandearth.rpgregions.gson.LocationAdapter;
import net.islandearth.rpgregions.gson.PotionEffectAdapter;
import net.islandearth.rpgregions.listener.ConnectionListener;
import net.islandearth.rpgregions.listener.MoveListener;
import net.islandearth.rpgregions.listener.RegionListener;
import net.islandearth.rpgregions.managers.RPGRegionsManagers;
import net.islandearth.rpgregions.managers.data.account.RPGRegionsAccount;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import net.islandearth.rpgregions.managers.registry.RPGRegionsRegistry;
import net.islandearth.rpgregions.requirements.AlonsoLevelRequirement;
import net.islandearth.rpgregions.requirements.DependencyRequirement;
import net.islandearth.rpgregions.requirements.LevelRequirement;
import net.islandearth.rpgregions.requirements.MoneyRequirement;
import net.islandearth.rpgregions.requirements.PermissionRequirement;
import net.islandearth.rpgregions.requirements.PlaceholderRequirement;
import net.islandearth.rpgregions.requirements.QuestRequirement;
import net.islandearth.rpgregions.requirements.RegionRequirement;
import net.islandearth.rpgregions.requirements.RegionRequirementRegistry;
import net.islandearth.rpgregions.rewards.AlonsoLevelReward;
import net.islandearth.rpgregions.rewards.ConsoleCommandReward;
import net.islandearth.rpgregions.rewards.DiscoveryReward;
import net.islandearth.rpgregions.rewards.ExperienceReward;
import net.islandearth.rpgregions.rewards.ItemReward;
import net.islandearth.rpgregions.rewards.MessageReward;
import net.islandearth.rpgregions.rewards.MoneyReward;
import net.islandearth.rpgregions.rewards.PlayerCommandReward;
import net.islandearth.rpgregions.rewards.QuestReward;
import net.islandearth.rpgregions.rewards.RegionDiscoverReward;
import net.islandearth.rpgregions.rewards.RegionRewardRegistry;
import net.islandearth.rpgregions.rewards.TeleportReward;
import net.islandearth.rpgregions.tasks.DynmapTask;
import net.islandearth.rpgregions.translation.Translations;
import net.islandearth.rpgregions.utils.XMaterial;
import net.islandearth.rpgregions.utils.XSound;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.SimplePie;
import org.bstats.charts.SingleLineChart;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;

public final class RPGRegions extends JavaPlugin implements IRPGRegionsAPI, LanguagyPluginHook {
	
	private RPGRegionsManagers managers;

	@Override
	public Translator getTranslator() {
		return translator;
	}

	@LanguagyImplementation(Language.ENGLISH)
	private Translator translator;

	@Override
	public void onEnable() {
		if (translator != null) {
			getLogger().severe("RPGRegions does not support reloading. The plugin will now disable. Please use /rpgregions reload or restart your server instead.");
			Bukkit.getPluginManager().disablePlugin(this);
			return;
		}

		RPGRegionsAPI.setAPI(this);
		this.createConfig();
		this.generateLang();
		try {
			this.managers = new RPGRegionsManagers(this);
		} catch (ReflectiveOperationException | IOException | CouldNotStartException e) {
			getLogger().log(Level.SEVERE, "Error starting managers, please report this!", e);
			Bukkit.getPluginManager().disablePlugin(this);
			return;
		}
		this.registerRewards();
		this.registerRequirements();
		this.registerEffects();
		this.registerListeners();
		this.registerCommands();
		this.hook(this);
		this.registerTasks();
		this.registerMetrics();
	}

	@Override
	public void onDisable() {
		if (managers == null || managers.getRegionsCache() == null || managers.getStorageManager() == null) {
			getLogger().warning("Unable to save data as managers were null");
		} else {
			// Save all player data (quit event not called for shutdown)
			Bukkit.getOnlinePlayers().forEach(player -> {
				if (managers.getStorageManager().getCachedAccounts().containsKey(player.getUniqueId())) {
					try {
						this.getManagers().getStorageManager().removeCachedAccount(player.getUniqueId()).get();
					} catch (InterruptedException | ExecutionException e) {
						Thread.currentThread().interrupt();
					}
				}
			});

			// Save all region configs
			managers.getRegionsCache().getConfiguredRegions().forEach((id, region) -> region.save(this));
		}

		RPGRegionsAPI.setAPI(null);
		DB.close();
	}

	@Override
	public RPGRegionsManagers getManagers() {
		return managers;
	}

	private void generateLang() {
		Translations.generateLang(this);
	}

	private void createConfig() {
		// TODO move this logic to another class - it's getting too long!
		FileConfiguration config = this.getConfig();
		String header;
		String eol = System.getProperty("line.separator");
		header = "This is the config for RPGRegions." + eol;
		header += "------ Useful information ------" + eol;
		header += "Documentation can be found at https://fortitude.islandearth.net" + eol;
		header += "Sounds can be found at https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Sound.html" + eol;
		header += "------ Support ------" + eol;
		header += "Found a bug? Create an issue at https://gitlab.com/SamB440/rpgregions-2/issues" + eol;
		header += "Need help? Join our discord at https://discord.gg/fh62mxU" + eol;
		header += "------ Setting explanation ------" + eol;
		header += "See wiki for more detailed information." + eol;
		header += " search-offline-players: Tab complete will list offline players where possible. This can cause lag with lots of offline players due to Bukkit loading all of their data." + eol;
		header += " worlds.forceload: Forcefully load worlds on startup to ensure RPGRegions recognises them. ONLY ENABLE IF YOU KNOW WHAT YOU ARE DOING!" + eol;
		header += " settings.metrics.send_custom_info: Disable if experiencing bStats lag spikes.";
		config.options().header(header);
		config.addDefault("settings.metrics.send_custom_info", true);
		config.addDefault("settings.dev.debug", false);
		config.addDefault("settings.integration.name", getIntegration());
		config.addDefault("settings.external.dynmap", true);
		config.addDefault("settings.storage.mode", "file");
		config.addDefault("settings.sql.host", "localhost");
		config.addDefault("settings.sql.port", 3306);
		config.addDefault("settings.sql.db", "RPGRegions");
		config.addDefault("settings.sql.user", "user");
		config.addDefault("settings.sql.pass", "pass");
		config.addDefault("settings.server.tabcomplete.search-offline-players", true);
		config.addDefault("settings.server.discoveries.discovered.name-colour", "GREEN");
		config.addDefault("settings.server.discoveries.undiscovered.name-colour", "RED");
		config.addDefault("settings.server.discoveries.date.format", "dd-MM-yyyy HH:mm:ss");
		config.addDefault("settings.server.discoveries.discovered.title.fadein", 20);
		config.addDefault("settings.server.discoveries.discovered.title.stay", 60);
		config.addDefault("settings.server.discoveries.discovered.title.fadeout", 20);
		config.addDefault("settings.server.discoveries.discovered.sound.name", XSound.UI_TOAST_CHALLENGE_COMPLETE.name());
		config.addDefault("settings.server.discoveries.discovered.sound.pitch", 1);
		config.addDefault("settings.server.discoveries.discovered.title.animation_speed", 20);
		config.addDefault("settings.server.discoveries.discovered.title.cooldown", 0);
		config.addDefault("settings.server.gui.default_region_icon", XMaterial.TOTEM_OF_UNDYING.name());
		config.addDefault("settings.server.gui.general.rows", 6);
		config.addDefault("settings.server.gui.back.posX", 0);
		config.addDefault("settings.server.gui.back.posY", 5);
		config.addDefault("settings.server.gui.back.length", 1);
		config.addDefault("settings.server.gui.back.height", 1);
		config.addDefault("settings.server.gui.forward.posX", 8);
		config.addDefault("settings.server.gui.forward.posY", 5);
		config.addDefault("settings.server.gui.forward.length", 1);
		config.addDefault("settings.server.gui.forward.height", 1);
		config.addDefault("settings.server.gui.exit.posX", 4);
		config.addDefault("settings.server.gui.exit.posY", 5);
		config.addDefault("settings.server.gui.exit.length", 1);
		config.addDefault("settings.server.gui.exit.height", 1);
		config.addDefault("settings.server.gui.exit.command", "");
		config.addDefault("settings.server.gui.exit.show", true);
		config.addDefault("settings.server.gui.pane.posX", 1);
		config.addDefault("settings.server.gui.pane.posY", 1);
		config.addDefault("settings.server.gui.pane.length", 7);
		config.addDefault("settings.server.gui.pane.height", 4);
		config.addDefault("settings.server.gui.outlinePane.posX", 0);
		config.addDefault("settings.server.gui.outlinePane.posY", 0);
		config.addDefault("settings.server.gui.outlinePane.length", 9);
		config.addDefault("settings.server.gui.outlinePane.height", 6);
		config.addDefault("settings.server.gui.outlinePane.show", true);
		config.addDefault("settings.server.gui.outlinePane.mask", Arrays.asList(
				"111111111",
				"100000001",
				"100000001",
				"100000001",
				"100000001",
				"111111111"));
		config.addDefault("settings.server.gui.innerPane.posX", 1);
		config.addDefault("settings.server.gui.innerPane.posY", 1);
		config.addDefault("settings.server.gui.innerPane.length", 7);
		config.addDefault("settings.server.gui.innerPane.height", 4);
		config.addDefault("settings.server.gui.innerPane.show", true);
		config.addDefault("settings.server.gui.innerPane.mask", Arrays.asList(
				"1111111",
				"1111111",
				"1111111",
				"1111111"));
		config.addDefault("settings.server.gui.forward.forward", XMaterial.ARROW.name());
		config.addDefault("settings.server.gui.back.back", XMaterial.ARROW.name());
		config.addDefault("settings.server.gui.exit.exit", XMaterial.BARRIER.name());
		config.addDefault("settings.server.gui.outlinePane.outlinePane", XMaterial.GRAY_STAINED_GLASS_PANE.name());
		config.addDefault("settings.server.gui.innerPane.innerPane", XMaterial.WHITE_STAINED_GLASS_PANE.name());
		config.addDefault("settings.server.worlds.forceload", false);
		config.options().copyDefaults(true);
		saveConfig();
	}

	private void registerListeners() {
		PluginManager pm = Bukkit.getPluginManager();
		pm.registerEvents(new ConnectionListener(this), this);
		pm.registerEvents(new RegionListener(this), this);
		pm.registerEvents(new MoveListener(this), this);
	}

	private void registerCommands() {
		PaperCommandManager manager = new PaperCommandManager(this);
		manager.enableUnstableAPI("help");
		manager.getCommandCompletions().registerAsyncCompletion("regions", context -> ImmutableList.copyOf(getManagers().getRegionsCache().getConfiguredRegions().keySet()));
		manager.getCommandCompletions().registerAsyncCompletion("integration-regions", context -> ImmutableList.copyOf(this.getManagers().getIntegrationManager().getAllRegionNames(context.getPlayer().getWorld())));
		manager.getCommandCompletions().registerAsyncCompletion("async", context -> ImmutableList.of("--async"));
		manager.getCommandCompletions().registerAsyncCompletion("offline-players", context -> {
			List<String> players = new ArrayList<>();
			if (!getConfig().getBoolean("settings.server.tabcomplete.search-offline-players")) {
				for (Player player : Bukkit.getOnlinePlayers()) {
					players.add(player.getName());
				}
				return ImmutableList.copyOf(players);
			}

			for (OfflinePlayer offlinePlayer : Bukkit.getOfflinePlayers()) {
				players.add(offlinePlayer.getName());
			}
			return ImmutableList.copyOf(players);
		});
		manager.getCommandCompletions().registerAsyncCompletion("schematics", context -> {
			File schematicFolder = new File("plugins/WorldEdit/schematics/");
			List<String> files = new ArrayList<>();
			for (File file : schematicFolder.listFiles()) {
				files.add(file.getName());
			}
			return files;
		});
		manager.getCommandContexts().registerContext(ConfiguredRegion.class, context -> {
			String id = context.popFirstArg();
			for (ConfiguredRegion region : managers.getRegionsCache().getConfiguredRegions().values()) {
				if (region.getId().equals(id)) {
					return region;
				}
			}
			throw new InvalidCommandArgument("Could not find a region with that id.");
		});
		manager.registerCommand(new RPGRegionsCommand(this));
		manager.registerCommand(new DiscoveriesCommand(this));
		manager.registerCommand(new RPGRegionsDebugCommand(this));
	}

	private void registerRewards() {
		RPGRegionsRegistry<DiscoveryReward> registry = (RegionRewardRegistry) managers.getRegistry(RegionRewardRegistry.class);
		if (registry == null) {
			getLogger().warning("Unable to register rewards");
			return;
		}
		registry.register(ConsoleCommandReward.class);
		registry.register(ExperienceReward.class);
		registry.register(ItemReward.class);
		registry.register(MessageReward.class);
		registry.register(MoneyReward.class);
		registry.register(PlayerCommandReward.class);
		registry.register(AlonsoLevelReward.class);
		registry.register(QuestReward.class);
		registry.register(TeleportReward.class);
		registry.register(RegionDiscoverReward.class);
	}

	private void registerRequirements() {
		RPGRegionsRegistry<RegionRequirement> registry = (RegionRequirementRegistry) managers.getRegistry(RegionRequirementRegistry.class);
		if (registry == null) {
			getLogger().warning("Unable to register requirements");
			return;
		}
		registry.register(LevelRequirement.class);
		registry.register(AlonsoLevelRequirement.class);
		registry.register(MoneyRequirement.class);
		registry.register(PlaceholderRequirement.class);
		registry.register(DependencyRequirement.class);
		registry.register(QuestRequirement.class);
		registry.register(PermissionRequirement.class);
	}

	private void registerEffects() {
		RPGRegionsRegistry<RegionEffect> registry = (RegionEffectRegistry) managers.getRegistry(RegionEffectRegistry.class);
		if (registry == null) {
			getLogger().warning("Unable to register effects");
			return;
		}
		registry.register(PotionRegionEffect.class);
	}

	@Override
	public void onLanguagyHook() {
		translator.setDisplay(XMaterial.MAP.parseMaterial());
	}

	@Override
	public Gson getGson() {
		return new GsonBuilder()
				.registerTypeAdapter(DiscoveryReward.class, new AbstractAdapter<DiscoveryReward>(null))
				.registerTypeAdapter(RegionEffect.class, new AbstractAdapter<RegionEffect>(null))
				.registerTypeAdapter(RegionRequirement.class, new AbstractAdapter<RegionRequirement>(null))
				.registerTypeHierarchyAdapter(PotionEffect.class, new PotionEffectAdapter(this))
				.registerTypeHierarchyAdapter(ItemStack.class, new ItemStackAdapter())
				.registerTypeHierarchyAdapter(Location.class, new LocationAdapter())
				.setPrettyPrinting()
				.serializeNulls().create();
	}

	public boolean isLegacyServer() {
		return Bukkit.getVersion().contains("1.12")
				|| Bukkit.getVersion().contains("1.11")
				|| Bukkit.getVersion().contains("1.10")
				|| Bukkit.getVersion().contains("1.9")
				|| Bukkit.getVersion().contains("1.8");
	}

	@Override
	public boolean hasHeadDatabase() {
		return Bukkit.getPluginManager().getPlugin("HeadDatabase") != null;
	}

	@NotNull
	private String getIntegration() {
		if (Bukkit.getPluginManager().getPlugin("WorldGuard") != null) {
			return isLegacyServer() ? "WorldGuard_Legacy" : "WorldGuard";
		} else if (Bukkit.getPluginManager().getPlugin("Residence") != null) {
			return "Residence";
		} else if (Bukkit.getPluginManager().getPlugin("GriefPrevention") != null) {
			return "GriefPrevention";
		} else if (Bukkit.getPluginManager().getPlugin("PlotSquared") != null) {
			return "PlotSquared";
		} else if (Bukkit.getPluginManager().getPlugin("UltraRegions") != null) {
			return "UltraRegions";
		}
		return "WorldGuard";
	}

	private void registerTasks() {
		if (Bukkit.getPluginManager().getPlugin("Dynmap") != null
				&& getConfig().getBoolean("settings.external.dynmap")) {
			Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new DynmapTask(this), 0L, 20L);
			getLogger().info("Registered support for Dynmap.");
		}
	}

	private void registerMetrics() {
		Metrics metrics = new Metrics(this, 2066);
		// regions_discovered chart currently causes lag due to bStats not running it async :(
		if (getConfig().getBoolean("settings.metrics.send_custom_info")) {
			metrics.addCustomChart(new SingleLineChart("regions_discovered", () -> {
				debug("Submitting custom metrics on thread: " + Thread.currentThread().getName());
				int discoveries = 0;
				for (OfflinePlayer offlinePlayer : Bukkit.getOfflinePlayers()) {
					RPGRegionsAccount account = getManagers().getStorageManager().getAccount(offlinePlayer.getUniqueId()).get();
					discoveries = discoveries + account.getDiscoveredRegions().values().size();
					Player player = Bukkit.getPlayer(offlinePlayer.getUniqueId());
					if (player == null)
						getManagers().getStorageManager().removeCachedAccount(offlinePlayer.getUniqueId()); // Cleanup so we don't use memory
				}
				return discoveries;
			}));
		}
		metrics.addCustomChart(new SingleLineChart("regions_configured", () -> getManagers().getRegionsCache().getConfiguredRegions().size()));
		metrics.addCustomChart(new SimplePie("storage_mode", () -> getConfig().getString("settings.storage.mode")));
		metrics.addCustomChart(new SimplePie("integration_type", () -> getConfig().getString("settings.integration.name")));
	}

	@Override
	public boolean debug() {
		return this.getConfig().getBoolean("settings.dev.debug");
	}

	public void debug(String debug) {
		this.debug(debug, Level.INFO);
	}

	public void debug(String debug, Level level) {
		if (debug()) this.getLogger().log(level, "[Debug] " + debug);
	}
}
