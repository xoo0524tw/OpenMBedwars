package de.marcely.bedwars.api.impl;

import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaBuilder;
import de.marcely.bedwars.api.arena.ArenaCloningManager;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.CustomMode;
import de.marcely.bedwars.api.arena.CustomModeType;
import de.marcely.bedwars.api.arena.PlayerDamageInfo;
import de.marcely.bedwars.api.arena.RejoinPlayerCause;
import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.game.lobby.LobbyItemHandler;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardHandler;
import de.marcely.bedwars.api.game.shop.BuyGroup;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopOpenCause;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayout;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutType;
import de.marcely.bedwars.api.game.shop.product.ItemShopProduct;
import de.marcely.bedwars.api.game.spawner.CustomDropTypeHandler;
import de.marcely.bedwars.api.game.spawner.DropType;
import de.marcely.bedwars.api.game.specialitem.SpecialItem;
import de.marcely.bedwars.api.game.specialitem.SpecialItemType;
import de.marcely.bedwars.api.game.spectator.SpectatorItem;
import de.marcely.bedwars.api.game.spectator.SpectatorItemHandler;
import de.marcely.bedwars.api.game.upgrade.Upgrade;
import de.marcely.bedwars.api.game.upgrade.UpgradeLevel;
import de.marcely.bedwars.api.game.upgrade.UpgradeShopOpenCause;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandler;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayout;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayoutType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.location.XYZ;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.stream.Collectors;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.arena.ImplArenaBuilder;
import de.marcely.bedwars.api.impl.shop.ImplShopPage;
import de.marcely.bedwars.arena.BaseData;
import de.marcely.bedwars.arena.Border;
import de.marcely.bedwars.arena.spectator.LobbyItem;
import de.marcely.bedwars.arena.spectator.Spectator;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.command.player.AchievementsCommand;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.CustomItemStack;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.shop.ShopConfig;
import de.marcely.bedwars.config.shop.ShopLayoutsPropertiesConfig;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.SpecialItemUse;
import de.marcely.bedwars.shop.AbstractItemShopProduct;
import de.marcely.bedwars.shop.Shop;
import de.marcely.bedwars.shop.upgrade.UpgradeShop;
import de.marcely.bedwars.specialitem.DefaultSpecialItem;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.api.impl.item.ImplCustomSpecialItem;

public final class ImplGameAPI implements GameAPI {
   private Runnable Fq;

   public ArenaBuilder createArena() {
      return new ImplArenaBuilder();
   }

   public Collection<Arena> getArenas() {
      return Service.arenasContainer.getAll().stream().map(var0 -> var0.getApiArena()).collect(Collectors.toList());
   }

   public Arena getArenaByName(String var1) {
      Validate.notNull(var1, "name");
      de.marcely.bedwars.arena.Arena var2 = Service.arenasContainer.resolveLocalArena(var1);
      return var2 != null ? var2.getApiArena() : null;
   }

   public Arena getArenaByExactName(String var1) {
      Validate.notNull(var1, "name");

      for (de.marcely.bedwars.arena.Arena var3 : Service.arenasContainer.getAll()) {
         if (var3.getName().equals(var1)) {
            return var3.getApiArena();
         }
      }

      return null;
   }

   public Arena getArenaByPlayer(Player var1) {
      Validate.notNull(var1, "player");
      de.marcely.bedwars.arena.Arena var2 = Service.arenasContainer.getArenaByPlayer(var1);
      return var2 != null ? var2.getApiArena() : null;
   }

   public Arena getArenaBySpectator(Player var1) {
      Validate.notNull(var1, "player");
      Spectator var2 = Service.spectatorsContainer.getSpectator(var1);
      return var2 != null ? var2.getArena() : null;
   }

   public Collection<Arena> getArenaByLocation(Location var1) {
      Validate.notNull(var1, "location");
      return Service.arenasContainer.getAll().stream().filter(var1x -> var1x.isInside(var1)).map(var0 -> var0.getApiArena()).collect(Collectors.toList());
   }

   public boolean isArenaNameValid(String var1) {
      Validate.notNull(var1, "name");
      return de.marcely.bedwars.arena.Arena.isValidName(var1);
   }

   public Collection<LobbyItem> getLobbyItems() {
      if (Registry.LOBBY_ITEMS_BY_SLOT.size() == 0) {
         return Collections.emptyList();
      }

      ArrayList var1 = new ArrayList();
      Registry.LOBBY_ITEMS_BY_SLOT.getValues().forEach(var1x -> var1.addAll(var1x));
      return var1;
   }

   @Nullable
   public Collection<LobbyItem> getLobbyItems(int var1) {
      Optional var2 = Registry.LOBBY_ITEMS_BY_SLOT.get(var1);
      return var2.isPresent() ? Collections.unmodifiableCollection((Collection<? extends LobbyItem>)var2.get()) : null;
   }

   @Nullable
   public de.marcely.bedwars.api.game.lobby.LobbyItem getVisibleLobbyItem(int var1, Player var2, Arena var3) {
      return this.getVisibleLobbyItemImpl(var1, var2, var3);
   }

   @Nullable
   public LobbyItem getVisibleLobbyItemImpl(int var1, Player var2, Arena var3) {
      Validate.notNull(var2, "player");
      Validate.notNull(var3, "arena");
      Optional var4 = Registry.LOBBY_ITEMS_BY_SLOT.get(var1);
      if (!var4.isPresent()) {
         return null;
      }

      for (LobbyItem var6 : (Collection<LobbyItem>)var4.get()) {
         if (var6.getHandler() == null || var6.getHandler().isVisible(var2, var3, var6)) {
            return var6;
         }
      }

      return null;
   }

   public Collection<LobbyItemHandler> getLobbyItemHandlers() {
      return Registry.LOBBY_ITEM_HANDLER.getValues().stream().map(var0 -> (LobbyItemHandler)var0.get()).collect(Collectors.toList());
   }

   @Nullable
   public LobbyItemHandler getLobbyItemHandler(String var1) {
      Validate.notNull(var1, "id");
      Optional var2 = Registry.LOBBY_ITEM_HANDLER.get(var1);
      return var2.isPresent() ? (LobbyItemHandler)((PluginEntry)var2.get()).get() : null;
   }

   public boolean registerLobbyItemHandler(LobbyItemHandler var1) {
      Validate.notNull(var1, "handler");
      if (Registry.LOBBY_ITEM_HANDLER.containsKey(var1.getId())) {
         return false;
      }

      if (!var1.getId().matches("^([a-zA-Z0-9\\@\\_\\-\\:])*$")) {
         throw new IllegalStateException("Id contains illegal characters");
      }

      Runnable var2 = () -> this.unregisterLobbyItemHandler(var1);
      Registry.LOBBY_ITEM_HANDLER.put(var1.getId(), new PluginEntry(var1.getPlugin(), var1, var2));

      for (Collection<LobbyItem> var4 : Registry.LOBBY_ITEMS_BY_SLOT.getValues()) {
         for (LobbyItem var6 : var4) {
            if (var6.getHandler() == null && var6.getHandlerId() != null && var6.getHandlerId().equalsIgnoreCase(var1.getId())) {
               var6.setHandler(var1);
            }
         }
      }

      Util.registerDisableHook(var1.getPlugin(), var2);
      return true;
   }

   public boolean unregisterLobbyItemHandler(LobbyItemHandler var1) {
      Validate.notNull(var1, "handler");
      Optional var2 = Registry.LOBBY_ITEM_HANDLER.get(var1.getId());
      if (var2.isPresent() && ((LobbyItemHandler)((PluginEntry)var2.get()).get()).equals(var1)) {
         Util.unregisterEntry((PluginEntry)var2.get());
         Registry.CUSTOM_DROP_TYPE_HANDLER.remove(var1.getId());
         return true;
      } else {
         return false;
      }
   }

   public boolean forceLobbyHotbarRefresh(Player var1) {
      Validate.notNull(var1, "player");
      de.marcely.bedwars.arena.Arena var2 = Service.arenasContainer.getArenaByPlayer(var1);
      return var2 != null && var2.getStatus() == ArenaStatus.LOBBY ? var2.getLobbyHotbarHandler().markDirty(var1) : false;
   }

   public Collection<DropType> getDropTypes() {
      return Collections.unmodifiableCollection(Registry.DROP_TYPE.getValues());
   }

   public boolean registerCustomSpawnerHandler(CustomDropTypeHandler var1) {
      Validate.notNull(var1, "handler");
      if (Registry.CUSTOM_DROP_TYPE_HANDLER.containsKey(var1.getId())) {
         return false;
      }

      if (!var1.getId().matches("^([a-zA-Z0-9\\@\\_\\-\\:])*$")) {
         throw new IllegalStateException("Id contains illegal characters");
      }

      Runnable var2 = () -> this.unregisterCustomSpawnerHandler(var1);
      Registry.CUSTOM_DROP_TYPE_HANDLER.put(var1.getId(), new PluginEntry(var1.getPlugin(), var1, var2));

      for (DropType var4 : Registry.DROP_TYPE.getValues()) {
         if (var4.getCustomHandler() == null && var4.getCustomHandlerId() != null && var4.getCustomHandlerId().equalsIgnoreCase(var1.getId())) {
            var4.setCustomHandler(var1);
         }
      }

      Util.registerDisableHook(var1.getPlugin(), var2);
      return true;
   }

   public boolean unregisterCustomSpawnerHandler(CustomDropTypeHandler var1) {
      Validate.notNull(var1, "handler");
      Optional var2 = Registry.CUSTOM_DROP_TYPE_HANDLER.get(var1.getId());
      if (var2.isPresent() && ((CustomDropTypeHandler)((PluginEntry)var2.get()).get()).equals(var1)) {
         Util.unregisterEntry((PluginEntry)var2.get());
         Registry.CUSTOM_DROP_TYPE_HANDLER.remove(var1.getId());
         return true;
      } else {
         return false;
      }
   }

   public Collection<CustomDropTypeHandler> getCustomSpawnerHandlers() {
      return Registry.CUSTOM_DROP_TYPE_HANDLER.getValues().stream().map(var0 -> (CustomDropTypeHandler)var0.get()).collect(Collectors.toList());
   }

   @Nullable
   public DropType getDropTypeByDrop(ItemStack var1) {
      Validate.notNull(var1, "is");
      return de.marcely.bedwars.arena.spawner.DropType.findByItemStack(var1);
   }

   @Nullable
   public DropType getDropTypeById(String var1) {
      Validate.notNull(var1, "id");
      return (DropType)Registry.DROP_TYPE.get(var1).orElse(null);
   }

   public Collection<Player> getSpectatingPlayers() {
      return Collections.unmodifiableCollection(Service.spectatorsContainer.getSpectatingPlayers());
   }

   public Collection<de.marcely.bedwars.api.game.spectator.Spectator> getSpectators() {
      return Collections.unmodifiableCollection(Service.spectatorsContainer.getAll());
   }

   public boolean isSpectator(Player var1) {
      Validate.notNull(var1, "player");
      return Service.spectatorsContainer.isSpectating(var1);
   }

   @Nullable
   public de.marcely.bedwars.api.game.spectator.Spectator getSpectatorByPlayer(Player var1) {
      Validate.notNull(var1, "player");
      return Service.spectatorsContainer.getSpectator(var1);
   }

   public Collection<SpectatorItemHandler> getSpectatorItemHandlers() {
      return Registry.SPECTATOR_ITEM_HANDLER.getValues().stream().map(var0 -> (SpectatorItemHandler)var0.get()).collect(Collectors.toList());
   }

   @Nullable
   public SpectatorItemHandler getSpectatorItemHandler(String var1) {
      Validate.notNull(var1, "id");
      Optional var2 = Registry.SPECTATOR_ITEM_HANDLER.get(var1);
      return var2.isPresent() ? (SpectatorItemHandler)((PluginEntry)var2.get()).get() : null;
   }

   @Nullable
   public SpectatorItem getSpectatorItem(int var1) {
      return (SpectatorItem)Registry.SPECTATOR_ITEM.get(var1).orElse(null);
   }

   public boolean registerSpectatorItemHandler(SpectatorItemHandler var1) {
      Validate.notNull(var1, "handler");
      if (Registry.SPECTATOR_ITEM_HANDLER.containsKey(var1.getId())) {
         return false;
      }

      if (!var1.getId().matches("^([a-zA-Z0-9\\@\\_\\-\\:])*$")) {
         throw new IllegalStateException("Id contains illegal characters");
      }

      Runnable var2 = () -> this.unregisterSpectatorItemHandler(var1);
      Registry.SPECTATOR_ITEM_HANDLER.put(var1.getId(), new PluginEntry(var1.getPlugin(), var1, var2));

      for (SpectatorItem var4 : Registry.SPECTATOR_ITEM.getValues()) {
         if (var4.getHandler() == null && var4.getHandlerId() != null && var4.getHandlerId().equalsIgnoreCase(var1.getId())) {
            var4.setHandler(var1);
         }
      }

      Util.registerDisableHook(var1.getPlugin(), var2);
      return true;
   }

   public boolean unregisterSpectatorItemHandler(SpectatorItemHandler var1) {
      Validate.notNull(var1, "handler");
      Optional var2 = Registry.SPECTATOR_ITEM_HANDLER.get(var1.getId());
      if (var2.isPresent() && ((PluginEntry)var2.get()).get() == var1) {
         Util.unregisterEntry((PluginEntry)var2.get());
         Registry.CUSTOM_DROP_TYPE_HANDLER.remove(var1.getId());
         return true;
      } else {
         return false;
      }
   }

   public Collection<ShopPage> getShopPages() {
      return Collections.unmodifiableCollection(Registry.SHOP_PAGE.getValues());
   }

   public Collection<ShopItem> getShopItems() {
      return Collections.unmodifiableCollection(Registry.SHOP_ITEM.getValues());
   }

   @Nullable
   public ShopItem getShopItemById(String var1) {
      Validate.notNull(var1, "id");
      return (ShopItem)Registry.SHOP_ITEM.get(var1).orElse(null);
   }

   @Nullable
   public ItemShopProduct getItemShopProduct(ItemStack var1) {
      Validate.notNull(var1, "itemStack");
      return AbstractItemShopProduct.fromItemMeta(var1.getItemMeta());
   }

   public Collection<BuyGroup> getBuyGroups() {
      return Collections.unmodifiableCollection(Registry.BUY_GROUP.getValues());
   }

   @Nullable
   public BuyGroup getBuyGroup(String var1) {
      Validate.notNull(var1, "name");
      return (BuyGroup)Registry.BUY_GROUP.get(var1).orElse(null);
   }

   public Collection<ShopLayout> getShopLayouts() {
      return Registry.SHOP_LAYOUT.getValues().stream().map(var0 -> (ShopLayout)var0.get()).collect(Collectors.toList());
   }

   @Nullable
   public ShopLayout getShopLayout(String var1) {
      Validate.notNull(var1, "layoutName");
      Optional var2 = Registry.SHOP_LAYOUT.get(var1);
      return var2.isPresent() ? (ShopLayout)((PluginEntry)var2.get()).get() : null;
   }

   public boolean registerShopLayout(ShopLayout var1) {
      Validate.notNull(var1, "layout");
      Validate.notNull(var1.getType(), "type of ShopLayout");
      Validate.notNull(var1.getName(), "name of ShopLayout");
      Validate.notNull(var1.getPlugin(), "plugin of ShopLayout");
      Validate.notNull(var1.getHandler(), "handler of ShopLayout");
      if (!var1.getName().matches("^([a-zA-Z0-9\\@\\_\\-\\:])*$")) {
         throw new IllegalStateException("Name contains illegal characters");
      }

      if (Registry.SHOP_LAYOUT.containsKey(var1.getName())) {
         return false;
      }

      Runnable var2 = () -> this.unregisterShopLayout(var1);
      Registry.SHOP_LAYOUT.put(var1.getName(), new PluginEntry(var1.getPlugin(), var1, var2));
      Util.registerDisableHook(var1.getPlugin(), var2);
      if (var1.getPlugin() != MBedwars.instance) {
         ShopLayoutsPropertiesConfig.loadShopLayoutProperties(var1);
      }

      return true;
   }

   public boolean unregisterShopLayout(ShopLayout var1) {
      Validate.notNull(var1, "layout");
      PluginEntry var2 = (PluginEntry)Registry.SHOP_LAYOUT.get(var1.getName()).orElse(null);
      if (var2 != null && var1 == var2.get()) {
         Util.unregisterEntry(var2);
         Registry.SHOP_LAYOUT.remove(var1.getName());
         return true;
      } else {
         return false;
      }
   }

   public ShopLayout getDefaultShopLayout() {
      Optional var1 = Registry.SHOP_LAYOUT.get(ShopConfig.layoutName);
      return var1.isPresent() ? (ShopLayout)((PluginEntry)var1.get()).get() : ShopLayoutType.NORMAL.getLayout();
   }

   public Collection<UpgradeShopLayout> getUpgradeShopLayouts() {
      return Registry.UPGRADE_SHOP_LAYOUT.getValues().stream().map(var0 -> (UpgradeShopLayout)var0.get()).collect(Collectors.toList());
   }

   @Nullable
   public UpgradeShopLayout getUpgradeShopLayout(String var1) {
      Validate.notNull(var1, "layoutName");
      Optional var2 = Registry.UPGRADE_SHOP_LAYOUT.get(var1);
      return var2.isPresent() ? (UpgradeShopLayout)((PluginEntry)var2.get()).get() : null;
   }

   public boolean registerUpgradeShopLayout(UpgradeShopLayout var1) {
      Validate.notNull(var1, "layout");
      Validate.notNull(var1.getType(), "type of UpgradeShopLayout");
      Validate.notNull(var1.getName(), "name of UpgradeShopLayout");
      Validate.notNull(var1.getPlugin(), "plugin of UpgradeShopLayout");
      Validate.notNull(var1.getHandler(), "handler of UpgradeShopLayout");
      if (!var1.getName().matches("^([a-zA-Z0-9\\@\\_\\-\\:])*$")) {
         throw new IllegalStateException("Name contains illegal characters");
      }

      if (Registry.UPGRADE_SHOP_LAYOUT.containsKey(var1.getName())) {
         return false;
      }

      Runnable var2 = () -> this.unregisterUpgradeShopLayout(var1);
      Registry.UPGRADE_SHOP_LAYOUT.put(var1.getName(), new PluginEntry(var1.getPlugin(), var1, var2));
      Util.registerDisableHook(var1.getPlugin(), var2);
      if (var1.getPlugin() != MBedwars.instance) {
         ShopLayoutsPropertiesConfig.loadUpgradeShopLayoutProperties(var1);
      }

      return true;
   }

   public boolean unregisterUpgradeShopLayout(UpgradeShopLayout var1) {
      Validate.notNull(var1, "layout");
      PluginEntry var2 = (PluginEntry)Registry.UPGRADE_SHOP_LAYOUT.get(var1.getName()).orElse(null);
      if (var2 != null && var1 == var2.get()) {
         Util.unregisterEntry(var2);
         Registry.UPGRADE_SHOP_LAYOUT.remove(var1.getName());
         return true;
      } else {
         return false;
      }
   }

   public UpgradeShopLayout getDefaultUpgradeShopLayout() {
      Optional var1 = Registry.UPGRADE_SHOP_LAYOUT.get(ShopConfig.layoutName);
      return var1.isPresent() ? (UpgradeShopLayout)((PluginEntry)var1.get()).get() : UpgradeShopLayoutType.NORMALV2.getLayout();
   }

   public void openAchievementsGUI(Player var1) {
      Sounds.LOBBY_ACHIEVEMENTS_OPEN.play(var1);
      AchievementsCommand.openAchievementsGUI(var1);
   }

   public void openShop(Player var1, ShopLayout var2, ShopOpenCause var3, @Nullable ShopPage var4) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "layout");
      Validate.notNull(var3, "cause");
      ImplShopPage var5 = var4 != null ? (ImplShopPage)var4 : null;
      Shop.open(var1, var2, var5, var3);
   }

   public Collection<SpecialItem> getSpecialItems() {
      return Registry.SPECIAL_ITEM.getValues().stream().map(var0 -> (SpecialItem)var0.get()).collect(Collectors.toList());
   }

   @Nullable
   public SpecialItem getSpecialItem(String var1) {
      Validate.notNull(var1, "id");
      Optional var2 = Registry.SPECIAL_ITEM.get(var1);
      return var2.isPresent() ? (SpecialItem)((PluginEntry)var2.get()).get() : null;
   }

   @Nullable
   public SpecialItem getSpecialItem(ItemStack var1) {
      Validate.notNull(var1, "itemStack");
      ItemMeta var2 = var1.getItemMeta();
      if (var2 == null) {
         return null;
      }

      CustomItemStack var3 = CustomItemStack.fromItemMeta(var2);
      if (var3 != CustomItemStack.SPECIAL_ITEM) {
         return null;
      }

      String var4 = Version.getHandler().getCustomTag(var2, "id").asString();
      Optional var5 = Registry.SPECIAL_ITEM.get(var4);
      return !var5.isPresent() ? null : (SpecialItem)((PluginEntry)var5.get()).get();
   }

   @Nullable
   public SpecialItem registerSpecialItem(String var1, Plugin var2, String var3, ItemStack var4) {
      Validate.notNull(var1, "id");
      Validate.notNull(var2, "plugin");
      Validate.notNull(var3, "name");
      Validate.notNull(var4, "item");
      ImplCustomSpecialItem var5 = new ImplCustomSpecialItem(SpecialItemType.PLUGIN, var1, var2, var3, var4.clone());
      return this.registerSpecialItem(var5) ? var5 : null;
   }

   public SpecialItem registerSpecialItem(SpecialItemType var1, Plugin var2, String var3, ItemStack var4) {
      Validate.notNull(var1, "id");
      Validate.notNull(var2, "plugin");
      Validate.notNull(var3, "name");
      Validate.notNull(var4, "item");
      ImplCustomSpecialItem var5 = new ImplCustomSpecialItem(var1, var1.getId(), var2, var3, var4.clone());
      return this.registerSpecialItem(var5) ? var5 : null;
   }

   public boolean registerSpecialItem(SpecialItem var1) {
      Validate.notNull(var1, "specialItem");
      Validate.notNull(var1.getId(), "id of SpecialItem");
      Validate.notNull(var1.getHandler(), "plugin of SpecialItem");
      Validate.notNull(var1.getName(), "name of SpecialItem");
      Validate.notNull(var1.getItemStack(), "item of SpecialItem");
      Validate.notNull(var1.getHandler(), "handler of SpecialItem");
      boolean var2 = var1.getType() != SpecialItemType.PLUGIN;
      if (!var1.getId().matches("^([a-zA-Z0-9\\@\\_\\-\\:])*$")) {
         throw new IllegalStateException("Id contains illegal characters");
      }

      if (var2 && !var1.getId().equals(var1.getType().getId())) {
         throw new IllegalStateException("For built-in types: The id must be the same as SpecialItemType#getId()");
      }

      if (var1.getPlugin() == MBedwars.instance && !(var1 instanceof DefaultSpecialItem)) {
         throw new IllegalStateException("Plugin must not be MBedwars");
      }

      if (!var2 && Registry.SPECIAL_ITEM.containsKey(var1.getId())) {
         return false;
      }

      Runnable var3;
      if (var1.getType() != SpecialItemType.PLUGIN) {
         Optional var4 = Registry.SPECIAL_ITEM.get(var1.getId());
         if (!var4.isPresent()) {
            if (!(var1 instanceof DefaultSpecialItem)) {
               throw new SecurityException("This is not a built-in special item");
            }

            var3 = () -> this.registerSpecialItem(var1);
         } else {
            var3 = ((PluginEntry)var4.get()).getUnregisterTask();
         }

         try {
            Field var5 = SpecialItemType.class.getDeclaredField("item");
            var5.setAccessible(true);
            var5.set(var1.getType(), var1);
         } catch (Exception var6) {
            var6.printStackTrace();
         }
      } else {
         var3 = () -> this.unregisterSpecialItem(var1);
      }

      Registry.SPECIAL_ITEM.put(var1.getId(), new PluginEntry(var1.getPlugin(), var1, var3));
      Util.registerDisableHook(var1.getPlugin(), var3);
      return true;
   }

   public boolean unregisterSpecialItem(SpecialItem var1) {
      Validate.notNull(var1, "specialItem");
      Validate.notNull(var1.getId(), "id of specialItem");
      Validate.isTrue(var1.getType() == SpecialItemType.PLUGIN || var1.getPlugin() != MBedwars.instance, "Can't unregister built-in types");
      PluginEntry var2 = (PluginEntry)Registry.SPECIAL_ITEM.get(var1.getId()).orElse(null);
      if (var2 != null && var1 == var2.get()) {
         Util.unregisterEntry(var2);
         Registry.SPECIAL_ITEM.remove(var1.getId());
         if (var1.getType() != SpecialItemType.PLUGIN) {
            var2.getUnregisterTask().run();
         }

         return true;
      } else {
         return false;
      }
   }

   public void useSpecialItem(SpecialItem var1, Player var2, Arena var3, ItemStack var4) {
      Validate.notNull(var1, "item");
      Validate.notNull(var2, "player");
      Validate.notNull(var3, "arena");
      Validate.notNull(var4, "is");
      Validate.isTrue(var1.isRegistered(), "The special item is not registered");
      Block var5 = BukkitUtil.getTargetBlock(var2);
      Pair var6 = var5 != null ? BukkitUtil.raycastBlockFace(var2, var5) : null;
      SpecialItemUse.use(var1, var2, (de.marcely.bedwars.arena.Arena)var3.getNative(), var5, var6 != null ? (BlockFace)var6.getKey() : null, var4, false);
   }

   public Collection<UpgradeTriggerHandler> getUpgradeTriggerHandlers() {
      return Registry.UPGRADE_TRIGGER_HANDLER.getValues().stream().map(var0 -> (UpgradeTriggerHandler)var0.get()).collect(Collectors.toList());
   }

   @Nullable
   public UpgradeTriggerHandler getUpgradeTriggerHandler(String var1) {
      Validate.notNull(var1, "id");
      Optional var2 = Registry.UPGRADE_TRIGGER_HANDLER.get(var1);
      return var2.isPresent() ? (UpgradeTriggerHandler)((PluginEntry)var2.get()).get() : null;
   }

   public Collection<Upgrade> getUpgrades() {
      return Collections.unmodifiableCollection(Registry.UPGRADE.getValues());
   }

   public boolean registerUpgradeTriggerHandler(UpgradeTriggerHandler var1) {
      Validate.notNull(var1, "UpgradeTriggerHandler");
      Validate.notNull(var1.getId(), "id of UpgradeTriggerHandler");
      Validate.notNull(var1.getPlugin(), "plugin of UpgradeTriggerHandler");
      Validate.notNull(var1.getType(), "type of UpgradeTriggerHandler");
      String var2 = var1.getId().toLowerCase();
      if (!var2.matches("^([a-zA-Z0-9\\@\\_\\-\\:])*$")) {
         throw new IllegalStateException("Id contains illegal characters");
      }

      if (Registry.UPGRADE_TRIGGER_HANDLER.containsKey(var2)) {
         return false;
      }

      Runnable var3 = () -> this.unregisterUpgradeTriggerHandler(var1);
      Registry.UPGRADE_TRIGGER_HANDLER.put(var2, new PluginEntry(var1.getPlugin(), var1, var3));
      Util.registerDisableHook(var1.getPlugin(), var3);

      for (Upgrade var5 : Registry.UPGRADE.getValues()) {
         for (UpgradeLevel var7 : var5.getLevels()) {
            if (var7.getTriggerHandlerId().equalsIgnoreCase(var2)) {
               var7.setTriggerHandler(var1);
            }
         }
      }

      return true;
   }

   public boolean unregisterUpgradeTriggerHandler(UpgradeTriggerHandler var1) {
      Validate.notNull(var1, "handler");
      Validate.notNull(var1.getId(), "The handler id");
      Optional var2 = Registry.UPGRADE_TRIGGER_HANDLER.get(var1.getId());
      if (var2.isPresent() && ((PluginEntry)var2.get()).get() == var1) {
         Util.unregisterEntry((PluginEntry)var2.get());
         Registry.UPGRADE_TRIGGER_HANDLER.remove(var1.getId());

         for (Upgrade var4 : Registry.UPGRADE.getValues()) {
            for (UpgradeLevel var6 : var4.getLevels()) {
               if (var6.getTriggerHandlerId().equalsIgnoreCase(var1.getId())) {
                  var6.setTriggerHandlerId(var1.getId());
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean isPlayerBlockMarkingSupported() {
      return ConfigValue.destroyblock_builtbyplayers || ConfigValue.explosion_canbreakblocks && ConfigValue.explosion_canbreakblocks_breakby_player;
   }

   public boolean openUpgradeShop(Player var1) {
      Validate.notNull(var1, "player");
      PlayerRecord var2 = Service.arenasContainer.getPlayerRecord(var1);
      if (var2 != null && var2.getArena().getStatus() == ArenaStatus.RUNNING) {
         UpgradeShop.open(var1, var2.getArena(), var2.getTeam(), UpgradeShopOpenCause.PLUGIN);
         return true;
      } else {
         return false;
      }
   }

   public boolean openUpgradeShop(Player var1, Arena var2, Team var3, UpgradeShopOpenCause var4) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "arena");
      Validate.notNull(var3, "team");
      Validate.notNull(var4, "cause");
      if (var2.getStatus() != ArenaStatus.RUNNING) {
         return false;
      }

      UpgradeShop.open(var1, (de.marcely.bedwars.arena.Arena)var2.getNative(), var3, var4);
      return true;
   }

   public ScoreboardHandler getDefaultScoreboardHandler() {
      return Service.defaultScoreboardHandler;
   }

   public ScoreboardHandler getScoreboardHandler() {
      return Service.scoreboardHandler;
   }

   public void setScoreboardHandler(ScoreboardHandler var1) {
      Validate.notNull(var1, "handler");
      if (!Service.scoreboardHandler.isDefault()) {
         ((Collection)Registry.PLUGIN_DISABLE_HOOKS.get(Service.scoreboardHandler.getPlugin()).get()).remove(this.Fq);
      }

      if (!var1.isDefault()) {
         this.Fq = () -> this.setScoreboardHandler(this.getDefaultScoreboardHandler());
         Util.registerDisableHook(var1.getPlugin(), this.Fq);
      }

      Service.scoreboardHandler = var1;
   }

   public void rejoinPlayer(Player var1, @Nullable Consumer<Optional<RejoinPlayerIssue>> var2) {
      Validate.notNull(var1, "player");
      if (var2 == null) {
         var2 = var0 -> {};
      }

      Service.rejoinManager.rejoinPlayer(var1, RejoinPlayerCause.PLUGIN, var2);
   }

   public boolean isProcessingRejoin(Player var1) {
      Validate.notNull(var1, "player");
      return Service.rejoinManager.isRejoining(var1);
   }

   public boolean isCrossServerRejoining(UUID var1) {
      Validate.notNull(var1, "playerUUID");
      return Service.rejoinManager.hasPendingRemoteRejoin(var1);
   }

   @Nullable
   public Location getHubLocation() {
      Location var1 = BaseData.HUB_LOCATION.getIfLoaded();
      return var1 != null ? var1.clone() : null;
   }

   public void setHubLocation(@Nullable Location var1) {
      if (var1 != null) {
         var1 = var1.clone();
      }

      BaseData.HUB_LOCATION.set(var1);
   }

   public void sendToHub(Player var1, boolean var2) {
      Validate.notNull(var1, "player");
      Service.teleportationProcessor.teleportToHub(var1, var2);
   }

   @Nullable
   public Location getHubPosition() {
      return BaseData.HUB_LOCATION.getIfLoaded();
   }

   @Nullable
   public UUID getCompanionOwner(Entity var1) {
      Validate.notNull(var1, "entity");
      return Util.getCompanionOwner(var1);
   }

   public void setCompanionOwner(Entity var1, @Nullable UUID var2) {
      Validate.notNull(var1, "entity");
      Util.setCompanionOwner(var1, var2);
   }

   public ArenaCloningManager getCloningManager() {
      return Service.arenaCloningManager;
   }

   public void drawBorder(XYZ var1, XYZ var2, Player var3) {
      Validate.notNull(var1, "min");
      Validate.notNull(var2, "max");
      Validate.notNull(var3, "player");
      Border.renderForPlayer(var3, var1, var2);
   }

   @Nullable
   public PlayerDamageInfo getLastPlayerCausedDamage(Player var1) {
      Validate.notNull(var1, "damaged");
      PlayerDamageInfo var2 = (PlayerDamageInfo)Service.weakMetadataStore.get(var1, Key.LAST_DAMAGE);
      return var2 != null && !var2.isOutdated() ? var2 : null;
   }

   @Nullable
   public Instant getLastTeleporterSpecialItemUse(Player var1) {
      Validate.notNull(var1, "player");
      return (Instant)Service.weakMetadataStore.get(var1, Key.SPECIALITEM_TELEPORTER_COUNTDOWN_START_TIME);
   }

   public Collection<CustomMode> getCustomModes() {
      return Collections.unmodifiableCollection(Registry.CUSTOM_MODE.getKeys());
   }

   @Nullable
   public CustomMode getCustomMode(CustomModeType var1) {
      Validate.notNull(var1, "type");
      Validate.isTrue(var1 != CustomModeType.UNCATEGORIZED, "type must not be UNCATEGORIZED");
      return Registry.CUSTOM_MODE.getKeys().stream().filter(var1x -> var1x.getType() == var1).findFirst().orElse(null);
   }

   @Nullable
   public CustomMode getCustomMode(String var1) {
      Validate.notNull(var1, "name");
      return Registry.CUSTOM_MODE.getKeys().stream().filter(var1x -> var1x.getName().equals(var1)).findFirst().orElse(null);
   }

   public boolean registerCustomMode(CustomMode var1) {
      Validate.notNull(var1, "mode");
      Validate.notNull(var1.getType(), "mode#getType");
      if (var1.getName().isEmpty()) {
         throw new IllegalStateException("mode name is empty");
      }

      if (!var1.getName().matches("^([a-z0-9\\_])*$")) {
         throw new IllegalStateException("mode name contains illegal characters (only a-z, 0-9 and _ are allowed)");
      }

      if (var1.getPlugin() == MBedwars.instance) {
         throw new IllegalStateException("mode plugin must not be MBedwars");
      }

      if (var1.getType() != CustomModeType.UNCATEGORIZED && this.getCustomMode(var1.getType()) != null) {
         return false;
      }

      if (this.getCustomMode(var1.getName()) != null) {
         return false;
      }

      Runnable var2 = () -> this.unregisterCustomMode(var1);
      Registry.CUSTOM_MODE.put(var1, var2);
      Util.registerDisableHook(var1.getPlugin(), var2);

      try {
         var1.onRegister();
      } catch (Throwable var4) {
         MBedwars.instance.getLogger().log(Level.SEVERE, "Could not call CustomMode#onRegister for " + var1.getPlugin().getDescription().getFullName(), var4);
      }

      return true;
   }

   public boolean unregisterCustomMode(CustomMode var1) {
      Validate.notNull(var1, "mode");
      if (!var1.isRegistered()) {
         return false;
      }

      Optional var2 = Registry.CUSTOM_MODE.remove(var1);
      if (!var2.isPresent()) {
         return false;
      }

      Util.unregisterDisableHook(var1.getPlugin(), (Runnable)var2.get());

      try {
         var1.onUnregister();
      } catch (Throwable var5) {
         MBedwars.instance.getLogger().log(Level.SEVERE, "Could not call CustomMode#onUnregister for " + var1.getPlugin().getDescription().getFullName(), var5);
      }

      for (Arena var4 : var1.getArenas()) {
         ((de.marcely.bedwars.arena.Arena)var4.getNative()).setCustomMode((CustomMode)null);
      }

      return true;
   }
}
