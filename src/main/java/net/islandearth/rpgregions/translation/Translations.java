package net.islandearth.rpgregions.translation;

import net.islandearth.languagy.language.Language;
import net.islandearth.rpgregions.RPGRegions;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.List;

public enum Translations {
	DISCOVERED_TITLE("&d%0 discovered!"),
	DISCOVERED_SUBTITLE("&fKeep exploring to discover more!");

	private final String defaultValue;
	
	Translations(String defaultValue) {
		this.defaultValue = defaultValue;
	}
	
	public String getDefaultValue() {
		return defaultValue;
	}
	
	private String getPath() {
		return this.toString().toLowerCase();
	}

	public void send(Player player) {
		RPGRegions plugin = JavaPlugin.getPlugin(RPGRegions.class);
		String message = plugin.getTranslator().getTranslationFor(player, this.getPath());
		player.sendMessage(message);
	}

	public void send(Player player, String... values) {
		RPGRegions plugin = JavaPlugin.getPlugin(RPGRegions.class);
		String message = plugin.getTranslator().getTranslationFor(player, this.getPath());
		for (int i = 0; i < 10; i++) {
			if (values.length > i) message = message.replaceAll("%" + i, values[i]);
			else break;
		}

		player.sendMessage(message);
	}

	public void sendList(Player player) {
		RPGRegions plugin = JavaPlugin.getPlugin(RPGRegions.class);
		List<String> message = plugin.getTranslator().getTranslationListFor(player, this.getPath());
		message.forEach(player::sendMessage);
	}

	public void sendList(Player player, String... values) {
		RPGRegions plugin = JavaPlugin.getPlugin(RPGRegions.class);
		List<String> messages = plugin.getTranslator().getTranslationListFor(player, this.getPath());
		messages.forEach(message -> {
			for (int i = 0; i < 10; i++) {
				if (values.length > i) message = message.replaceAll("%" + i, values[i]);
				else break;
			}

			player.sendMessage(message);
		});
	}

	public String get(Player player) {
		RPGRegions plugin = JavaPlugin.getPlugin(RPGRegions.class);
		return plugin.getTranslator().getTranslationFor(player, this.getPath());
	}
	
	public String get(Player player, String... values) {
		RPGRegions plugin = JavaPlugin.getPlugin(RPGRegions.class);
		String message = plugin.getTranslator().getTranslationFor(player, this.getPath());
		for (int i = 0; i < 10; i++) {
			if (values.length > i) message = message.replaceAll("%" + i, values[i]);
			else break;
		}
		
		return message;
	}

	public List<String> getList(Player player) {
		RPGRegions plugin = JavaPlugin.getPlugin(RPGRegions.class);
		return plugin.getTranslator().getTranslationListFor(player, this.getPath());
	}
	
	public static void generateLang(RPGRegions plugin) {
		File lang = new File(plugin.getDataFolder() + "/lang/");
		if (!lang.exists()) lang.mkdirs();
		
		for (Language language : Language.values()) {
			File file = new File(plugin.getDataFolder() + "/lang/" + language.getCode() + ".yml");
			if (!file.exists()) {
				try {
					file.createNewFile();
				} catch (IOException e1) {
					e1.printStackTrace();
				}
			}
			
			FileConfiguration config = YamlConfiguration.loadConfiguration(file);
			config.options().copyDefaults(true);
			for (Translations key : values()) {
				config.addDefault(key.toString().toLowerCase(), key.getDefaultValue());
			}
			
			try {
				config.save(file);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
}
