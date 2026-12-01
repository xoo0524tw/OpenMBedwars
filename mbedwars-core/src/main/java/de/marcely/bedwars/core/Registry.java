package de.marcely.bedwars.core;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.RemovalCause;
import com.google.common.cache.RemovalNotification;
import de.marcely.bedwars.api.BedwarsAddon;
import de.marcely.bedwars.api.arena.CustomMode;
import de.marcely.bedwars.api.arena.picker.ArenaSelector;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariable;
import de.marcely.bedwars.api.game.lobby.LobbyItemHandler;
import de.marcely.bedwars.api.game.shop.layout.ShopLayout;
import de.marcely.bedwars.api.game.spawner.CustomDropTypeHandler;
import de.marcely.bedwars.api.game.specialitem.SpecialItem;
import de.marcely.bedwars.api.game.spectator.SpectatorItemHandler;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandler;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayout;
import de.marcely.bedwars.api.hook.CloudSystemHook;
import de.marcely.bedwars.api.hook.NicknamingHook;
import de.marcely.bedwars.api.hook.PartiesHook;
import de.marcely.bedwars.api.message.DefaultMessageMappings;
import de.marcely.bedwars.api.player.PlayerAchievement;
import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;
import lombok.Generated;
import org.bukkit.Material;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.shop.ImplBuyGroup;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;
import de.marcely.bedwars.api.impl.shop.ImplShopPage;
import de.marcely.bedwars.api.impl.shop.upgrade.ImplUpgrade;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.arena.spectator.LobbyItem;
import de.marcely.bedwars.arena.stats.PlayerAchievements;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.gui.arenas.ArenasGUILayout;
import de.marcely.bedwars.gui.item.SpectatorItem;
import de.marcely.bedwars.shop.AbstractShopProduct;
import de.marcely.bedwars.storage.player.AbstractPlayerData;
import de.marcely.bedwars.util.Util;

public abstract class Registry<TKey, TValue> {
   public static final Registry<String, PlayerAchievement> PLAYER_ACHIEVEMENT = new Registry.CaseInsensitiveRegistry<>(true);
   public static final Registry<String, PlayerStatSet> PLAYER_STAT_SET = new Registry.CaseInsensitiveRegistry<>(true);
   public static final Registry<UUID, PlayerAchievements> PLAYER_ACHIEVEMENTS_CACHE = new Registry.ExpiringUUIDRegistry<>(AbstractPlayerData::save);
   public static final Registry<UUID, PlayerProperties> PLAYER_PROPERTIES_CACHE = new Registry.ExpiringUUIDRegistry<>(AbstractPlayerData::save);
   public static final Registry<UUID, PlayerStats> PLAYER_STATS_CACHE = new Registry.ExpiringUUIDRegistry<>(AbstractPlayerData::save);
   public static final Registry<String, ImplShopPage> SHOP_PAGE = new Registry.MapRegistry<>(true);
   public static final Registry<String, ImplShopItem> SHOP_ITEM = new Registry.MapRegistry<>(false);
   public static final Registry<UUID, AbstractShopProduct> SHOP_PRODUCT_BY_UUID = new Registry.MapRegistry<>(false);
   public static final Registry<Material, Collection<AbstractShopProduct>> SHOP_PRODUCTS_BY_MATERIAL = new Registry.MapRegistry<>(false);
   public static final Registry<String, ImplBuyGroup> BUY_GROUP = new Registry.CaseInsensitiveRegistry<>(false);
   public static final Registry<String, Registry.PluginEntry<ShopLayout>> SHOP_LAYOUT = new Registry.CaseInsensitiveRegistry<>(true);
   public static final Registry<String, ImplUpgrade> UPGRADE = new Registry.CaseInsensitiveRegistry<>(true);
   public static final Registry<String, Registry.PluginEntry<UpgradeTriggerHandler>> UPGRADE_TRIGGER_HANDLER = new Registry.CaseInsensitiveRegistry<>(false);
   public static final Registry<String, Registry.PluginEntry<UpgradeShopLayout>> UPGRADE_SHOP_LAYOUT = new Registry.CaseInsensitiveRegistry<>(true);
   public static final Registry<String, DropType> DROP_TYPE = new Registry.CaseInsensitiveRegistry<>(true);
   public static final Registry<String, Registry.PluginEntry<CustomDropTypeHandler>> CUSTOM_DROP_TYPE_HANDLER = new Registry.CaseInsensitiveRegistry<>(false);
   public static final Registry<Integer, SpectatorItem> SPECTATOR_ITEM = new Registry.MapRegistry<>(false);
   public static final Registry<String, Registry.PluginEntry<SpectatorItemHandler>> SPECTATOR_ITEM_HANDLER = new Registry.CaseInsensitiveRegistry<>(false);
   public static final Registry<Integer, Collection<LobbyItem>> LOBBY_ITEMS_BY_SLOT = new Registry.MapRegistry<>(false);
   public static final Registry<String, Registry.PluginEntry<LobbyItemHandler>> LOBBY_ITEM_HANDLER = new Registry.CaseInsensitiveRegistry<>(false);
   public static final Registry<String, Registry.PluginEntry<ArenaSelector>> ARENA_SELECTOR = new Registry.CaseInsensitiveRegistry<>(false);
   public static final Registry<String, Registry.PluginEntry<ArenaConditionVariable<?>>> ARENA_CONDITION_VARIABLE = new Registry.CaseInsensitiveRegistry<>(false);
   public static final Registry<PartiesHook, Runnable> PARTIES_HOOK = new Registry.MapRegistry<>(false);
   public static final Registry<NicknamingHook, Runnable> NICKNAMING_HOOK = new Registry.MapRegistry<>(false);
   public static final Registry<CloudSystemHook, Runnable> CLOUD_SYSTEM_HOOK = new Registry.MapRegistry<>(false);
   public static final Registry<String, Registry.PluginEntry<SpecialItem>> SPECIAL_ITEM = new Registry.CaseInsensitiveRegistry<>(false);
   public static final Registry<String, ImplWorldStorage> WORLD_STORAGE = new Registry.MapRegistry<>(false);
   public static final Registry<String, ArenasGUILayout> ARENAS_GUI_LAYOUT = new Registry.CaseInsensitiveRegistry<>(false);
   public static final Registry<String, BedwarsAddon> BEDWARS_ADDON = new Registry.CaseInsensitiveRegistry<>(false);
   public static final Registry<Plugin, Collection<Runnable>> PLUGIN_DISABLE_HOOKS = new Registry.MapRegistry<>(false);
   public static final Registry<DefaultMessageMappings, Runnable> DEFAULT_MESSAGE_MAPPINGS = new Registry.MapRegistry<>(false);
   public static final Registry<CustomMode, Runnable> CUSTOM_MODE = new Registry.MapRegistry<>(false);

   public abstract Optional<TValue> get(TKey var1);

   public abstract void put(TKey var1, TValue var2);

   public abstract Optional<TValue> putIfAbsent(TKey var1, TValue var2);

   public abstract Optional<TValue> replace(TKey var1, TValue var2);

   public abstract void compute(TKey var1, Function<? super TValue, ? extends TValue> var2);

   public abstract boolean containsEntry(TKey var1, TValue var2);

   public abstract boolean containsKey(TKey var1);

   public abstract boolean containsValue(TValue var1);

   public abstract Optional<TValue> remove(TKey var1);

   public abstract boolean remove(TKey var1, TValue var2);

   public abstract Set<TKey> getKeys();

   public abstract Collection<TValue> getValues();

   public abstract int size();

   public abstract boolean isEmpty();

   protected abstract void clearAll();

   public void clear() {
      Iterator var1 = this.getValues().iterator();
      if (var1.hasNext()) {
         Object var2 = var1.next();
         if (!(var2 instanceof Registry.PluginEntry)) {
            this.clearAll();
            return;
         }

         Registry.PluginEntry var3 = (Registry.PluginEntry)var2;
         if (var3.plugin == MBedwars.instance) {
            var1.remove();
            Util.unregisterEntry(var3);
         }
      }

      while (var1.hasNext()) {
         Registry.PluginEntry var4 = (Registry.PluginEntry)var1.next();
         if (var4.plugin == MBedwars.instance) {
            var1.remove();
            Util.unregisterEntry(var4);
         }
      }
   }

   public static class MapRegistry<TKey, TValue> extends Registry<TKey, TValue> {
      private final Map<TKey, TValue> entries = new ConcurrentHashMap<>();
      private final Collection<TValue> valuesCache;
      private final boolean orderedValues;

      public MapRegistry(boolean var1) {
         this.valuesCache = var1 ? new CopyOnWriteArrayList<>() : this.entries.values();
         this.orderedValues = var1;
      }

      @Override
      public Optional<TValue> get(TKey var1) {
         return Optional.ofNullable(this.entries.get(var1));
      }

      @Override
      public void put(TKey var1, TValue var2) {
         Object var3 = this.entries.put((TKey)var1, (TValue)var2);
         this.updateValuesCache((TValue)var3, (TValue)var2);
      }

      @Override
      public Optional<TValue> putIfAbsent(TKey var1, TValue var2) {
         Object var3 = this.entries.putIfAbsent((TKey)var1, (TValue)var2);
         if (var3 == null) {
            this.updateValuesCache(null, (TValue)var2);
         }

         return Optional.ofNullable((TValue)var3);
      }

      @Override
      public Optional<TValue> replace(TKey var1, TValue var2) {
         Object var3 = this.entries.replace((TKey)var1, (TValue)var2);
         if (var3 != null) {
            this.updateValuesCache((TValue)var3, (TValue)var2);
         }

         return Optional.ofNullable((TValue)var3);
      }

      @Override
      public void compute(TKey var1, Function<? super TValue, ? extends TValue> var2) {
         this.entries.compute((TKey)var1, (var2x, var3) -> {
            Object var4 = var2.apply(var3);
            if (var4 != var3) {
               this.updateValuesCache((TValue)var3, (TValue)var4);
            }

            return (TValue)var4;
         });
      }

      @Override
      public boolean containsEntry(TKey var1, TValue var2) {
         Object var3 = this.entries.get(var1);
         return var3 != null && var3.equals(var2);
      }

      @Override
      public boolean containsKey(TKey var1) {
         return this.entries.containsKey(var1);
      }

      @Override
      public boolean containsValue(TValue var1) {
         return this.entries.containsValue(var1);
      }

      @Override
      public Optional<TValue> remove(TKey var1) {
         Object var2 = this.entries.remove(var1);
         if (var2 != null) {
            this.updateValuesCache((TValue)var2, null);
         }

         return Optional.ofNullable((TValue)var2);
      }

      @Override
      public boolean remove(TKey var1, TValue var2) {
         if (this.entries.remove(var1, var2)) {
            this.updateValuesCache((TValue)var2, null);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public Set<TKey> getKeys() {
         return this.entries.keySet();
      }

      @Override
      public int size() {
         return this.entries.size();
      }

      @Override
      public boolean isEmpty() {
         return this.entries.isEmpty();
      }

      @Override
      protected void clearAll() {
         this.entries.clear();
         this.valuesCache.clear();
      }

      private void updateValuesCache(@Nullable TValue var1, @Nullable TValue var2) {
         if (this.orderedValues) {
            if (var1 != null && var2 != null) {
               List var3 = (List)this.valuesCache;
               var3.set(var3.indexOf(var1), var2);
            } else {
               if (var1 != null) {
                  this.valuesCache.remove(var1);
               } else if (var2 != null) {
                  this.valuesCache.add((TValue)var2);
               }
            }
         }
      }

      @Generated
      @Override
      public Collection<TValue> getValues() {
         return this.valuesCache;
      }
   }

   public static class CaseInsensitiveRegistry<T> extends Registry.MapRegistry<String, T> {
      public CaseInsensitiveRegistry(boolean var1) {
         super(var1);
      }

      @Override
      public Optional<T> get(String var1) {
         return super.get(var1.toLowerCase());
      }

      @Override
      public void put(String var1, T var2) {
         super.put(var1.toLowerCase(), var2);
      }

      @Override
      public Optional<T> putIfAbsent(String var1, T var2) {
         return (Optional<T>)super.putIfAbsent(var1.toLowerCase(), var2);
      }

      @Override
      public Optional<T> replace(String var1, T var2) {
         return (Optional<T>)super.replace(var1.toLowerCase(), var2);
      }

      @Override
      public boolean containsEntry(String var1, T var2) {
         return super.containsEntry(var1.toLowerCase(), var2);
      }

      @Override
      public boolean containsKey(String var1) {
         return super.containsKey(var1.toLowerCase());
      }

      @Override
      public Optional<T> remove(String var1) {
         return super.remove(var1.toLowerCase());
      }

      @Override
      public boolean remove(String var1, T var2) {
         return super.remove(var1.toLowerCase(), var2);
      }
   }

   public static class ExpiringUUIDRegistry<T> extends Registry<UUID, T> {
      private final Cache<UUID, T> cache = CacheBuilder.newBuilder().expireAfterAccess(11L, TimeUnit.MINUTES).<UUID, T>removalListener(this::onEntryRemoved).build();
      private final Consumer<T> evictionListener;

      public ExpiringUUIDRegistry(Consumer<T> var1) {
         this.evictionListener = var1;
      }

      public Optional<T> get(UUID var1) {
         return Optional.ofNullable((T)this.cache.getIfPresent(var1));
      }

      public void put(UUID var1, T var2) {
         this.cache.put(var1, var2);
      }

      public Optional<T> putIfAbsent(UUID var1, T var2) {
         return Optional.ofNullable((T)this.cache.asMap().putIfAbsent(var1, var2));
      }

      public Optional<T> replace(UUID var1, T var2) {
         return Optional.ofNullable((T)this.cache.asMap().replace(var1, var2));
      }

      public void compute(UUID var1, Function<? super T, ? extends T> var2) {
         this.cache.asMap().compute(var1, (var1x, var2x) -> var2.apply(var2x));
      }

      public boolean containsEntry(UUID var1, T var2) {
         Object var3 = this.cache.getIfPresent(var1);
         return var3 != null && var3.equals(var2);
      }

      @Override
      public boolean containsKey(UUID var1) {
         return this.cache.asMap().containsKey(var1);
      }

      @Override
      public boolean containsValue(T var1) {
         return this.cache.asMap().containsValue(var1);
      }

      @Override
      public Optional<T> remove(UUID var1) {
         return Optional.ofNullable((T)this.cache.asMap().remove(var1));
      }

      public boolean remove(UUID var1, T var2) {
         return this.cache.asMap().remove(var1, var2);
      }

      @Override
      public Set<UUID> getKeys() {
         return this.cache.asMap().keySet();
      }

      @Override
      public Collection<T> getValues() {
         return this.cache.asMap().values();
      }

      @Override
      public int size() {
         return (int)this.cache.size();
      }

      @Override
      public boolean isEmpty() {
         return this.cache.size() == 0L;
      }

      @Override
      protected void clearAll() {
         this.cache.asMap().clear();
      }

      private void onEntryRemoved(RemovalNotification<UUID, T> var1) {
         if (var1.getCause() == RemovalCause.EXPIRED || var1.getCause() == RemovalCause.SIZE || var1.getCause() == RemovalCause.COLLECTED) {
            this.evictionListener.accept((T)var1.getValue());
         }
      }
   }

   public static class PluginEntry<T> {
      private final Plugin plugin;
      private final T value;
      private final Runnable unregisterTask;

      public T get() {
         return this.value;
      }

      @Generated
      public PluginEntry(Plugin var1, T var2, Runnable var3) {
         this.plugin = var1;
         this.value = (T)var2;
         this.unregisterTask = var3;
      }

      @Generated
      public Plugin getPlugin() {
         return this.plugin;
      }

      @Generated
      public Runnable getUnregisterTask() {
         return this.unregisterTask;
      }
   }
}
