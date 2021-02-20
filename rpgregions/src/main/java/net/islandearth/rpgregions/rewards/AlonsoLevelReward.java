package net.islandearth.rpgregions.rewards;

import com.alonsoaliaga.alonsolevels.api.AlonsoLevelsAPI;
import org.bukkit.entity.Player;

public class AlonsoLevelReward extends LevelReward {

    public AlonsoLevelReward(int level) {
        super(level);
    }

    @Override
    public void award(Player player) {
        AlonsoLevelsAPI.addLevel(player.getUniqueId(), 1);
    }
}
