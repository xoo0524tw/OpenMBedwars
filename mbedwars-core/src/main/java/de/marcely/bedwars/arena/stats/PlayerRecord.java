package de.marcely.bedwars.arena.stats;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.PlayerKillPlayerRecord;
import de.marcely.bedwars.api.arena.QuitPlayerMemory;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerTeamChangeEvent;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardUpdateCause;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.player.DefaultPlayerStatSet;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.api.impl.shop.ImplBuyGroup;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.handler.ArenaPlayersHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.gui.hud.ActionBarAnimation;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.FastUtil;

public final class PlayerRecord {
   private final Player player;
   private final Arena arena;
   private Team team;
   private Instant lastRejoinTime;
   private Duration playTime = Duration.ZERO;
   private Inventory privateInventory;
   private Collection<Runnable> joinListeners = new ArrayList<>(0);
   private List<PlayerKillPlayerRecord> killHistory = new ArrayList<>();
   private Duration countedPlayTime = Duration.ZERO;
   private Map<ImplBuyGroup, Integer> buyGroupLevels;
   private Set<ImplShopItem> oneTimePurchaseBoughtItems;
   private ActionBarAnimation actionBar;
   private boolean trapBypass;
   private boolean trapBypassKeepOnDeath;
   private int shopResourcesSpentAmount;
   private boolean processingKick;

   public boolean hasJoinListeners() {
      return this.joinListeners != null;
   }

   public void runJoinListeners() {
      if (this.joinListeners != null) {
         this.joinListeners.forEach(Runnable::run);
         this.joinListeners = null;
      }
   }

   public void setTeam(@Nullable Team var1) {
      if (var1 == null && this.arena.getStatus() != ArenaStatus.LOBBY) {
         throw new IllegalStateException("Team can't be null outside of lobby phase");
      }

      ArenaPlayersHandler var2 = this.arena.getPlayersHandler();
      Team var3 = this.team;
      if (var3 != var1 && var2.getPlayersInTeam(var1).size() < this.arena.getPlayersPerTeam()) {
         this.team = var1;
         if (var3 != null) {
            var2.teamPlayers.computeIfPresent(var3, (var1x, var2x) -> {
               var2x.remove(this.player);
               return (List)(var2x.isEmpty() ? null : var2x);
            });
            this.arena.updateTeamActionBar(var3);
            this.arena.updateTeamColors(var3);
         }

         if (var1 != null) {
            var2.teamPlayers.computeIfAbsent(var1, var0 -> new CopyOnWriteArrayList<>()).add(this.player);
            this.arena.updateTeamActionBar(var1);
            this.arena.updateTeamColors(var1);
         }

         this.arena.updateScoreboard(ScoreboardUpdateCause.PLAYER_TEAM_CHANGE, this.player);
         Bukkit.getPluginManager().callEvent(new PlayerTeamChangeEvent(this.player, this.arena.getApiArena(), var3, var1));
      }
   }

   public Inventory getPrivateInventory() {
      if (this.team == null) {
         throw new IllegalStateException("Not in a team");
      }

      if (this.privateInventory == null) {
         this.privateInventory = createPrivateInventory(this.player, this.team);
      }

      return this.privateInventory;
   }

   @Nullable
   public Inventory getPrivateInventoryOrNull() {
      return this.privateInventory;
   }

   public static Inventory createPrivateInventory(@Nullable Player var0, Team var1) {
      return Bukkit.createInventory(
         null, InventoryType.CHEST, Message.of(Messages.PlayerPrivateInventory_Title).withPlaceholder("team", var1.getDisplayName()).withPlaceholder("teamcolor", var1.getBungeeChatColor()).done(var0)
      );
   }

   public int getRecentKillsCount(Team var1, double var2) {
      return (int)this.killHistory
         .stream()
         .filter(var1x -> var1x.getKilledTeam() == var1)
         .filter(var2x -> Duration.between(var2x.getTime(), Instant.now()).toMinutes() < var2)
         .count();
   }

   public void recordKill(Player var1, Team var2) {
      this.killHistory.add(new PlayerKillPlayerRecord(var1.getUniqueId(), var2, Instant.now()));
   }

   public Duration getPlayTime() {
      return this.getPlayTimeAt(Instant.now());
   }

   private Duration getPlayTimeAt(Instant var1) {
      if (this.arena.getStatus() == ArenaStatus.END_LOBBY) {
         var1 = this.arena.getRoundStopTime();
      }

      return this.playTime.plus(Duration.between(this.getEffectiveStartTime(), var1));
   }

   public void flushPlayTime() {
      if (this.arena.getStatus() != ArenaStatus.LOBBY) {
         Duration var1 = this.getPlayTime();
         Duration var2 = var1.minus(this.countedPlayTime);
         if (!var2.isZero() && !var2.isNegative()) {
            this.countedPlayTime = var1;
            Service.playerStatsStorage.getOrLoad(this.player, var1x -> DefaultPlayerStatSet.PLAY_TIME.addValue(var1x, var2.toMillis()));
         }
      }
   }

   private Instant getEffectiveStartTime() {
      if (this.arena.getStatus() == ArenaStatus.LOBBY) {
         throw new IllegalStateException("Arena round hasn't started yet");
      } else if (this.lastRejoinTime != null) {
         return this.lastRejoinTime;
      } else if (this.arena.getRoundStartTime() != null) {
         return this.arena.getRoundStartTime();
      } else {
         throw new IllegalStateException();
      }
   }

   public int getNextBuyGroupLevel(ImplBuyGroup var1) {
      var1 = var1.getOriginalImpl();
      if (var1 == null) {
         return 1;
      }

      Integer var2;
      if (this.buyGroupLevels == null) {
         var2 = null;
      } else {
         var2 = this.buyGroupLevels.get(var1);
      }

      if (var2 == null) {
         List<Integer> var5 = var1.getLevels().stream().filter(var0 -> var0 > 0).collect(Collectors.toList());
         return Collections.min(var5);
      } else {
         List<Integer> var3 = var1.getLevels().stream().filter(var1x -> var1x > var2).collect(Collectors.toList());
         return var3.isEmpty() ? var2 : Collections.min(var3);
      }
   }

   @Nullable
   public Integer setBuyGroupLevel(ImplBuyGroup var1, int var2) {
      if (this.buyGroupLevels == null) {
         this.buyGroupLevels = new HashMap<>();
      }

      return this.buyGroupLevels.put(var1, var2);
   }

   @Nullable
   public Integer getBuyGroupLevel(ImplBuyGroup var1) {
      return this.buyGroupLevels == null ? null : this.buyGroupLevels.get(var1);
   }

   public int getBuyGroupLevelOrDefault(ImplBuyGroup var1, int var2) {
      return this.buyGroupLevels == null ? var2 : this.buyGroupLevels.getOrDefault(var1, var2);
   }

   public QuitPlayerMemory toQuitPlayerMemory(@Nullable BukkitTask var1, boolean var2) {
      Instant var3 = Instant.now();
      QuitPlayerMemory var4 = new QuitPlayerMemory(
         this.player, this.team, var2, this.getEffectiveStartTime(), var3, this.getPlayTimeAt(var3), this.trapBypass, this.getPrivateInventory(), var1, this.shopResourcesSpentAmount
      );
      var4.getKillHistory().addAll(this.killHistory);
      if (this.buyGroupLevels != null) {
         var4.getBuyGroupLevels().putAll(this.buyGroupLevels);
      }

      if (this.oneTimePurchaseBoughtItems != null) {
         var4.getOneTimePurchaseBoughtItems().addAll(this.oneTimePurchaseBoughtItems);
      }

      return var4;
   }

   public void restoreFromQuitMemory(QuitPlayerMemory var1) {
      this.team = var1.getTeam();
      this.lastRejoinTime = Instant.now();
      this.playTime = this.countedPlayTime = var1.getPlayTime();
      this.trapBypass = var1.getBypassTraps();
      this.shopResourcesSpentAmount = var1.getShopResourcesSpentAmount();
      IdentityHashMap var2 = new IdentityHashMap();

      for (Entry var4 : var1.getBuyGroupLevels().entrySet()) {
         if (var4.getKey() != null && var4.getValue() != null) {
            var2.put((ImplBuyGroup)var4.getKey(), (Integer)var4.getValue());
         }
      }

      if (!var2.isEmpty()) {
         this.buyGroupLevels = var2;
      }

      Set var5 = FastUtil.newObjectSet();

      for (ShopItem var7 : var1.getOneTimePurchaseBoughtItems()) {
         if (var7 != null) {
            var5.add((ImplShopItem)var7);
         }
      }

      this.oneTimePurchaseBoughtItems = var5;
      this.privateInventory = var1.getPlayerPrivateInventory();
      this.killHistory = var1.getKillHistory()
         .stream()
         .sorted(Comparator.comparing(PlayerKillPlayerRecord::getTime))
         .collect(Collectors.toCollection(ArrayList::new));
   }

   public boolean isInvalidated() {
      return this.arena.getPlayersHandler().getRecord(this.player) != this
         ? true
         : this.arena.getStatus() == ArenaStatus.END_LOBBY && this.lastRejoinTime != null && this.lastRejoinTime.isAfter(this.arena.getRoundStopTime());
   }

   @Generated
   public Player getPlayer() {
      return this.player;
   }

   @Generated
   public Arena getArena() {
      return this.arena;
   }

   @Generated
   public Team getTeam() {
      return this.team;
   }

   @Generated
   public Instant getLastRejoinTime() {
      return this.lastRejoinTime;
   }

   @Generated
   public Collection<Runnable> getJoinListeners() {
      return this.joinListeners;
   }

   @Generated
   public List<PlayerKillPlayerRecord> getKillHistory() {
      return this.killHistory;
   }

   @Generated
   public Duration getCountedPlayTime() {
      return this.countedPlayTime;
   }

   @Generated
   public Map<ImplBuyGroup, Integer> getBuyGroupLevels() {
      return this.buyGroupLevels;
   }

   @Generated
   public Set<ImplShopItem> getOneTimePurchaseBoughtItems() {
      return this.oneTimePurchaseBoughtItems;
   }

   @Generated
   public ActionBarAnimation getActionBar() {
      return this.actionBar;
   }

   @Generated
   public boolean isTrapBypass() {
      return this.trapBypass;
   }

   @Generated
   public boolean isTrapBypassKeepOnDeath() {
      return this.trapBypassKeepOnDeath;
   }

   @Generated
   public int getShopResourcesSpentAmount() {
      return this.shopResourcesSpentAmount;
   }

   @Generated
   public boolean isProcessingKick() {
      return this.processingKick;
   }

   @Generated
   @Override
   public String toString() {
      return "PlayerRecord(player="
         + this.getPlayer()
         + ", arena="
         + this.getArena()
         + ", team="
         + this.getTeam()
         + ", lastRejoinTime="
         + this.getLastRejoinTime()
         + ", playTime="
         + this.getPlayTime()
         + ", privateInventory="
         + this.getPrivateInventory()
         + ", joinListeners="
         + this.getJoinListeners()
         + ", killHistory="
         + this.getKillHistory()
         + ", countedPlayTime="
         + this.getCountedPlayTime()
         + ", buyGroupLevels="
         + this.getBuyGroupLevels()
         + ", oneTimePurchaseBoughtItems="
         + this.getOneTimePurchaseBoughtItems()
         + ", actionBar="
         + this.getActionBar()
         + ", trapBypass="
         + this.isTrapBypass()
         + ", trapBypassKeepOnDeath="
         + this.isTrapBypassKeepOnDeath()
         + ", shopResourcesSpentAmount="
         + this.getShopResourcesSpentAmount()
         + ", processingKick="
         + this.isProcessingKick()
         + ")";
   }

   @Generated
   public PlayerRecord(Player var1, Arena var2) {
      this.player = var1;
      this.arena = var2;
   }

   @Generated
   public void setBuyGroupLevels(Map<ImplBuyGroup, Integer> var1) {
      this.buyGroupLevels = var1;
   }

   @Generated
   public void setOneTimePurchaseBoughtItems(Set<ImplShopItem> var1) {
      this.oneTimePurchaseBoughtItems = var1;
   }

   @Generated
   public void setActionBar(ActionBarAnimation var1) {
      this.actionBar = var1;
   }

   @Generated
   public void setTrapBypass(boolean var1) {
      this.trapBypass = var1;
   }

   @Generated
   public void setTrapBypassKeepOnDeath(boolean var1) {
      this.trapBypassKeepOnDeath = var1;
   }

   @Generated
   public void setShopResourcesSpentAmount(int var1) {
      this.shopResourcesSpentAmount = var1;
   }

   @Generated
   public void setProcessingKick(boolean var1) {
      this.processingKick = var1;
   }
}
