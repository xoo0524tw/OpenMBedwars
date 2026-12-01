package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Set;
import java.util.UUID;
import lombok.Generated;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class PlayerDataPurgeEvent extends Event implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final CommandSender executingSender;
   private final UUID affectedPlayerUUID;
   private final boolean purgeStats;
   private final boolean purgeAchievements;
   private final boolean purgeProperties;
   private final boolean cacheOnly;
   private final Set<String> statSetIds;
   private boolean cancelled = false;

   public PlayerDataPurgeEvent(
      @Nullable CommandSender var1, @Nullable UUID var2, boolean var3, boolean var4, boolean var5, boolean var6, @Nullable Set<String> var7
   ) {
      this.executingSender = var1;
      this.affectedPlayerUUID = var2;
      this.purgeStats = var3;
      this.purgeAchievements = var4;
      this.purgeProperties = var5;
      this.cacheOnly = var6;
      this.statSetIds = var7;
   }

   @Nullable
   public CommandSender getExecutingSender() {
      return this.executingSender;
   }

   @Nullable
   public UUID getAffectedPlayerUUID() {
      return this.affectedPlayerUUID;
   }

   public boolean isAffectingAllPlayers() {
      return this.affectedPlayerUUID == null;
   }

   public boolean isAffectingStats() {
      return this.purgeStats;
   }

   public boolean isAffectingProperties() {
      return this.purgeProperties;
   }

   public boolean isAffectingAchievements() {
      return this.purgeAchievements;
   }

   public boolean isCacheOnly() {
      return this.cacheOnly;
   }

   @Nullable
   public Set<String> getRestrictedStatSetIds() {
      return this.statSetIds;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   @Generated
   public boolean isCancelled() {
      return this.cancelled;
   }

   @Generated
   public void setCancelled(boolean var1) {
      this.cancelled = var1;
   }
}
