package de.marcely.bedwars.api.game.upgrade;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.Queue;
import org.bukkit.entity.Player;

public interface UpgradeState {
   Arena getArena();

   Team getTeam();

   int getCurrentLevel(Upgrade var1);

   @Nullable
   UpgradeLevel getCurrentUpgradeLevel(Upgrade var1);

   @Nullable
   UpgradeLevel setCurrentUpgradeLevel(UpgradeLevel var1);

   boolean doUpgrade(UpgradeLevel var1, @Nullable Player var2);

   @Nullable
   UpgradeLevel clearUpgrade(Upgrade var1);

   @Nullable
   UpgradeLevel getNextUpgradeLevel(Upgrade var1);

   boolean isMaxLevel(Upgrade var1);

   Collection<UpgradeLevel> getActiveUpgrades();

   Queue<QueuedTrap> getQueuedTraps();

   boolean queueTrap(QueuedTrap var1, boolean var2);

   boolean removeTrap(QueuedTrap var1, Player var2);

   void clearTrapQueue();

   void triggerTrap(Player var1, Team var2, boolean var3);
}
