package de.marcely.bedwars.util.collection;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public final class WeakMetadataStore {
   private final Map<Object, Map<WeakMetadataStore.Key, Object>> store = Collections.synchronizedMap(new WeakHashMap<>());

   public void set(Object var1, WeakMetadataStore.Key var2, Object var3) {
      Map var4 = this.store.computeIfAbsent(var1, var0 -> createEntryMap());
      var4.put(var2, var3);
   }

   @Nullable
   public <T> T get(Object var1, WeakMetadataStore.Key var2) {
      Map var3 = this.store.get(var1);
      return (T)(var3 == null ? null : var3.get(var2));
   }

   public <T> T getOrDefault(Object var1, WeakMetadataStore.Key var2, T var3) {
      Object var4 = this.get(var1, var2);
      return (T)(var4 != null ? var4 : var3);
   }

   @Nullable
   public <T> T remove(Object var1, WeakMetadataStore.Key var2) {
      synchronized (this.store) {
         Map var4 = this.store.get(var1);
         if (var4 == null) {
            return null;
         }

         Object var5 = var4.remove(var2);
         if (var5 == null) {
            return null;
         }

         if (var4.isEmpty()) {
            this.store.remove(var1);
         }

         return (T)var5;
      }
   }

   @Nullable
   public Map<WeakMetadataStore.Key, Object> removeAll(Object var1) {
      return this.store.remove(var1);
   }

   public boolean contains(Object var1, WeakMetadataStore.Key var2) {
      Map var3 = this.store.get(var1);
      return var3 == null ? false : var3.containsKey(var2);
   }

   public <T> T computeIfAbsent(Object var1, WeakMetadataStore.Key var2, Supplier<T> var3) {
      Map<WeakMetadataStore.Key, Object> var4;
      synchronized (this.store) {
         var4 = this.store.get(var1);
         if (var4 == null) {
            var4 = createEntryMap();
            Object var6 = var3.get();
            var4.put(var2, var6);
            this.store.put(var1, var4);
            return (T)var6;
         }
      }

      return (T)var4.computeIfAbsent(var2, var1x -> var3.get());
   }

   public <T> Collection<T> getKeysWithEntry(WeakMetadataStore.Key var1) {
      synchronized (this.store) {
         return this.store.entrySet().stream().filter(var1x -> var1x.getValue().containsKey(var1)).map(var0 -> (T)var0.getKey()).collect(Collectors.toList());
      }
   }

   public <T> Collection<T> getValuesWithEntry(WeakMetadataStore.Key var1) {
      synchronized (this.store) {
         return this.store.values().stream().filter(var1x -> var1x.containsKey(var1)).map(var1x -> (T)var1x.get(var1)).collect(Collectors.toList());
      }
   }

   public boolean hasMarker(Object var1, WeakMetadataStore.Marker var2) {
      Set var3 = this.get(var1, WeakMetadataStore.Key.MARKERS);
      return var3 != null && var3.contains(var2);
   }

   public boolean addMarker(Object var1, WeakMetadataStore.Marker var2) {
      Set var3 = this.computeIfAbsent(var1, WeakMetadataStore.Key.MARKERS, () -> EnumSet.noneOf(WeakMetadataStore.Marker.class));
      return var3.add(var2);
   }

   public boolean removeMarker(Object var1, WeakMetadataStore.Marker var2) {
      Set var3 = this.get(var1, WeakMetadataStore.Key.MARKERS);
      if (var3 == null) {
         return false;
      }

      if (!var3.remove(var2)) {
         return false;
      }

      if (var3.isEmpty()) {
         this.remove(var1, WeakMetadataStore.Key.MARKERS);
      }

      return true;
   }

   public <T> Collection<T> getKeysWithMarker(WeakMetadataStore.Marker var1) {
      return this.store.entrySet().stream().filter(var1x -> {
         Set var2 = (Set)var1x.getValue().get(WeakMetadataStore.Key.MARKERS);
         return var2 != null && var2.contains(var1);
      }).map(var0 -> (T)var0.getKey()).collect(Collectors.toList());
   }

   private static Map<WeakMetadataStore.Key, Object> createEntryMap() {
      return new EnumMap<>(WeakMetadataStore.Key.class);
   }

   public enum Marker {
      REMOVE_DEATH_DROPS,
      PLAYER_PLACED,
      OPEN_ARENAS_GUI,
      OPEN_UPGRADE_SHOP,
      SPECIALITEM_TNTSHEEP,
      HOOK_SCOREBOARD_ENABLED,
      TEAM_ENCHANTS_APPLIED;
   }

   public enum Key {
      MARKERS,
      LOGIN_TIME,
      NETTY_INJECTION,
      PACKET_HOLOGRAMS_STATE,
      SHORT_ANTI_SPAM_TIME,
      ASYNC_TELEPORT,
      HUB_TELEPORT,
      AWAITING_RESPAWN_PASSTHROUGH,
      LAST_RESPAWN_TIME,
      SPECIALITEM_TRACKER_LAST_USE,
      SPECIALITEM_TELEPORTER_COUNTDOWN_START_TIME,
      SPECIALITEM_MINISHOP,
      TRAP_TRIGGER_COOLDOWN,
      OPEN_GUI,
      OPEN_CUSTOM_CHEST,
      LAST_DAMAGE,
      COMPANION_OWNER,
      SETUP_TOOL_SESSION,
      REGION_EDIT_SELECTION;
   }
}
