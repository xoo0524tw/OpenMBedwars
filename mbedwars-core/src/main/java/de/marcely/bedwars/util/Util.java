package de.marcely.bedwars.util;

import com.google.common.base.Function;
import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.MigrationProcess;
import de.marcely.bedwars.api.PluginState;
import de.marcely.bedwars.api.arena.PlayerDamageInfo;
import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.api.world.block.BlockType;
import de.marcely.bedwars.api.world.block.SpecialBlock;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.libraries.com.google.gson.Gson;
import de.marcely.bedwars.libraries.com.google.gson.GsonBuilder;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.gui.ClickableGUI;
import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.lang.reflect.Array;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.zip.Adler32;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.apache.commons.lang.mutable.MutableInt;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDamageEvent.DamageModifier;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.arena.stats.RankingCalculator;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.core.module.ModuleStoreHandler;

public final class Util {
   public static final String TOOL_TITLE_FORMAT = ChatColor.GOLD
      + "M"
      + ChatColor.YELLOW
      + "Bedwars "
      + ChatColor.DARK_GRAY
      + ">> "
      + ChatColor.GRAY
      + "%s"
      + ChatColor.DARK_GRAY
      + " <<";
   public static final String POSITION_AXE_TITLE = String.format(TOOL_TITLE_FORMAT, "Position Axe");
   public static final String BED_ITEM_TITLE_FORMAT = String.format(TOOL_TITLE_FORMAT, "%s " + ChatColor.GRAY + "Bed");
   public static final String SETUP_TOOL_TITLE = String.format(TOOL_TITLE_FORMAT, "Setup Tool");
   public static final int MAX_STACK_THRESHOLD = 10;
   public static final Gson GSON = new Gson();
   public static final Gson GSON_PRETTY = new GsonBuilder().setPrettyPrinting().create();
   public static final Collection<MigrationProcess> ACTIVE_MIGRATIONS = new CopyOnWriteArrayList<>();

   public static void updateAllRankings(@Nullable Runnable var0) {
      RankingCalculator.refreshLeaderboard(() -> {
         refreshHolograms(HologramControllerType.RANKING_STATUE);

         for (int var1 = 0; var1 < 3; var1++) {
            PlayerStats var2 = RankingCalculator.TOP_STATS[var1];
            if (var2 != null) {
               Service.playerAchievementsStorage.getOrLoad(var2.getPlayerUUID(), var0xx -> var0xx.earn(DefaultPlayerAchievement.RANKING_TOP_3));
            }
         }

         Service.synchronizer.runOnMainThread(() -> {
            updateBlocksByType(BlockType.RANKING_SIGN);
            updateBlocksByType(BlockType.RANKING_SKULL);
            if (var0 != null) {
               var0.run();
            }
         });
      });
   }

   public static PlayerDamageInfo createDamageInfo(Player var0, Player var1, Instant var2) {
      HashMap<DamageModifier, Double> var3 = new HashMap<>();
      HashMap<DamageModifier, Function<? super Double, Double>> var4 = new HashMap<>();
      var3.put(DamageModifier.BASE, 1.0);
      var4.put(DamageModifier.BASE, var0x -> var0x);
      EntityDamageByEntityEvent var5 = new EntityDamageByEntityEvent(var0, var1, DamageCause.CUSTOM, var3, var4);
      return new PlayerDamageInfo(var0, var5, var2);
   }

   public static String toRomanNumeral(int var0) {
      int[] var1 = new int[]{1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
      String[] var2 = new String[]{"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
      StringBuilder var3 = new StringBuilder();

      for (int var4 = 0; var4 < var1.length; var4++) {
         while (var0 >= var1[var4]) {
            var0 -= var1[var4];
            var3.append(var2[var4]);
         }
      }

      return var3.toString();
   }

   public static void sleepQuietly(long var0) {
      try {
         Thread.sleep(var0);
      } catch (InterruptedException var3) {
         var3.printStackTrace();
      }
   }

   public static String getRelativeDataPath(File var0) {
      return var0.getAbsolutePath().substring(Files.pluginDir.getAbsolutePath().length() + 1);
   }

   public static void shutdownPlugin(boolean var0, ModuleStoreHandler var1) {
      if (MBedwars.getState() != PluginState.DISABLED) {
         if (!Bukkit.isPrimaryThread()) {
            Service.synchronizer.runOnMainThread(() -> shutdownPlugin(var0, var1));
         } else {
            MBedwars.pluginState = PluginState.DISABLED;
            new ArrayList<SubCommand>(Service.baseCommandExecutor.getCommandsCollection().getCommands()).forEach(var0x -> Service.baseCommandExecutor.getCommandsCollection().removeCommand(var0x));
            Registry.UPGRADE.clear();

            for (String var3 : MBedwars.instance.getDescription().getCommands().keySet()) {
               MBedwars.instance.getCommand(var3).setExecutor(null);
               MBedwars.instance.getCommand(var3).setTabCompleter(null);
            }

            Bukkit.getPluginManager().disablePlugin(MBedwars.instance);
            if (var0) {
               for (File var5 : var1.getFolder().listFiles()) {
                  var5.delete();
               }

               var1.cleanupObsoleteModules();
            }
         }
      }
   }

   public static <T> T[] sortByOrder(Collection<T> var0, List<T> var1, Class<T> var2) {
      Object[] var3 = (Object[])Array.newInstance(var2, var0.size());
      int var4 = var3.length;
      var1 = var1.stream().filter(var0::contains).collect(Collectors.toList());

      for (Object var6 : var0) {
         int var7 = var1.indexOf(var6);
         if (var7 >= 0) {
            var3[var7] = var6;
         } else {
            var3[--var4] = var6;
         }
      }

      return (T[])var3;
   }

   public static <T> T[][] deepCopy2D(T[][] var0) {
      Object[][] var1 = (Object[][])var0.clone();

      for (int var2 = 0; var2 < var0.length; var2++) {
         var1[var2] = (Object[])var0[var2].clone();
      }

      return (T[][])var1;
   }

   public static <T> int indexOf(T[] var0, T var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var0[var2] != null && var0[var2].equals(var1)) {
            return var2;
         }
      }

      return -1;
   }

   public static <T> boolean arrayContains(T[] var0, T var1) {
      for (Object var5 : var0) {
         if (var5 != null && var5.equals(var1)) {
            return true;
         }
      }

      return false;
   }

   public static File getPlayerDataDir(UUID var0, boolean var1) {
      String var2 = var0.toString();
      File var3 = new File(Files.playersDir, "/" + var2.charAt(0) + "/" + var2.charAt(1) + "/" + var2);
      if (var1 && !var3.exists()) {
         var3.mkdirs();
      }

      return var3;
   }

   public static void registerDisableHook(Plugin var0, Runnable var1) {
      if (!var0.isEnabled()) {
         throw new IllegalStateException("Plugin is not enabled");
      }

      if (var0 != MBedwars.instance) {
         Registry.PLUGIN_DISABLE_HOOKS.compute(var0, var1x -> {
            if (var1x == null) {
               var1x = new ArrayList();
            }

            var1x.add(var1);
            return var1x;
         });
      }
   }

   public static void unregisterEntry(PluginEntry<?> var0) {
      unregisterDisableHook(var0.getPlugin(), var0.getUnregisterTask());
   }

   public static void unregisterDisableHook(Plugin var0, Runnable var1) {
      Collection var2 = (Collection)Registry.PLUGIN_DISABLE_HOOKS.get(var0).orElse(null);
      if (var2 != null) {
         var2.remove(var1);
         if (var2.isEmpty()) {
            Registry.PLUGIN_DISABLE_HOOKS.remove(var0);
         }
      }
   }

   public static void updateBlocksByType(BlockType var0) {
      for (World var2 : Bukkit.getWorlds()) {
         ImplWorldStorage var3 = ImplWorldStorage.getOrLoad(var2);

         for (SpecialBlock var5 : var3.getBlocks(var0)) {
            var5.update();
         }
      }
   }

   public static void refreshHolograms(HologramControllerType var0) {
      for (ImplWorldStorage var2 : Registry.WORLD_STORAGE.getValues()) {
         var2.getHolograms().stream().filter(var1 -> var1.getControllerType() == var0).forEach(var0x -> var0x.getController().applyProperties());
      }
   }

   public static void populateGui(ClickableGUI var0, List<Pair<GUIItem, Integer>> var1) {
      for (Pair var3 : var1) {
         int var4 = (Integer)var3.getValue();
         if (var4 >= 0) {
            if (var0 instanceof ChestGUI) {
               int var5 = (int)Math.ceil((var4 + 1) / 9.0);
               if (var0.getHeight() < var5) {
                  ((ChestGUI)var0).setHeight(var5);
               }
            }

            var0.setItem((GUIItem)var3.getKey(), var4);
         }
      }
   }

   @Nullable
   public static <T> T randomElement(Collection<T> var0) {
      if (var0.isEmpty()) {
         return null;
      }

      if (var0 instanceof List) {
         List var5 = (List)var0;
         return (T)(var5.size() == 1 ? var5.get(0) : var5.get(ThreadLocalRandom.current().nextInt(var5.size())));
      }

      int var1 = ThreadLocalRandom.current().nextInt(var0.size());
      int var2 = 0;

      for (Object var4 : var0) {
         if (var2++ == var1) {
            return (T)var4;
         }
      }

      return null;
   }

   @Nullable
   public static <T> T randomElement(List<T> var0) {
      switch (var0.size()) {
         case 0:
            return null;
         case 1:
            return (T)var0.get(0);
         default:
            return (T)var0.get(ThreadLocalRandom.current().nextInt(var0.size()));
      }
   }

   @Nullable
   public static <T> T randomElement(T[] var0) {
      switch (var0.length) {
         case 0:
            return null;
         case 1:
            return (T)var0[0];
         default:
            return (T)var0[ThreadLocalRandom.current().nextInt(var0.length)];
      }
   }

   public static <T> T[] concatArrays(T[] var0, T[] var1) {
      Object[] var2 = Arrays.copyOf(var0, var0.length + var1.length);
      System.arraycopy(var1, 0, var2, var0.length, var1.length);
      return (T[])var2;
   }

   public static <T> T[] appendArray(T[] var0, T var1) {
      Object[] var2 = Arrays.copyOf(var0, var0.length + 1);
      var2[var0.length] = var1;
      return (T[])var2;
   }

   public static int getJavaVersion() {
      String var0 = System.getProperty("java.version");
      if (var0.startsWith("1.")) {
         var0 = var0.substring(2, 3);
      } else {
         int var1 = var0.indexOf(46);
         if (var1 != -1) {
            var0 = var0.substring(0, var1);
         }
      }

      if (var0.endsWith("-ea")) {
         var0 = var0.substring(0, var0.indexOf("-ea"));
      }

      return Integer.parseInt(var0);
   }

   public static ConfigurationSection getConfigSection(ConfigurationSection var0, String var1) {
      if (!var0.contains(var1)) {
         return null;
      }

      if (var0.isConfigurationSection(var1)) {
         return var0.getConfigurationSection(var1);
      }

      MemoryConfiguration var2 = new MemoryConfiguration();
      ((Map<String, Object>)var0.get(var1)).forEach(var2::set);
      return var2;
   }

   public static List<ConfigurationSection> getConfigSectionList(ConfigurationSection var0, String var1) {
      List var2 = var0.getList(var1);
      if (var2 != null && !var2.isEmpty()) {
         Object var3 = var2.get(0);
         return var3 instanceof ConfigurationSection ? (List<ConfigurationSection>)var3 : ((List<Map<?, ?>>)var2).stream().map(Util::mapToConfiguration).collect(Collectors.toList());
      } else {
         return Collections.emptyList();
      }
   }

   public static Configuration mapToConfiguration(Map<?, ?> var0) {
      Map<?, ?> var1 = var0;
      MemoryConfiguration var2 = new MemoryConfiguration();

      for (Entry<?, ?> var4 : var1.entrySet()) {
         if (var4.getValue() instanceof Map) {
            var2.set((String)var4.getKey(), mapToConfiguration((Map<?, ?>)var4.getValue()));
         } else {
            var2.set((String)var4.getKey(), var4.getValue());
         }
      }

      return var2;
   }

   public static String getBuildSignature() {
      return "-798822122";
   }

   public static long[] readJarMetadata(boolean var0) {
      try {
         URLClassLoader var1 = (URLClassLoader)MBedwars.instance.getPluginClassLoader();
         Path var2 = Paths.get(var1.getURLs()[0].toURI());
         byte[] var3 = java.nio.file.Files.readAllBytes(var2);
         byte var4 = 3;
         long[] var5 = new long[10];
         CRC32 var6 = new CRC32();
         Adler32 var7 = new Adler32();
         var6.update(var3);
         var7.update(var3);
         var5[0] = var6.getValue() << 32 | var7.getValue();
         MutableInt var14 = new MutableInt(1);
         Consumer<java.nio.file.attribute.FileTime> var15 = var2x -> {
            int var3x = var14.intValue();
            var14.increment();
            if (var2x != null) {
               var5[var3x] = var2x.toMillis();
            }
         };
         ZipInputStream var8 = new ZipInputStream(new ByteArrayInputStream(var3));

         try {
            int var10 = 0;

            ZipEntry var9;
            while ((var9 = var8.getNextEntry()) != null) {
               var15.accept(var9.getCreationTime());
               var15.accept(var9.getLastModifiedTime());
               var15.accept(var9.getLastAccessTime());
               if (++var10 >= 3) {
                  break;
               }
            }
         } catch (Throwable var12) {
            try {
               var8.close();
            } catch (Throwable var11) {
               var12.addSuppressed(var11);
            }

            throw var12;
         }

         var8.close();
         return var5;
      } catch (Exception var13) {
         if (var0) {
            var13.printStackTrace();
         }

         return null;
      }
   }

   public static <E extends Enum<E>> EnumSet<E> toEnumSet(Class<E> var0, Collection<E> var1) {
      return var1.isEmpty() ? EnumSet.noneOf(var0) : EnumSet.copyOf(var1);
   }

   @Nullable
   public static UUID getCompanionOwner(Entity var0) {
      return var0.getType() == EntityType.PLAYER ? null : (UUID)Service.weakMetadataStore.get(var0, Key.COMPANION_OWNER);
   }

   public static void setCompanionOwner(Entity var0, @Nullable UUID var1) {
      Validate.isTrue(var0.getType() != EntityType.PLAYER, "entity may not be a player");
      if (var1 != null) {
         Service.weakMetadataStore.set(var0, Key.COMPANION_OWNER, var1);
      } else {
         Service.weakMetadataStore.remove(var0, Key.COMPANION_OWNER);
      }
   }

   public static void setCompanionOwner(Entity var0, @Nullable OfflinePlayer var1) {
      setCompanionOwner(var0, var1 != null ? var1.getUniqueId() : null);
   }

   public static boolean isZero(Number var0) {
      return Double.compare(var0.doubleValue(), 0.0) == 0 || var0.toString().equals("0");
   }

   public static <T> boolean equalsBy(@Nullable T var0, @Nullable T var1, Function<T, Object> var2) {
      if (var0 == var1) {
         return true;
      } else {
         return var0 != null && var1 != null ? Objects.equals(var2.apply(var0), var2.apply(var1)) : false;
      }
   }
}
