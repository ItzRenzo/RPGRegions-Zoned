package net.islandearth.rpgregions.managers.data.account;

import net.islandearth.rpgregions.managers.data.region.Discovery;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RPGRegionsAccount {

	private UUID uuid;
	private List<Discovery> discoveredRegions = new ArrayList<>();

	public RPGRegionsAccount(UUID uuid, List<Discovery> discoveredRegions) {
		this.discoveredRegions = discoveredRegions;
	}

	public List<Discovery> getDiscoveredRegions() {
		return discoveredRegions;
	}

	public void addDiscovery(Discovery discovery) {
		discoveredRegions.add(discovery);
	}
}