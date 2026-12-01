package de.marcely.bedwars.api.game.upgrade;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.List;
import org.bukkit.entity.Player;

public interface Upgrade {
   String getId();

   boolean isRepeatable();

   boolean isPriceAutoScaling();

   @Nullable
   ArenaConditionGroup getRestriction();

   void setRestriction(@Nullable ArenaConditionGroup var1);

   boolean isApplicable(Arena var1);

   @Nullable
   UpgradeLevel getLevel(int var1);

   List<UpgradeLevel> getLevels();

   UpgradeLevel getMinLevel();

   UpgradeLevel getMaxLevel();

   Upgrade.State getState(Player var1, Arena var2, Team var3);

   enum State {
      NOT_UPGRADEABLE,
      UPGRADEABLE,
      MAXIMUM;
   }
}
