package de.marcely.bedwars.hook.aspect;

import java.util.List;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.compat.VersionInfo;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.hook.CompatibilityAspect;

public final class ServerPropertiesAspect implements CompatibilityAspect {
   public void checkCompatibility(List<String> var1) {
      VersionInfo var2 = Version.getInfo();
      if (var2.getMajorVersion() < 21 || var2.getMajorVersion() == 21 && var2.getPatchVersion() < 2) {
         String var3 = Version.getHandler().getServerProperty("spawn-npcs");
         if (var3 != null && var3.equals("false")) {
            var1.add("\"spawn-npcs\" is disabled in the server.properties!\nChange that to true to prevent issues.");
         }
      }

      String var4 = Version.getHandler().getServerProperty("spawn-protection");
      if (var4 == null || !StringUtil.isInt(var4) || Integer.valueOf(var4) >= 1) {
         var1.add(
            "\"spawn-protection\" hasn't been set to 0 in the server.properties!\nChange that to prevent possible issues with players who won't be able to place/break blocks at a specific region in your arena."
         );
      }
   }
}
