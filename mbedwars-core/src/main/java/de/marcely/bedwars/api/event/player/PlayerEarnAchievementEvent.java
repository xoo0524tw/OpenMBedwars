package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.player.PlayerAchievement;
import de.marcely.bedwars.api.player.PlayerAchievements;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class PlayerEarnAchievementEvent extends Event implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Player player;
   private final PlayerAchievement achievement;
   private final PlayerAchievements achievementsData;
   private boolean cancel = false;

   public PlayerEarnAchievementEvent(Player var1, PlayerAchievement var2, PlayerAchievements var3, boolean var4) {
      super(var4);
      this.player = var1;
      this.achievement = var2;
      this.achievementsData = var3;
   }

   public Player getPlayer() {
      return this.player;
   }

   public PlayerAchievement getAchievement() {
      return this.achievement;
   }

   public PlayerAchievements getPlayerAchievementsData() {
      return this.achievementsData;
   }

   public boolean isCancelled() {
      return this.cancel;
   }

   public void setCancelled(boolean var1) {
      this.cancel = var1;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
