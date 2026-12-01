package de.marcely.bedwars.config.legacy;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.util.ArrayList;
import de.marcely.bedwars.config.LegacyConfigLoader;
import de.marcely.bedwars.config.scoreboard.ScoreboardLayout;

@Deprecated
public final class OldScoreboardConfigs {
   @Nullable
   public static ScoreboardLayout migrate(File var0) {
      LegacyConfigLoader var1 = new LegacyConfigLoader(var0);
      if (!var1.exists()) {
         return null;
      }

      var1.load();
      ArrayList var2 = new ArrayList();
      ArrayList var3 = new ArrayList();
      String var4 = null;
      String var5 = "";
      boolean var6 = true;

      for (String var8 : var1.values()) {
         if (var8.equals("# These lines will be under of the lines of eachteam")) {
            var6 = false;
         }

         if (!var8.startsWith("# ")) {
            if (!var8.startsWith("eachteam:") && !var8.startsWith("title:")) {
               if (var8.isEmpty()) {
                  var8 = " ";
               }

               if (var6) {
                  var2.add(var8);
               } else {
                  var3.add(var8);
               }
            } else {
               String[] var9 = var8.split(":");
               String var10 = var9[0];
               String var11 = "";

               for (int var12 = 1; var12 < var9.length; var12++) {
                  if (var12 > 1) {
                     var11 = var11 + ":";
                  }

                  var11 = var11 + var9[var12];
               }

               while (var11.startsWith(" ")) {
                  var11 = var11.substring(1);
               }

               if (var10.equals("eachteam") && !var11.trim().isEmpty()) {
                  var4 = var11;
               } else if (var10.equals("title")) {
                  var5 = var11;
               }
            }
         }
      }

      ScoreboardLayout var13 = new ScoreboardLayout(var5, var2, var4, var3, null, null);
      var0.delete();
      return var13;
   }
}
