package de.marcely.bedwars.compat;

import java.util.ArrayList;
import lombok.Generated;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.hook.aspect.CarbonSpigotAspect;
import de.marcely.bedwars.hook.CompatibilityAspect;
import de.marcely.bedwars.hook.aspect.EssentialsXAspect;
import de.marcely.bedwars.hook.aspect.ItemJoinAspect;
import de.marcely.bedwars.hook.aspect.OldCombatMechanicsAspect;
import de.marcely.bedwars.hook.aspect.ServerPropertiesAspect;

public final class CompatibilityChecker {
   private final CompatibilityAspect[] aspects;

   public static CompatibilityChecker createDefault() {
      return new CompatibilityChecker(
         new CompatibilityAspect[]{
            new ServerPropertiesAspect(), new OldCombatMechanicsAspect(), new EssentialsXAspect(), new ItemJoinAspect(), new CarbonSpigotAspect()
         }
      );
   }

   public void run() {
      ArrayList<String> var1 = new ArrayList<>();

      for (CompatibilityAspect var5 : this.aspects) {
         try {
            var5.checkCompatibility(var1);
         } catch (Throwable var7) {
            var7.printStackTrace();
         }
      }

      if (!var1.isEmpty()) {
         StringBuilder var8 = new StringBuilder();
         var8.append("We have found ")
            .append(var1.size())
            .append(var1.size() == 1 ? " issue" : " issues")
            .append(" with your server setup. Please fix them to prevent issues.\n");

         for (String var10 : var1) {
            var8.append("\n - ").append(var10);
         }

         Console.warnBoxed(var8.toString());
      }
   }

   @Generated
   public CompatibilityChecker(CompatibilityAspect[] var1) {
      this.aspects = var1;
   }
}
