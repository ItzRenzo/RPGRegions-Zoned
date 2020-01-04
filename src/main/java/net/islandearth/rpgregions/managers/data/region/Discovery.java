package net.islandearth.rpgregions.managers.data.region;

import java.util.Date;

public interface Discovery {

	/**
	 * Gets the date this discovery was made.
	 * @return date of discovery
	 */
	Date getDate();

	/**
	 * Gets the name of the region that was discovered.
	 * @return name of region discovered
	 */
	String getRegion();
}
