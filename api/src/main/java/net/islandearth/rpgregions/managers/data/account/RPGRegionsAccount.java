package net.islandearth.rpgregions.managers.data.account;

import net.islandearth.rpgregions.managers.data.region.Discovery;
import net.islandearth.rpgregions.utils.TimeEntry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class RPGRegionsAccount {

    private final UUID uuid;
    private final Map<String, Discovery> discoveries;
    private final List<AccountCooldown> cooldowns;
    private final Map<String, TimeEntry> secondsInRegion;

    public RPGRegionsAccount(UUID uuid, Map<String, Discovery> discoveries) {
        this.uuid = uuid;
        this.discoveries = discoveries;
        this.cooldowns = new ArrayList<>();
        this.secondsInRegion = new HashMap<>();
    }

    public UUID getUuid() {
        return uuid;
    }

    public Map<String, Discovery> getDiscoveries() {
        return discoveries;
    }

    public boolean hasDiscovered(String discoveryName) {
        return discoveries.containsKey(discoveryName);
    }

    public void addDiscovery(Discovery discovery) {
        discoveries.put(discovery.getDiscoveredName(), discovery);
    }

    public List<AccountCooldown> getCooldowns() {
        return cooldowns;
    }

    public Optional<TimeEntry> getTimeEntryInRegion(String region) {
        return Optional.ofNullable(secondsInRegion.getOrDefault(region, null));
    }

    public void addTimeEntryInRegion(String region, long time) {
        secondsInRegion.put(region, new TimeEntry(time));
    }

    public void removeStartTimeInRegion(String region) {
        secondsInRegion.remove(region);
    }

    public enum AccountCooldown {
        ICON_COMMAND,
        TELEPORT
    }
}