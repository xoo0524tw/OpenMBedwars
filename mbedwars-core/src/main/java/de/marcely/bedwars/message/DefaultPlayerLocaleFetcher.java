package de.marcely.bedwars.message;

import de.marcely.bedwars.api.message.PlayerLocaleFetcher;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Locale;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.compat.Version;

public final class DefaultPlayerLocaleFetcher extends PlayerLocaleFetcher {
   @Override
   public Plugin getPlugin() {
      return MBedwars.instance;
   }

   @Nullable
   @Override
   public Locale fetch(Player var1) {
      String var2 = this.fetchAsString(var1);
      if (var2 != null && !var2.isEmpty()) {
         StringBuilder var3 = new StringBuilder(8);
         byte var4 = 0;
         String var5 = "";
         String var6 = "";
         String var7 = "";

         for (char var11 : var2.toCharArray()) {
            if (var11 != '-' && var11 != '_' && var11 != '#') {
               var3.append(var11);
            } else if (var3.length() != 0) {
               String var12 = var3.toString();
               switch (var4) {
                  case 0:
                     var5 = var12;
                     break;
                  case 1:
                     var6 = var12;
                     break;
                  case 2:
                     var7 = var12;
               }

               if (++var4 == 3) {
                  break;
               }

               var3.setLength(0);
            }
         }

         return var5.isEmpty() ? null : new Locale(var5, var6, var7);
      } else {
         return null;
      }
   }

   @Nullable
   @Override
   public String fetchAsString(Player var1) {
      return Version.getHandler().getLocale(var1);
   }
}
