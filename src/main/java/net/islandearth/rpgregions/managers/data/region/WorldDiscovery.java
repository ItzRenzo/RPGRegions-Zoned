package net.islandearth.rpgregions.managers.data.region;

import java.util.Date;

public class WorldDiscovery implements Discovery {

	private Date date;
	private String region;

	public WorldDiscovery(Date date, String region) {
		this.date = date;
		this.region = region;
	}

	@Override
	public Date getDate() {
		return date;
	}

	@Override
	public String getRegion() {
		return region;
	}
}
