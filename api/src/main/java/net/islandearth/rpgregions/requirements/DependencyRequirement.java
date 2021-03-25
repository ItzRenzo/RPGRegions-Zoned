package net.islandearth.rpgregions.requirements;

import com.google.common.collect.ImmutableList;
import net.islandearth.rpgregions.api.IRPGRegionsAPI;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DependencyRequirement extends RegionRequirement {
    
    private final List<String> requiredRegions;

    public DependencyRequirement(IRPGRegionsAPI api) {
        this(api, new ArrayList<>());
    }

    public DependencyRequirement(IRPGRegionsAPI api, List<String> requiredRegions) {
        super(api);
        this.requiredRegions = requiredRegions;
    }
    
    /**
     * Returns an immutable list of required regions by their ID.
     * @return immutable list of required regions
     */
    public ImmutableList<String> getRequiredRegions() {
        return ImmutableList.copyOf(requiredRegions);
    }
    
    public boolean meetsRequirements(List<String> discoveries) {
        return discoveries.containsAll(requiredRegions);
    }
    
    @Override
    @Deprecated
    public boolean meetsRequirements(Player player) {
        return meetsRequirements(Collections.emptyList());
    }
    
    @Override
    public String getName() {
        return "Dependency";
    }
    
    @Override
    public String getText(Player player) {
        return "Regions " + String.join(", ", requiredRegions);
    }
}
