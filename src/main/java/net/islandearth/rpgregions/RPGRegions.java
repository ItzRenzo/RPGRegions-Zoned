package net.islandearth.rpgregions;

import net.islandearth.languagy.language.Language;
import net.islandearth.languagy.language.LanguagyImplementation;
import net.islandearth.languagy.language.LanguagyPluginHook;
import net.islandearth.languagy.language.Translator;
import net.islandearth.rpgregions.api.RPGRegionsAPI;
import net.islandearth.rpgregions.listener.ConnectionListener;
import net.islandearth.rpgregions.listener.MoveListener;
import net.islandearth.rpgregions.managers.RPGRegionsManagers;
import net.islandearth.rpgregions.translation.Translations;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;

public final class RPGRegions extends JavaPlugin implements RPGRegionsAPI, LanguagyPluginHook {

	private RPGRegionsManagers managers;
	private static RPGRegions plugin;

	public Translator getTranslator() {
		return translator;
	}

	@LanguagyImplementation(fallbackFile = "plugins/RPGRegions/lang/en_gb.yml")
	private Translator translator;

	@Override
	public void onEnable() {
		plugin = this;
		this.createConfig();
		this.generateLang();
		this.managers = new RPGRegionsManagers(this);
	}

	@Override
	public void onDisable() {
		// Plugin shutdown logic
	}

	@Override
	public RPGRegionsManagers getManagers() {
		return managers;
	}

	private void generateLang() {
		Translations.generateLang(this);
	}

	private void createConfig() {
		FileConfiguration config = this.getConfig();
		String header;
		String eol = System.getProperty("line.separator");
		header = "This is the config for RPGRegions." + eol;
		config.options().header(header);
		config.addDefault("storage", "file");
		config.addDefault("sql.host", "localhost");
		config.addDefault("sql.port", 3306);
		config.addDefault("sql.db", "RPGRegions");
		config.addDefault("sql.user", "user");
		config.addDefault("sql.pass", "pass");
		config.options().copyDefaults(true);
		saveConfig();
	}

	private void registerListeners() {
		PluginManager pm = Bukkit.getPluginManager();
		pm.registerEvents(new ConnectionListener(this), this);
		pm.registerEvents(new MoveListener(), this);
	}

	public static RPGRegionsAPI getAPI() {
		return plugin;
	}

	@Override
	public void onLanguagyHook() {
		translator.setDisplay(Material.MAP);
	}
}
