package net.islandearth.rpgregions.managers.data.region;

import com.google.gson.Gson;
import me.arcaniax.hdb.api.HeadDatabaseAPI;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.command.IconCommand;
import net.islandearth.rpgregions.effects.RegionEffect;
import net.islandearth.rpgregions.regenerate.Regenerate;
import net.islandearth.rpgregions.requirements.LevelRequirement;
import net.islandearth.rpgregions.requirements.RegionRequirement;
import net.islandearth.rpgregions.rewards.DiscoveryReward;
import net.islandearth.rpgregions.translation.Translations;
import net.islandearth.rpgregions.utils.XMaterial;
import net.islandearth.rpgregions.utils.XSound;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class ConfiguredRegion {

	private final UUID world;
	private final String id;
	private String customName;
	private final List<DiscoveryReward> rewards;
	private final Sound sound;
	private final String icon;
	private final String undiscoveredIcon;
	@Deprecated private final List<String> iconCommands;
	private final List<IconCommand> iconCommand;
	private final boolean showCoords;
	private int x; // TODO deprecate - use Location instead
	private int y; // TODO deprecate
	private int z; // TODO deprecate
	private final List<String> hints;
	private final boolean showHint;
	private boolean teleportable;
	private boolean hidden;
	private boolean discoverable;
	private final List<RegionEffect> effects;
	private final List<RegionRequirement> requirements;
	private final List<String> discoveredLore;
	private final boolean alwaysShowTitles;
	private List<String> title;
	private List<String> subtitle;
	private List<String> discoveredTitle;
	private List<String> discoveredSubtitle;
	private Regenerate regenerate;
	private int teleportCooldown;

	public ConfiguredRegion(@Nullable World world, String id, String customName,
							List<DiscoveryReward> rewards, List<RegionEffect> effects, int x, int y, int z) {
		this.world = world != null ? world.getUID() : null;
		this.id = id;
		this.customName = customName;
		this.rewards = rewards;
		this.sound = XSound.UI_TOAST_CHALLENGE_COMPLETE.parseSound();
		this.icon = XMaterial.TOTEM_OF_UNDYING.name();
		this.undiscoveredIcon = XMaterial.TOTEM_OF_UNDYING.name();
		this.iconCommands = new ArrayList<>();
		this.iconCommand = new ArrayList<>();
		this.showCoords = false;
		this.x = x;
		this.y = y;
		this.z = z;
		this.hints = new ArrayList<>();
		this.showHint = false;
		this.teleportable = false;
		this.hidden = false;
		this.discoverable = true;
		this.effects = effects;
		this.requirements = Collections.singletonList(new LevelRequirement(5));
		this.discoveredLore = new ArrayList<>();
		this.alwaysShowTitles = false;
		this.teleportCooldown = 0;
	}

	public ConfiguredRegion(@Nullable World world, String id, String customName,
							List<DiscoveryReward> rewards, List<RegionEffect> effects, Sound sound, XMaterial icon,
							int x, int y, int z) {
		this.world = world != null ? world.getUID() : null;
		this.id = id;
		this.customName = customName;
		this.rewards = rewards;
		this.sound = sound;
		this.icon = icon.name();
		this.undiscoveredIcon = icon.name();
		this.iconCommands = new ArrayList<>();
		this.iconCommand = new ArrayList<>();
		this.showCoords = false;
		this.x = x;
		this.y = y;
		this.z = z;
		this.hints = new ArrayList<>();
		this.showHint = false;
		this.teleportable = false;
		this.hidden = false;
		this.discoverable = true;
		this.effects = effects;
		this.requirements = Collections.singletonList(new LevelRequirement(5));
		this.discoveredLore = new ArrayList<>();
		this.alwaysShowTitles = false;
		this.teleportCooldown = 0;
	}
	
	public String getId() {
		return id;
	}
	
	public String getCustomName() {
		return customName;
	}

	public void setCustomName(String customName) {
		this.customName = customName;
	}

	@Nullable
	public List<DiscoveryReward> getRewards() {
		return rewards;
	}

	@Nullable
	public Sound getSound() {
		return sound;
	}
	
	@Nullable
	public ItemStack getIcon() {
		if (icon == null) return new ItemStack(XMaterial.TOTEM_OF_UNDYING.parseMaterial(true));
		if (icon.startsWith("hdb-") && JavaPlugin.getPlugin(RPGRegions.class).hasHeadDatabase()) return new ItemStack(new HeadDatabaseAPI().getItemHead(icon.replace("hdb-", "")));
		return XMaterial.valueOf(icon).parseItem(true);
	}

	@Nullable
	public ItemStack getUndiscoveredIcon() {
		if (undiscoveredIcon == null) return new ItemStack(XMaterial.TOTEM_OF_UNDYING.parseMaterial(true));
		if (undiscoveredIcon.startsWith("hdb-") && JavaPlugin.getPlugin(RPGRegions.class).hasHeadDatabase()) return new ItemStack(new HeadDatabaseAPI().getItemHead(undiscoveredIcon.replace("hdb-", "")));
		return XMaterial.valueOf(undiscoveredIcon).parseItem(true);
	}

	@NotNull
	@Deprecated
	public List<String> getIconCommands() {
		return iconCommands == null ? new ArrayList<>() : iconCommands;
	}

	@NotNull
	public List<IconCommand> getIconCommand() {
		return iconCommand == null ? new ArrayList<>() : iconCommand;
	}

	public int getX() {
		return x;
	}

	public int getY() {
		return y;
	}

	public int getZ() {
		return z;
	}
	
	public void setX(int x) {
		this.x = x;
	}
	
	public void setY(int y) {
		this.y = y;
	}
	
	public void setZ(int z) {
		this.z = z;
	}
	
	public boolean isShowCoords() {
		return showCoords;
	}

	@Nullable
	public List<String> getHints() {
		return hints;
	}

	public boolean isShowHint() {
		return showHint;
	}

	public boolean isTeleportable() {
		return teleportable;
	}

	public void setTeleportable(boolean teleportable) {
		this.teleportable = teleportable;
	}

	@Nullable
	public World getWorld() {
		return Bukkit.getWorld(world);
	}

	public boolean isDiscoverable() {
		return discoverable;
	}

	public void setDiscoverable(boolean discoverable) {
		this.discoverable = discoverable;
	}

	public boolean isHidden() {
		return hidden;
	}

	public void setHidden(boolean hidden) {
		this.hidden = hidden;
	}

	@Nullable
	public List<RegionEffect> getEffects() {
		return effects;
	}

	@Nullable
	public List<RegionRequirement> getRequirements() {
		return requirements;
	}
	
	@Nullable
	public List<String> getDiscoveredLore() {
		return discoveredLore;
	}

	public boolean alwaysShowTitles() {
		return alwaysShowTitles;
	}

	/**
	 * Gets the region title for a player. If region title is null, the translation files will be used.
	 * @param player the player
	 * @return A string list of title
	 */
	@NotNull
	public List<String> getTitle(Player player) {
		if (title == null) {
			return Translations.DISCOVERED_TITLE.getList(player, customName);
		}

        List<String> translatedTitle = new ArrayList<>();
        title.forEach(titles -> translatedTitle.add(ChatColor.translateAlternateColorCodes('&', titles)));
		return translatedTitle;
	}

	/**
	 * Gets the region subtitle for a player. If region subtitle is null, the translation files will be used.
	 * @param player the player
	 * @return A string list of subtitles
	 */
	@NotNull
	public List<String> getSubtitle(Player player) {
		if (subtitle == null) {
			return Translations.DISCOVERED_SUBTITLE.getList(player, customName);
		}

		List<String> translatedSubtitle = new ArrayList<>();
		subtitle.forEach(sub -> translatedSubtitle.add(ChatColor.translateAlternateColorCodes('&', sub)));
		return translatedSubtitle;
	}
	
	/**
	 * Gets the region discovered title for a player. If region title is null, the translation files will be used.
	 * @param player the player
	 * @return A string list of title
	 */
	@NotNull
	public List<String> getDiscoveredTitle(Player player) {
		if (title == null) {
			return Translations.ALREADY_DISCOVERED_TITLE.getList(player, customName);
		}
		
		List<String> translatedTitle = new ArrayList<>();
		discoveredTitle.forEach(titles -> translatedTitle.add(ChatColor.translateAlternateColorCodes('&', titles)));
		return translatedTitle;
	}
	
	/**
	 * Gets the region discovered subtitle for a player. If region subtitle is null, the translation files will be used.
	 * @param player the player
	 * @return A string list of subtitles
	 */
	@NotNull
	public List<String> getDiscoveredSubtitle(Player player) {
		if (discoveredSubtitle == null) {
			return Translations.ALREADY_DISCOVERED_SUBTITLE.getList(player, customName);
		}
		
		List<String> translatedSubtitle = new ArrayList<>();
		discoveredSubtitle.forEach(sub -> translatedSubtitle.add(ChatColor.translateAlternateColorCodes('&', sub)));
		return translatedSubtitle;
	}

	@Nullable
	public Regenerate getRegenerate() {
		return regenerate;
	}

	public void setRegenerate(@NotNull Regenerate regenerate) {
		this.regenerate = regenerate;
	}
	
	public int getTeleportCooldown() {
		return teleportCooldown;
	}

	public void setTeleportCooldown(int teleportCooldown) {
		this.teleportCooldown = teleportCooldown;
	}

	public void save(RPGRegions plugin) throws IOException {
		File file = new File(plugin.getDataFolder() + "/regions/" + this.id + ".json");
		Writer writer = new FileWriter(file);
		Gson gson = plugin.getGson();
		gson.toJson(this, writer);
		writer.flush();
		writer.close();
	}

	public void delete(RPGRegions plugin) {
		File file = new File(plugin.getDataFolder() + "/regions/" + this.id + ".json");
		file.delete();
	}
}
