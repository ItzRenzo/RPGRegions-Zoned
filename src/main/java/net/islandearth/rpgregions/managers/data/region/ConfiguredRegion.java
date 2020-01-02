package net.islandearth.rpgregions.managers.data.region;

import com.google.gson.Gson;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.rewards.DiscoveryReward;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.List;

public class ConfiguredRegion {

	private String id;
	private List<DiscoveryReward> rewards;

	public ConfiguredRegion(String id, List<DiscoveryReward> rewards) {
		this.id = id;
		this.rewards = rewards;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getId() {
		return id;
	}

	public void setRewards(List<DiscoveryReward> rewards) {
		this.rewards = rewards;
	}

	public List<DiscoveryReward> getRewards() {
		return rewards;
	}

	public void save(RPGRegions plugin) throws IOException {
		File file = new File(plugin.getDataFolder() + "/regions/" + this.id + ".json");
		Writer writer = new FileWriter(file);
		Gson gson = plugin.getGson();
		gson.toJson(this, writer);
		writer.flush();
		writer.close();
	}
}
