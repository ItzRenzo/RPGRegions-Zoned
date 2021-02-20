package net.islandearth.rpgregions.requirements;

import com.alonsoaliaga.alonsolevels.api.AlonsoLevelsAPI;
import org.bukkit.entity.Player;

public class AlonsoLevelRequirement extends LevelRequirement {

    public AlonsoLevelRequirement(int level) {
        super(level);
    }

    @Override
    public boolean meetsRequirements(Player player) {
        return AlonsoLevelsAPI.getLevel(player.getUniqueId()) >= this.getLevel();
    }
}
