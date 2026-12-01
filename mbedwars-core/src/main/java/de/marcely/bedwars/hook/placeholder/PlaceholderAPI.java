package de.marcely.bedwars.hook.placeholder;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.NotNull;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.logging.Level;
import me.clip.placeholderapi.PlaceholderAPIPlugin;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.clip.placeholderapi.expansion.Relational;
import me.clip.placeholderapi.expansion.manager.LocalExpansionManager;
import me.clip.placeholderapi.replacer.Replacer;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.hook.HookTarget;
import de.marcely.bedwars.util.ColorUtil;

public final class PlaceholderAPI extends PlaceholderHook {
   private static final Replacer Ct = new PlaceholderAPI.ColorTranslatingReplacer();
   private PlaceholderAPI.BedwarsExpansion Cu;

   @Override
   public HookTarget getTarget() {
      return HookTarget.Placeholder_PlaceholderAPI;
   }

   @Override
   public void onEnable(Plugin var1) {
      this.Cu = new PlaceholderAPI.BedwarsExpansion();
      if (!this.Cu.register()) {
         Console.infoHook("Failed to hook into PlaceholderAPI (already registered?)");
      }

      super.onEnable(var1);
   }

   @Override
   public void onDisable() {
      this.Cu.unregister();
   }

   @Override
   public String replacePlaceholders(Player var1, String var2) {
      LocalExpansionManager var3 = PlaceholderAPIPlugin.getInstance().getLocalExpansionManager();
      return Ct.apply(var2, var1, var3::getExpansion);
   }

   @Override
   public void registerPlaceholder(Placeholder var1) {
      this.Cu.registerPlaceholder(var1);
   }

   @Override
   public void unregisterPlaceholder(Placeholder var1) {
      this.Cu.unregisterPlaceholder(var1);
   }

   @Override
   public void unregisterAll() {
      this.Cu.unregister();
      this.Cu.clearPlaceholders();
   }

   @Override
   public Collection<Placeholder> getPlaceholders() {
      return this.Cu.Cv.values();
   }

   public static final class ColorTranslatingReplacer implements Replacer {
      private ColorTranslatingReplacer() {
      }

      public String apply(@NotNull String var1, @Nullable OfflinePlayer var2, @NotNull Function<String, @Nullable PlaceholderExpansion> var3) {
         char[] var4 = var1.toCharArray();
         StringBuilder var5 = new StringBuilder(var1.length());
         StringBuilder var6 = new StringBuilder();
         StringBuilder var7 = new StringBuilder();

         for (int var8 = 0; var8 < var4.length; var8++) {
            char var9 = var4[var8];
            if (var9 == '%' && var8 + 1 < var4.length) {
               boolean var10 = false;
               boolean var11 = true;
               boolean var12 = false;

               while (++var8 < var4.length) {
                  char var13 = var4[var8];
                  if (var13 == ' ' && !var10) {
                     var12 = true;
                     break;
                  }

                  if (var13 == '%') {
                     var11 = false;
                     break;
                  }

                  if (var13 == '_' && !var10) {
                     var10 = true;
                  } else if (var10) {
                     var7.append(var13);
                  } else {
                     var6.append(var13);
                  }
               }

               String var20 = var6.toString();
               String var14 = var20.toLowerCase(Locale.ROOT);
               String var15 = var7.toString();
               var6.setLength(0);
               var7.setLength(0);
               if (var11) {
                  var5.append('%').append(var20);
                  if (var10) {
                     var5.append('_').append(var15);
                  }

                  if (var12) {
                     var5.append(' ');
                  }
               } else {
                  PlaceholderExpansion var16 = (PlaceholderExpansion)var3.apply(var14);
                  if (var16 == null) {
                     var5.append('%').append(var20);
                     if (var10) {
                        var5.append('_');
                     }

                     var5.append(var15).append('%');
                  } else {
                     String var17 = null;

                     try {
                        var17 = var16.onRequest(var2, var15);
                     } catch (Throwable var19) {
                        MBedwars.instance.getLogger().log(Level.SEVERE, "Could not pass " + var15 + " to " + var16.getName(), var19);
                     }

                     if (var17 == null) {
                        var5.append('%').append(var20);
                        if (var10) {
                           var5.append('_');
                        }

                        var5.append(var15).append('%');
                     } else {
                        var5.append(ColorUtil.translateColorCodes(var17));
                     }
                  }
               }
            } else {
               var5.append(var9);
            }
         }

         return var5.toString();
      }
   }

   public static final class BedwarsExpansion extends PlaceholderExpansion implements Relational {
      private final Map<String, Placeholder> Cv = new ConcurrentHashMap<>();

      private BedwarsExpansion() {
      }

      @Nullable
      public String getRequiredPlugin() {
         return MBedwars.instance.getName();
      }

      public String getAuthor() {
         return "Marcely's Bedwars Team";
      }

      public String getIdentifier() {
         return "mbedwars";
      }

      public String getVersion() {
         return MBedwars.getVersion();
      }

      public boolean persist() {
         return true;
      }

      public List<String> getPlaceholders() {
         return new ArrayList<>(this.Cv.keySet());
      }

      public String onPlaceholderRequest(Player var1, String var2) {
         Placeholder var3 = this.Cv.get(var2.toLowerCase());
         if (var3 == null) {
            return null;
         } else {
            return var3.requiresPlayer() && var1 == null ? "Missing player info" : var3.resolve(var1);
         }
      }

      public String onPlaceholderRequest(Player var1, Player var2, String var3) {
         Placeholder var4 = this.Cv.get(var3.toLowerCase());
         if (var4 == null) {
            return null;
         } else {
            return var4.requiresPlayer() && var2 == null ? "Missing player info" : var4.resolveRelational(var1, var2);
         }
      }

      public void registerPlaceholder(Placeholder var1) {
         this.Cv.put(var1.getIdentifier().toLowerCase(), var1);
      }

      public void unregisterPlaceholder(Placeholder var1) {
         this.Cv.remove(var1.getIdentifier().toLowerCase(), var1);
      }

      public void clearPlaceholders() {
         this.Cv.clear();
      }
   }
}
