package net.islandearth.rpgregions.managers.data.account;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RPGRegionsAccount {

	public List<String> getDiscoveredRegions() {
		return discoveredRegions;
	}

	private List<String> discoveredRegions = new ArrayList<>();

	public RPGRegionsAccount(UUID uuid) {
		
	}
}
