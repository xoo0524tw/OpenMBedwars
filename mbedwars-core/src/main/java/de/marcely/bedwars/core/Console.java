package de.marcely.bedwars.core;

import java.util.logging.LogRecord;
import java.util.logging.Logger;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.util.StringUtil;

public final class Console {
   public static void warnBoxed(String var0) {
      warn("");
      warn("#########################");

      for (String var4 : StringUtil.split(var0, '\n')) {
         warn("# " + var4);
      }

      warn("#########################");
      warn("");
   }

   public static void warnBoxed(String var0, String var1) {
      warnTagged(var0, "");
      warnTagged(var0, "#########################");

      for (String var5 : StringUtil.split(var1, '\n')) {
         warnTagged(var0, "# " + var5);
      }

      warnTagged(var0, "#########################");
      warnTagged(var0, "");
   }

   public static void warn(String var0) {
      MBedwars.instance.getLogger().warning(var0);
   }

   public static void info(String var0) {
      MBedwars.instance.getLogger().info(var0);
   }

   public static Logger createPrefixedLogger(final String var0) {
      Logger var1 = new Logger(MBedwars.instance.getName(), null) {
         @Override
         public void log(LogRecord var1) {
            var1.setMessage("(" + var0 + ") " + var1.getMessage());
            super.log(var1);
         }
      };
      var1.setParent(MBedwars.instance.getLogger());
      return var1;
   }

   private static void infoTagged(String var0, String var1) {
      info("(" + var0 + ") " + var1);
   }

   private static void warnTagged(String var0, String var1) {
      warn("(" + var0 + ") " + var1);
   }

   public static void warnArena(String var0, Arena var1) {
      warnArena(var0, var1.getName());
   }

   public static void infoArena(String var0, Arena var1) {
      infoArena(var0, var1.getName());
   }

   public static void warnConfig(String var0, String var1) {
      warnTagged("Config-" + var1, var0);
   }

   public static void infoConfig(String var0, String var1) {
      infoTagged("Config-" + var1, var0);
   }

   public static void warnArena(String var0, String var1) {
      warnTagged("Arena-" + var1, var0);
   }

   public static void infoArena(String var0, String var1) {
      infoTagged("Arena-" + var1, var0);
   }

   public static void warnCloudSystem(String var0) {
      warnTagged("CloudSystem", var0);
   }

   public static void infoModule(String var0) {
      infoTagged("Module", var0);
   }

   public static void infoHook(String var0) {
      infoTagged("Hook", var0);
   }

   public static void warnHook(String var0) {
      warnTagged("Hook", var0);
   }

   public static void infoBackup(String var0) {
      infoTagged("Backup", var0);
   }

   public static void warnInventoryData(String var0) {
      warnTagged("InventoryData", var0);
   }

   public static void infoInventoryData(String var0) {
      infoTagged("InventoryData", var0);
   }

   public static void infoWebService(String var0) {
      infoTagged("WebService", var0);
   }

   public static void warnWebService(String var0) {
      warnTagged("WebService", var0);
   }

   public static void warnWebServiceBoxed(String var0) {
      warnBoxed("WebService", var0);
   }

   public static void warnArenasGui(String var0) {
      warnTagged("ArenasGUI", var0);
   }
}
