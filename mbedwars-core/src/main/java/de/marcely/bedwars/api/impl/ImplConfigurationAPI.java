package de.marcely.bedwars.api.impl;

import com.google.common.collect.ImmutableMap;
import de.marcely.bedwars.config.ConfigTypes.f;
import de.marcely.bedwars.api.configuration.ConfigFile;
import de.marcely.bedwars.api.configuration.ConfigurationAPI;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Bukkit;
import de.marcely.bedwars.config.game.AchievementsConfig;
import de.marcely.bedwars.config.Config;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.game.HologramLinesConfig;
import de.marcely.bedwars.config.game.LobbyHotbarConfig;
import de.marcely.bedwars.config.shop.ShopConfig;
import de.marcely.bedwars.config.shop.ShopLayoutsPropertiesConfig;
import de.marcely.bedwars.config.game.SoundsConfig;
import de.marcely.bedwars.config.game.SpawnerConfig;
import de.marcely.bedwars.config.game.SpectatorHotbarConfig;
import de.marcely.bedwars.config.game.TeamsConfig;
import de.marcely.bedwars.config.shop.UpgradeShopConfig;

public final class ImplConfigurationAPI implements ConfigurationAPI {
   private final AtomicReference<Object> Em = new AtomicReference<>();

   public Collection<String> getAllNames() {
      return this.getConfigFieldMap()
         .entrySet()
         .stream()
         .filter(var0 -> var0.getKey().equals(normalizeName(var0.getValue().getName())))
         .map(var0 -> var0.getValue().getName())
         .collect(Collectors.toList());
   }

   @Nullable
   public List<String> getDescription(String var1) {
      Validate.notNull(var1, "name");
      Field var2 = this.getConfigField(var1);
      f var3 = var2.getAnnotation(f.class);
      String[] var4 = var3.bG();
      return var4 != null ? Collections.unmodifiableList(Arrays.asList(var4)) : null;
   }

   public Object getValue(String var1) {
      Validate.notNull(var1, "name");
      Field var2 = this.getConfigField(var1);

      try {
         return var2.get(null);
      } catch (IllegalAccessException var4) {
         throw new RuntimeException("Failed to access config field!");
      }
   }

   public void setValue(String var1, Object var2) {
      Validate.notNull(var1, "name");
      Validate.notNull(var2, "value");
      Field var3 = this.getConfigField(var1);

      try {
         var3.set(null, var2);
      } catch (IllegalAccessException var5) {
         throw new RuntimeException("Failed to access config field!");
      }
   }

   public Class<?> getValueType(String var1) {
      Validate.notNull(var1, "name");
      Field var2 = this.getConfigField(var1);
      return var2.getType();
   }

   public void saveNow(ConfigFile var1) {
      Validate.notNull(var1, "file");
      if (!Bukkit.isPrimaryThread()) {
         throw new IllegalStateException("MBedwars cannot save configs off the primary thread!");
      }

      switch (var1) {
         case MAIN:
            Config.save();
            return;
         case SHOP:
            ShopConfig.save();
            return;
         case UPGRADE_SHOP:
            UpgradeShopConfig.save();
            return;
         case SPAWNERS:
            SpawnerConfig.save();
            return;
         case SOUNDS:
            SoundsConfig.save();
            return;
         case SPECTATOR_HOTBAR:
            SpectatorHotbarConfig.save();
            return;
         case TEAMS:
            TeamsConfig.save();
            return;
         case HOLOGRAM_LINES:
            HologramLinesConfig.save();
         case LOBBY_HOTBAR:
            LobbyHotbarConfig.save();
            return;
         case SHOP_LAYOUTS_PROPERTIES:
            ShopLayoutsPropertiesConfig.save();
            return;
         case ACHIEVEMENTS:
            AchievementsConfig.save();
            return;
         default:
            throw new UnsupportedOperationException("Saving of ConfigFile '" + var1.name() + "' is unsupported!");
      }
   }

   private Field getConfigField(String var1) {
      Field var2 = this.getConfigFieldMap().get(normalizeName(var1));
      if (var2 == null) {
         throw new IllegalArgumentException("Failed to find '" + var1 + "' in the main config!");
      } else {
         return var2;
      }
   }

   private static Map<String, Field> buildConfigFieldMap() {
      HashMap var0 = new HashMap();

      for (Field var4 : ConfigValue.class.getDeclaredFields()) {
         if (var4.isAnnotationPresent(f.class)) {
            f var5 = var4.getAnnotation(f.class);
            var0.put(normalizeName(var4.getName()), var4);
            if (var5.bH() != null) {
               for (String var9 : var5.bH()) {
                  var0.putIfAbsent(normalizeName(var9), var4);
               }
            }
         }
      }

      return ImmutableMap.copyOf(var0);
   }

   private static String normalizeName(String var0) {
      return var0.toLowerCase().replace('-', '_');
   }

   @Generated
   private Map<String, Field> getConfigFieldMap() {
      Object var1 = this.Em.get();
      if (var1 == null) {
         synchronized (this.Em) {
            var1 = this.Em.get();
            if (var1 == null) {
               Map var3 = buildConfigFieldMap();
               var1 = var3 == null ? this.Em : var3;
               this.Em.set(var1);
            }
         }
      }

      return (Map<String, Field>)(var1 == this.Em ? null : var1);
   }
}
