package net.islandearth.rpgregions.managers.data.account;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RPGRegionsAccount {

	private UUID uuid;
	private List<String> discoveredRegions = new ArrayList<>();

	public RPGRegionsAccount(UUID uuid, List<String> discoveredRegions) {
		this.discoveredRegions = discoveredRegions;
	}

	public List<String> getDiscoveredRegions() {
		return discoveredRegions;
	}
}