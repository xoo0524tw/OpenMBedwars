package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.game.upgrade.UpgradeLevel;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class PlayerTriggerUpgradeEvent extends Event implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Player player;
   private final Arena arena;
   private final Team team;
   private final UpgradeLevel upgradeLevel;
   private final boolean isAPICall;
   private boolean broadcastingMessage;
   private boolean broadcastingTitle;
   private boolean broadcastingSound;
   private boolean takingFromQueue;
   private boolean cancelled = false;

   public PlayerTriggerUpgradeEvent(Player var1, Arena var2, Team var3, UpgradeLevel var4, boolean var5, boolean var6, boolean var7, boolean var8) {
      this.player = var1;
      this.arena = var2;
      this.team = var3;
      this.upgradeLevel = var4;
      this.isAPICall = false;
      this.broadcastingMessage = var5;
      this.broadcastingTitle = var6;
      this.broadcastingSound = var7;
      this.takingFromQueue = var8;
   }

   public PlayerTriggerUpgradeEvent(@Nullable Player var1, Arena var2, Team var3, UpgradeLevel var4) {
      this.player = var1;
      this.arena = var2;
      this.team = var3;
      this.upgradeLevel = var4;
      this.isAPICall = true;
   }

   @Nullable
   public Player getPlayer() {
      return this.player;
   }

   public boolean hasPlayer() {
      return this.player != null;
   }

   public Arena getArena() {
      return this.arena;
   }

   public Team getTeam() {
      return this.team;
   }

   public boolean isAPICall() {
      return this.isAPICall;
   }

   public boolean isTakingFromQueue() {
      return this.takingFromQueue;
   }

   public void setTakingFromQueue(boolean var1) {
      this.takingFromQueue = var1;
   }

   public boolean isBroadcastingMessage() {
      return this.broadcastingMessage;
   }

   public void setBroadcastingMessage(boolean var1) {
      this.broadcastingMessage = var1;
   }

   public boolean isBroadcastingTitle() {
      return this.broadcastingTitle;
   }

   public void setBroadcastingTitle(boolean var1) {
      this.broadcastingTitle = var1;
   }

   public boolean isBroadcastingSound() {
      return this.broadcastingSound;
   }

   public void setBroadcastingSound(boolean var1) {
      this.broadcastingSound = var1;
   }

   public UpgradeLevel getUpgradeLevel() {
      return this.upgradeLevel;
   }

   public double getAmplifier() {
      return this.upgradeLevel.getAmplifier();
   }

   public int getDuration() {
      return this.upgradeLevel.getDuration();
   }

   public boolean isTrap() {
      return this.upgradeLevel.isTrap();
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
