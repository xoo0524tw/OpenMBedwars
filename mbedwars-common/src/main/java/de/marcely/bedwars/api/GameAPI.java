package de.marcely.bedwars.api;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaBuilder;
import de.marcely.bedwars.api.arena.ArenaCloningManager;
import de.marcely.bedwars.api.arena.CustomMode;
import de.marcely.bedwars.api.arena.CustomModeType;
import de.marcely.bedwars.api.arena.PlayerDamageInfo;
import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.game.lobby.LobbyItem;
import de.marcely.bedwars.api.game.lobby.LobbyItemHandler;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardHandler;
import de.marcely.bedwars.api.game.shop.BuyGroup;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopOpenCause;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayout;
import de.marcely.bedwars.api.game.shop.product.ItemShopProduct;
import de.marcely.bedwars.api.game.spawner.CustomDropTypeHandler;
import de.marcely.bedwars.api.game.spawner.DropType;
import de.marcely.bedwars.api.game.specialitem.SpecialItem;
import de.marcely.bedwars.api.game.specialitem.SpecialItemType;
import de.marcely.bedwars.api.game.spectator.Spectator;
import de.marcely.bedwars.api.game.spectator.SpectatorItem;
import de.marcely.bedwars.api.game.spectator.SpectatorItemHandler;
import de.marcely.bedwars.api.game.upgrade.Upgrade;
import de.marcely.bedwars.api.game.upgrade.UpgradeShopOpenCause;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandler;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayout;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.location.XYZ;
import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public interface GameAPI {
   ArenaBuilder createArena();

   Collection<Arena> getArenas();

   @Nullable
   Arena getArenaByName(String var1);

   @Nullable
   Arena getArenaByExactName(String var1);

   @Nullable
   Arena getArenaByPlayer(Player var1);

   @Nullable
   Arena getArenaBySpectator(Player var1);

   @Nullable
   Collection<Arena> getArenaByLocation(Location var1);

   boolean isArenaNameValid(String var1);

   Collection<? extends LobbyItem> getLobbyItems();

   @Nullable
   Collection<? extends LobbyItem> getLobbyItems(int var1);

   @Nullable
   LobbyItem getVisibleLobbyItem(int var1, Player var2, Arena var3);

   Collection<LobbyItemHandler> getLobbyItemHandlers();

   @Nullable
   LobbyItemHandler getLobbyItemHandler(String var1);

   boolean registerLobbyItemHandler(LobbyItemHandler var1);

   boolean unregisterLobbyItemHandler(LobbyItemHandler var1);

   boolean forceLobbyHotbarRefresh(Player var1);

   Collection<DropType> getDropTypes();

   @Nullable
   DropType getDropTypeByDrop(ItemStack var1);

   @Nullable
   DropType getDropTypeById(String var1);

   boolean registerCustomSpawnerHandler(CustomDropTypeHandler var1);

   boolean unregisterCustomSpawnerHandler(CustomDropTypeHandler var1);

   Collection<CustomDropTypeHandler> getCustomSpawnerHandlers();

   Collection<Player> getSpectatingPlayers();

   Collection<Spectator> getSpectators();

   boolean isSpectator(Player var1);

   @Nullable
   Spectator getSpectatorByPlayer(Player var1);

   @Nullable
   SpectatorItem getSpectatorItem(int var1);

   Collection<SpectatorItemHandler> getSpectatorItemHandlers();

   @Nullable
   SpectatorItemHandler getSpectatorItemHandler(String var1);

   boolean registerSpectatorItemHandler(SpectatorItemHandler var1);

   boolean unregisterSpectatorItemHandler(SpectatorItemHandler var1);

   Collection<ShopPage> getShopPages();

   Collection<ShopItem> getShopItems();

   @Nullable
   ShopItem getShopItemById(String var1);

   @Nullable
   ItemShopProduct getItemShopProduct(ItemStack var1);

   Collection<BuyGroup> getBuyGroups();

   @Nullable
   BuyGroup getBuyGroup(String var1);

   Collection<ShopLayout> getShopLayouts();

   @Nullable
   ShopLayout getShopLayout(String var1);

   boolean registerShopLayout(ShopLayout var1);

   boolean unregisterShopLayout(ShopLayout var1);

   ShopLayout getDefaultShopLayout();

   Collection<UpgradeShopLayout> getUpgradeShopLayouts();

   @Nullable
   UpgradeShopLayout getUpgradeShopLayout(String var1);

   boolean registerUpgradeShopLayout(UpgradeShopLayout var1);

   boolean unregisterUpgradeShopLayout(UpgradeShopLayout var1);

   UpgradeShopLayout getDefaultUpgradeShopLayout();

   void openAchievementsGUI(Player var1);

   void openShop(Player var1, ShopLayout var2, ShopOpenCause var3, @Nullable ShopPage var4);

   default void openShop(Player var1, ShopLayout var2, ShopOpenCause var3) {
      this.openShop(var1, var2, var3, null);
   }

   default void openShop(Player var1, ShopLayout var2) {
      this.openShop(var1, var2, ShopOpenCause.PLUGIN, null);
   }

   default void openShop(Player var1, ShopOpenCause var2) {
      this.openShop(var1, this.getDefaultShopLayout(), var2, null);
   }

   default void openShop(Player var1) {
      this.openShop(var1, this.getDefaultShopLayout(), ShopOpenCause.PLUGIN, null);
   }

   boolean openUpgradeShop(Player var1);

   boolean openUpgradeShop(Player var1, Arena var2, Team var3, UpgradeShopOpenCause var4);

   Collection<SpecialItem> getSpecialItems();

   @Nullable
   SpecialItem getSpecialItem(String var1);

   @Nullable
   SpecialItem getSpecialItem(ItemStack var1);

   @Nullable
   SpecialItem registerSpecialItem(String var1, Plugin var2, String var3, ItemStack var4);

   SpecialItem registerSpecialItem(SpecialItemType var1, Plugin var2, String var3, ItemStack var4);

   boolean registerSpecialItem(SpecialItem var1);

   boolean unregisterSpecialItem(SpecialItem var1);

   void useSpecialItem(SpecialItem var1, Player var2, Arena var3, ItemStack var4);

   Collection<UpgradeTriggerHandler> getUpgradeTriggerHandlers();

   @Nullable
   UpgradeTriggerHandler getUpgradeTriggerHandler(String var1);

   Collection<Upgrade> getUpgrades();

   boolean registerUpgradeTriggerHandler(UpgradeTriggerHandler var1);

   boolean unregisterUpgradeTriggerHandler(UpgradeTriggerHandler var1);

   boolean isPlayerBlockMarkingSupported();

   ScoreboardHandler getDefaultScoreboardHandler();

   ScoreboardHandler getScoreboardHandler();

   void setScoreboardHandler(ScoreboardHandler var1);

   void rejoinPlayer(Player var1, @Nullable Consumer<Optional<RejoinPlayerIssue>> var2);

   boolean isProcessingRejoin(Player var1);

   boolean isCrossServerRejoining(UUID var1);

   default void sendToHub(Player var1) {
      this.sendToHub(var1, true);
   }

   @Nullable
   Location getHubLocation();

   void setHubLocation(@Nullable Location var1);

   void sendToHub(Player var1, boolean var2);

   @Nullable
   Location getHubPosition();

   @Nullable
   UUID getCompanionOwner(Entity var1);

   void setCompanionOwner(Entity var1, @Nullable UUID var2);

   default void setCompanionOwner(Entity var1, @Nullable OfflinePlayer var2) {
      this.setCompanionOwner(var1, var2 != null ? var2.getUniqueId() : null);
   }

   ArenaCloningManager getCloningManager();

   void drawBorder(XYZ var1, XYZ var2, Player var3);

   @Nullable
   PlayerDamageInfo getLastPlayerCausedDamage(Player var1);

   @Nullable
   Instant getLastTeleporterSpecialItemUse(Player var1);

   Collection<CustomMode> getCustomModes();

   @Nullable
   CustomMode getCustomMode(CustomModeType var1);

   @Nullable
   CustomMode getCustomMode(String var1);

   boolean registerCustomMode(CustomMode var1);

   boolean unregisterCustomMode(CustomMode var1);

   static GameAPI get() {
      return BedwarsAPILayer.INSTANCE.getGameAPI();
   }
}
