package net.islandearth.rpgregions.translation;

import net.islandearth.rpgregions.RPGRegions;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public enum Translations {
	DISCOVERED;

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

	public List<String> getList(Player player) {
		RPGRegions plugin = JavaPlugin.getPlugin(RPGRegions.class);
		return plugin.getTranslator().getTranslationListFor(player, this.getPath());
	}
}
