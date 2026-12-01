package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.game.upgrade.UpgradeLevel;
import de.marcely.bedwars.api.game.upgrade.UpgradeState;
import de.marcely.bedwars.tools.Validate;
import java.util.Collections;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.plugin.Plugin;

public class PlayerBuyUpgradeEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final Team team;
   private final UpgradeState upgradeState;
   private final UpgradeLevel level;
   private final List<PlayerBuyUpgradeEvent.Problem> problems;
   private boolean broadcastingMessage;
   private boolean broadcastingSound;
   private boolean doingUpgrade;
   private boolean takePayments;

   public PlayerBuyUpgradeEvent(
      Player var1,
      Arena var2,
      Team var3,
      UpgradeState var4,
      UpgradeLevel var5,
      List<PlayerBuyUpgradeEvent.Problem> var6,
      boolean var7,
      boolean var8,
      boolean var9,
      boolean var10
   ) {
      super(var1);
      this.arena = var2;
      this.team = var3;
      this.upgradeState = var4;
      this.level = var5;
      this.problems = var6;
      this.broadcastingMessage = var7;
      this.broadcastingSound = var8;
      this.doingUpgrade = var9;
      this.takePayments = var10;
   }

   public Arena getArena() {
      return this.arena;
   }

   public Team getTeam() {
      return this.team;
   }

   public UpgradeState getUpgradeState() {
      return this.upgradeState;
   }

   public boolean isTrap() {
      return this.level.isTrap();
   }

   public UpgradeLevel getUpgradeLevel() {
      return this.level;
   }

   public boolean isBroadcastingMessage() {
      return this.broadcastingMessage;
   }

   public void setBroadcastingMessage(boolean var1) {
      this.broadcastingMessage = var1;
   }

   public boolean isBroadcastingSound() {
      return this.broadcastingSound;
   }

   public void setBroadcastingSound(boolean var1) {
      this.broadcastingSound = var1;
   }

   public List<PlayerBuyUpgradeEvent.Problem> getProblems() {
      return Collections.unmodifiableList(this.problems);
   }

   public boolean addProblem(PlayerBuyUpgradeEvent.Problem var1) {
      Validate.notNull(var1, "problem");
      return this.problems.add(var1);
   }

   public boolean addProblem(PlayerBuyUpgradeEvent.DefaultProblem var1) {
      Validate.notNull(var1, "problem");
      return this.problems.add(var1.get());
   }

   public boolean removeProblem(PlayerBuyUpgradeEvent.Problem var1) {
      Validate.notNull(var1, "problem");
      return this.problems.remove(var1);
   }

   public boolean removeProblem(PlayerBuyUpgradeEvent.DefaultProblem var1) {
      Validate.notNull(var1, "problem");
      return this.problems.remove(var1.get());
   }

   public int removeAllProblems() {
      int var1 = this.problems.size();
      this.problems.clear();
      return var1;
   }

   public boolean isDoingUpgrade() {
      return this.doingUpgrade;
   }

   public void setDoingUpgrade(boolean var1) {
      this.doingUpgrade = var1;
   }

   public boolean isTakingPayments() {
      return this.takePayments;
   }

   public void setTakingPayments(boolean var1) {
      this.takePayments = var1;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   public enum DefaultProblem {
      NOT_ENOUGH_ITEMS,
      MAX_UPGRADE_VALUE;

      public PlayerBuyUpgradeEvent.Problem instance;

      public PlayerBuyUpgradeEvent.Problem get() {
         return this.instance;
      }
   }

   public abstract static class Problem {
      public abstract Plugin getPlugin();

      public abstract void handleNotification(PlayerBuyUpgradeEvent var1);
   }
}
