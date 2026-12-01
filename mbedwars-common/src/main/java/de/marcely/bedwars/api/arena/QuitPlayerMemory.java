package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.api.game.shop.BuyGroup;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.metadata.MetadataStoreBase;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.metadata.Metadatable;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class QuitPlayerMemory implements Metadatable {
   private final UUID uuid;
   private final String username;
   private Team team;
   private boolean rejoinPermitted;
   private boolean bypassTraps;
   private Instant lastJoinTime;
   private Instant quitTime;
   private Duration playTime;
   private BukkitTask soloRejoinTask;
   private int shopResourcesSpentAmount;
   private final List<PlayerKillPlayerRecord> killHistory = new ArrayList<>();
   private final Map<BuyGroup, Integer> buyGroupLevels = new IdentityHashMap<>();
   private final Set<ShopItem> oneTimePurchaseBoughtItems = new HashSet<>();
   private final Inventory playerPrivateInventory;
   private final Map<String, Number> gameStats = new HashMap<>();
   private final MetadataStoreBase<QuitPlayerMemory> metadataStore;

   public QuitPlayerMemory(
      OfflinePlayer var1,
      Team var2,
      boolean var3,
      Instant var4,
      Instant var5,
      Duration var6,
      boolean var7,
      Inventory var8,
      @Nullable BukkitTask var9,
      int var10
   ) {
      this(var1.getUniqueId(), var1.getName(), var2, var3, var4, var5, var6, var7, var8, var9, var10);
   }

   public QuitPlayerMemory(
      UUID var1,
      String var2,
      Team var3,
      boolean var4,
      Instant var5,
      Instant var6,
      Duration var7,
      boolean var8,
      Inventory var9,
      @Nullable BukkitTask var10,
      int var11
   ) {
      Validate.notNull(var1, "uuid");
      Validate.notNull(var2, "username");
      Validate.notNull(var3, "team");
      Validate.notNull(var9, "playerPrivateInventory");
      Validate.notNull(var5, "lastJoinTime");
      Validate.notNull(var6, "quitTime");
      this.uuid = var1;
      this.username = var2;
      this.team = var3;
      this.rejoinPermitted = var4;
      this.playerPrivateInventory = var9;
      this.bypassTraps = var8;
      this.lastJoinTime = var5;
      this.quitTime = var6;
      this.playTime = var7;
      this.soloRejoinTask = var10;
      this.shopResourcesSpentAmount = var11;
      this.metadataStore = new MetadataStoreBase<QuitPlayerMemory>() {
         protected String disambiguate(QuitPlayerMemory var1, String var2x) {
            return var2x;
         }
      };
   }

   public UUID getUniqueId() {
      return this.uuid;
   }

   public String getUsername() {
      return this.username;
   }

   public Team getTeam() {
      return this.team;
   }

   public void setTeam(Team var1) {
      Validate.notNull(var1, "team");
      this.team = var1;
   }

   public boolean isRejoinPermitted() {
      return this.rejoinPermitted;
   }

   public void setRejoinPermitted(boolean var1) {
      this.rejoinPermitted = var1;
   }

   public boolean getBypassTraps() {
      return this.bypassTraps;
   }

   public void setBypassTraps(boolean var1) {
      this.bypassTraps = var1;
   }

   public Instant getLastJoinTime() {
      return this.lastJoinTime;
   }

   public void setLastJoinTime(Instant var1) {
      Validate.notNull(var1, "time");
      this.lastJoinTime = var1;
   }

   public Instant getQuitTime() {
      return this.quitTime;
   }

   public void setQuitTime(Instant var1) {
      Validate.notNull(var1, "time");
      this.quitTime = var1;
   }

   public Duration getPlayTime() {
      return this.playTime;
   }

   public void setPlayTime(Duration var1) {
      Validate.notNull(var1, "playTime");
      this.playTime = var1;
   }

   public List<PlayerKillPlayerRecord> getKillHistory() {
      return this.killHistory;
   }

   public Map<BuyGroup, Integer> getBuyGroupLevels() {
      return this.buyGroupLevels;
   }

   public Inventory getPlayerPrivateInventory() {
      return this.playerPrivateInventory;
   }

   public Set<ShopItem> getOneTimePurchaseBoughtItems() {
      return this.oneTimePurchaseBoughtItems;
   }

   @Nullable
   public BukkitTask getSoloRejoinTask() {
      return this.soloRejoinTask;
   }

   public void setSoloRejoinTask(@Nullable BukkitTask var1) {
      this.soloRejoinTask = var1;
   }

   public Map<String, Number> getGameStats() {
      return this.gameStats;
   }

   public int getShopResourcesSpentAmount() {
      return this.shopResourcesSpentAmount;
   }

   public void setShopResourcesSpentAmount(int var1) {
      this.shopResourcesSpentAmount = var1;
   }

   public List<MetadataValue> getMetadata(String var1) {
      return this.metadataStore.getMetadata(this, var1);
   }

   public boolean hasMetadata(String var1) {
      return this.metadataStore.hasMetadata(this, var1);
   }

   public void removeMetadata(String var1, Plugin var2) {
      this.metadataStore.removeMetadata(this, var1, var2);
   }

   public void setMetadata(String var1, MetadataValue var2) {
      this.metadataStore.setMetadata(this, var1, var2);
   }

   public static QuitPlayerMemory constructMidgame(Player var0, Team var1) {
      Validate.notNull(var0, "player");
      Validate.notNull(var1, "team");
      return BedwarsAPILayer.INSTANCE.constructMemoryMidgame(var0.getUniqueId(), var0.getName(), var1, var0);
   }

   public static QuitPlayerMemory constructMidgame(RemotePlayer var0, Team var1) {
      Validate.notNull(var0, "player");
      Validate.notNull(var1, "team");
      return BedwarsAPILayer.INSTANCE.constructMemoryMidgame(var0.getUniqueId(), var0.getName(), var1, var0.asBukkit());
   }
}
