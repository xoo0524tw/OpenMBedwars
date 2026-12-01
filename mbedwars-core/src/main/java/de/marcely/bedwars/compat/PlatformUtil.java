package de.marcely.bedwars.compat;

import de.marcely.bedwars.libraries.com.google.gson.JsonArray;

public final class PlatformUtil {
   public static String getBuildInfoJson() {
      JsonArray var0 = new JsonArray();
      var0.add("%%__BUILTBYBIT__%%");
      var0.add("XX_MBW_UPDATE_MAGIC_XX");
      var0.add("62672");
      return var0.toString();
   }
}
