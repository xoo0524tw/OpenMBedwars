package de.marcely.bedwars.util;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.help.HelpMap;
import org.bukkit.plugin.InvalidDescriptionException;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.PluginLoader;
import org.bukkit.plugin.SimplePluginManager;
import org.bukkit.plugin.UnknownDependencyException;
import org.bukkit.plugin.java.JavaPluginLoader;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;

public final class ExtPluginFolderUtil {
   public static void loadPlugins(File var0) {
      if (!Bukkit.isPrimaryThread()) {
         throw new SecurityException("Not primary thread");
      }

      if (var0.exists() && var0.isDirectory() && var0.list().length != 0) {
         HelpMap var1 = Bukkit.getHelpMap();
         HelpMap var2 = Version.getHandler()
            .wrapHelpMap(
               var1,
               () -> {
                  try {
                     for (Plugin var5 : loadPluginsSorted(var0)) {
                        try {
                           String var6 = String.format("Loading %s", var5.getDescription().getFullName());
                           var5.getLogger().info(var6);
                           var5.onLoad();
                        } catch (Throwable var11) {
                           Logger.getLogger(ExtPluginFolderUtil.class.getName())
                              .log(Level.SEVERE, var11.getMessage() + " initializing " + var5.getDescription().getFullName() + " (Is it up to date?)", var11);
                        }
                     }
                  } catch (Exception var12) {
                     var12.printStackTrace();
                  } finally {
                     Version.getHandler().setHelpMap(var1);
                  }
               }
            );
         Version.getHandler().setHelpMap(var2);
      }
   }

   public static void loadAndEnablePlugins(File var0) {
      if (!Bukkit.isPrimaryThread()) {
         throw new SecurityException("Not primary thread");
      }

      if (var0.exists() && var0.isDirectory() && var0.list().length != 0) {
         try {
            for (Plugin var4 : loadPluginsSorted(var0)) {
               try {
                  String var5 = String.format("Loading %s", var4.getDescription().getFullName());
                  var4.getLogger().info(var5);
                  var4.onLoad();
                  if (!var4.isEnabled()) {
                     Bukkit.getPluginManager().enablePlugin(var4);
                  }
               } catch (Throwable var6) {
                  Logger.getLogger(Bukkit.getServer().getClass().getName())
                     .log(Level.SEVERE, var6.getMessage() + " initializing " + var4.getDescription().getFullName() + " (Is it up to date?)", var6);
               }
            }
         } catch (Exception var7) {
            var7.printStackTrace();
         }
      }
   }

   private static Plugin[] loadPluginsSorted(File var0) { try {
      Map<Pattern, PluginLoader> var1 = (Map<Pattern, PluginLoader>)ReflectionUtil.getDeclaredField(SimplePluginManager.class, "fileAssociations").get(Bukkit.getPluginManager());
      Set<Pattern> var2 = var1.keySet();
      HashMap<String, File> var3 = new HashMap<>();
      Set<String> var4 = Arrays.stream(Bukkit.getPluginManager().getPlugins()).map(Plugin::getName).collect(Collectors.toCollection(HashSet::new));
      HashMap<String, Collection<String>> var5 = new HashMap<>();
      HashMap<String, Collection<String>> var6 = new HashMap<>();

      for (File var10 : var0.listFiles()) {
         if (!var10.isDirectory()) {
            try {
               PluginLoader var11 = null;

               for (Pattern var13 : var2) {
                  Matcher var14 = var13.matcher(var10.getName());
                  if (var14.find()) {
                     var11 = var1.get(var13);
                  }
               }

               if (var11 == null) {
                  if (!Version.getInfo().isPaper() || Version.getInfo().getMajorVersion() < 19) {
                     continue;
                  }

                  var11 = new JavaPluginLoader(Bukkit.getServer());
               }

               PluginDescriptionFile var34 = var11.getPluginDescription(var10);
               String var39 = var34.getName();
               if (!var39.equalsIgnoreCase("bukkit") && !var39.equalsIgnoreCase("minecraft") && !var39.equalsIgnoreCase("mojang")) {
                  File var42 = var3.putIfAbsent(var34.getName(), var10);
                  if (var42 != null) {
                     Logger.getLogger(ExtPluginFolderUtil.class.getName())
                        .severe(
                           String.format(
                              "Ambiguous plugin name `%s' for files `%s' and `%s' in `%s'", var34.getName(), var10.getPath(), var42.getPath(), var0.getPath()
                           )
                        );
                  } else {
                     List<String> var15 = var34.getDepend();
                     List<String> var16 = var34.getLoadBefore();
                     if (var15 != null && !var15.isEmpty()) {
                        var5.put(var34.getName(), new LinkedList<>(var15));
                     }

                     if (var16 != null && !var16.isEmpty()) {
                        for (String var18 : var16) {
                           if (var6.containsKey(var18)) {
                              var6.get(var18).add(var34.getName());
                           } else {
                              LinkedList<String> var19 = new LinkedList<>();
                              var19.add(var34.getName());
                              var6.put(var18, var19);
                           }
                        }
                     }
                  }
               } else {
                  Logger.getLogger(ExtPluginFolderUtil.class.getName())
                     .log(Level.SEVERE, "Could not load '" + var10.getPath() + "' in folder '" + var0.getPath() + "': Restricted Name");
               }
            } catch (InvalidDescriptionException var22) {
               Logger.getLogger(ExtPluginFolderUtil.class.getName())
                  .log(Level.SEVERE, "Could not load '" + var10.getPath() + "' in folder '" + var0.getPath() + "'", var22);
            } catch (Exception var23) {
               var23.printStackTrace();
            }
         }
      }

      if (var3.isEmpty()) {
         return new Plugin[0];
      }

      ArrayList<Plugin> var24 = new ArrayList<>();
      Iterator var25 = var3.entrySet().iterator();
      boolean var27 = true;

      while (var25.hasNext()) {
         Entry var28 = (Entry)var25.next();
         String var31 = (String)var28.getKey();
         if (var5.containsKey(var31)) {
            Iterator var35 = ((Collection)var5.get(var31)).iterator();

            while (var35.hasNext()) {
               String var40 = (String)var35.next();
               if (var4.contains(var40)) {
                  var35.remove();
               } else if (!var3.containsKey(var40)) {
                  var27 = false;
                  var25.remove();
                  var6.remove(var31);
                  var5.remove(var31);
                  Logger.getLogger(ExtPluginFolderUtil.class.getName())
                     .log(
                        Level.SEVERE,
                        "Could not load '" + ((File)var28.getValue()).getPath() + "' in folder '" + var0.getPath() + "'",
                        new UnknownDependencyException(var40)
                     );
                  break;
               }
            }

            if (var5.containsKey(var31) && ((Collection)var5.get(var31)).isEmpty()) {
               var5.remove(var31);
            }
         }

         if (var6.containsKey(var31)) {
            Iterator var36 = ((Collection)var6.get(var31)).iterator();

            while (var36.hasNext()) {
               String var41 = (String)var36.next();
               if (!var3.containsKey(var41)) {
                  var36.remove();
               }
            }

            if (((Collection)var6.get(var31)).isEmpty()) {
               var6.remove(var31);
            }
         }

         if (!var5.containsKey(var31) && !var6.containsKey(var31) && var3.containsKey(var31)) {
            File var37 = (File)var3.get(var31);
            var25.remove();
            var27 = false;

            try { if (false) throw (InvalidPluginException)null;
               var24.add(BukkitUtil.loadPlugin(var37));
               var4.add(var31);
            } catch (InvalidPluginException var20) {
               Logger.getLogger(ExtPluginFolderUtil.class.getName())
                  .log(Level.SEVERE, "Could not load '" + var37.getPath() + "' in folder '" + var0.getPath() + "'", var20);
            }
         }
      }

      if (var27) {
         var25 = var3.entrySet().iterator();

         while (var25.hasNext()) {
            Entry var29 = (Entry)var25.next();
            String var32 = (String)var29.getKey();
            if (!var5.containsKey(var32)) {
               File var38 = (File)var29.getValue();
               var25.remove();
               var6.remove(var32);
               var27 = false;

               try { if (false) throw (InvalidPluginException)null;
                  var24.add(BukkitUtil.loadPlugin(var38));
                  var4.add(var32);
                  break;
               } catch (InvalidPluginException var21) {
                  Logger.getLogger(ExtPluginFolderUtil.class.getName())
                     .log(Level.SEVERE, "Could not load '" + var38.getPath() + "' in folder '" + var0.getPath() + "'", var21);
               }
            }
         }

         if (var27) {
            var6.clear();
            var5.clear();
            Iterator var30 = var3.values().iterator();

            while (var30.hasNext()) {
               File var33 = (File)var30.next();
               var30.remove();
               Logger.getLogger(ExtPluginFolderUtil.class.getName())
                  .log(Level.SEVERE, "Could not load '" + var33.getPath() + "' in folder '" + var0.getPath() + "': circular dependency detected");
            }
         }
      }

      return var24.stream().toArray(Plugin[]::new);
    } catch (Throwable _st) { throw ExtPluginFolderUtil._sneakyThrow(_st); } }

   private static Plugin[] loadPluginsSimple(File var0) {
      ArrayList<Plugin> var1 = new ArrayList<>();

      for (File var5 : var0.listFiles()) {
         if (var5.isFile() && var5.getName().endsWith(".jar")) {
            try {
               Plugin var6 = BukkitUtil.loadPlugin(var5);
               var6.onEnable();
               var1.add(var6);
            } catch (Exception var7) {
               Logger.getLogger(ExtPluginFolderUtil.class.getName())
                  .log(Level.SEVERE, "Could not load '" + var5.getPath() + "' in folder '" + var0.getPath(), var7);
            }
         }
      }

      return var1.stream().toArray(Plugin[]::new);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
