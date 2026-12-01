package de.marcely.bedwars.compat;

import de.marcely.bedwars.annotation.DontObfuscate.a;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.regex.Pattern;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.protocol.ProtocolHackHook;
import de.marcely.bedwars.nms.NMSClass;
import de.marcely.bedwars.nms.NMSEntityHandler;
import de.marcely.bedwars.nms.VersionHandler;
import de.marcely.bedwars.nms.legacy.R1_10;
import de.marcely.bedwars.nms.legacy.R1_11;
import de.marcely.bedwars.nms.legacy.R1_12;
import de.marcely.bedwars.nms.legacy.R1_13;
import de.marcely.bedwars.nms.legacy.R1_14;
import de.marcely.bedwars.nms.legacy.R1_15;
import de.marcely.bedwars.nms.legacy.R1_16;
import de.marcely.bedwars.nms.legacy.R1_9;
import de.marcely.bedwars.nms.legacy.R2_13;
import de.marcely.bedwars.nms.legacy.R2_16;
import de.marcely.bedwars.nms.legacy.R2_9;
import de.marcely.bedwars.nms.legacy.R3_16;
import de.marcely.bedwars.nms.legacy.R3_8;
import de.marcely.bedwars.nms.v1_17_R1.NMSEntityHandlerR1_17;
import de.marcely.bedwars.nms.v1_17_R1.R1_17;
import de.marcely.bedwars.nms.v1_18_R1.NMSEntityHandlerR1_18;
import de.marcely.bedwars.nms.v1_18_R1.R1_18;
import de.marcely.bedwars.nms.v1_18_R2.NMSEntityHandlerR2_18;
import de.marcely.bedwars.nms.v1_18_R2.R2_18;
import de.marcely.bedwars.nms.v1_19_R1.NMSEntityHandlerR1_19;
import de.marcely.bedwars.nms.v1_19_R1.R1_19;
import de.marcely.bedwars.nms.v1_19_R2.NMSEntityHandlerR2_19;
import de.marcely.bedwars.nms.v1_19_R2.R2_19;
import de.marcely.bedwars.nms.v1_19_R3.NMSEntityHandlerR3_19;
import de.marcely.bedwars.nms.v1_19_R3.R3_19;
import de.marcely.bedwars.nms.v1_20_R1.NMSEntityHandlerR1_20;
import de.marcely.bedwars.nms.v1_20_R1.R1_20;
import de.marcely.bedwars.nms.v1_20_R2.NMSEntityHandlerR2_20;
import de.marcely.bedwars.nms.v1_20_R2.R2_20;
import de.marcely.bedwars.nms.v1_20_R3.NMSEntityHandlerR3_20;
import de.marcely.bedwars.nms.v1_20_R3.R3_20;
import de.marcely.bedwars.nms.v1_20_R4.NMSEntityHandlerR4_20;
import de.marcely.bedwars.nms.v1_20_R4.R4_20;
import de.marcely.bedwars.nms.v1_21_R1.NMSEntityHandlerR1_21;
import de.marcely.bedwars.nms.v1_21_R1.R1_21;
import de.marcely.bedwars.nms.v1_21_R2.NMSEntityHandlerR2_21;
import de.marcely.bedwars.nms.v1_21_R2.R2_21;
import de.marcely.bedwars.nms.v1_21_R3.NMSEntityHandlerR3_21;
import de.marcely.bedwars.nms.v1_21_R3.R3_21;
import de.marcely.bedwars.nms.v1_21_R4.NMSEntityHandlerR4_21;
import de.marcely.bedwars.nms.v1_21_R4.R4_21;
import de.marcely.bedwars.nms.v1_21_R5.NMSEntityHandlerR5_21;
import de.marcely.bedwars.nms.v1_21_R5.R5_21;
import de.marcely.bedwars.nms.v1_21_R6.NMSEntityHandlerR6_21;
import de.marcely.bedwars.nms.v1_21_R6.R6_21;
import de.marcely.bedwars.nms.v1_21_R7.NMSEntityHandlerR7_21;
import de.marcely.bedwars.nms.v1_21_R7.R7_21;
import de.marcely.bedwars.nms.v1_26_R1.NMSEntityHandlerR1_26;
import de.marcely.bedwars.nms.v1_26_R1.R1_26;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;

@a
public enum Version {
   R3_8(R3_8.class, 47, -1),
   R1_9(R1_9.class, 107, 169),
   R2_9(R2_9.class, 110, 181),
   R1_10(R1_10.class, 210, 510),
   R1_11(R1_11.class, 315, 819),
   R1_12(R1_12.class, 335, 1139),
   R1_13(R1_13.class, 393, 1519),
   R2_13(R2_13.class, 401, 1628),
   R1_14(R1_14.class, 477, 1952),
   R1_15(R1_15.class, 573, 2225),
   R1_16(R1_16.class, 735, 2566),
   R2_16(R2_16.class, 751, 2578),
   R3_16(R3_16.class, 754, 2584),
   R1_17(R1_17.class, NMSEntityHandlerR1_17.class, 755, 2724),
   R1_18(R1_18.class, NMSEntityHandlerR1_18.class, 757, 2860),
   R2_18(R2_18.class, NMSEntityHandlerR2_18.class, 758, 2975),
   R1_19(R1_19.class, NMSEntityHandlerR1_19.class, 759, 3105),
   R2_19(R2_19.class, NMSEntityHandlerR2_19.class, 761, 3218),
   R3_19(R3_19.class, NMSEntityHandlerR3_19.class, 762, 3337),
   R1_20(R1_20.class, NMSEntityHandlerR1_20.class, 763, 3463, 0, 1),
   R2_20(R2_20.class, NMSEntityHandlerR2_20.class, 764, 3578, 2),
   R3_20(R3_20.class, NMSEntityHandlerR3_20.class, 765, 3698, 3, 4),
   R4_20(R4_20.class, NMSEntityHandlerR4_20.class, 766, 3837, 5, 6),
   R1_21(R1_21.class, NMSEntityHandlerR1_21.class, 767, 3953, 0, 1),
   R2_21(R2_21.class, NMSEntityHandlerR2_21.class, 768, 4080, 2, 3),
   R3_21(R3_21.class, NMSEntityHandlerR3_21.class, 769, 4189, 4),
   R4_21(R4_21.class, NMSEntityHandlerR4_21.class, 770, 4325, 5),
   R5_21(R5_21.class, NMSEntityHandlerR5_21.class, 771, 4435, 6, 7, 8),
   R6_21(R6_21.class, NMSEntityHandlerR6_21.class, 773, 4554, 9, 10),
   R7_21(R7_21.class, NMSEntityHandlerR7_21.class, 774, 4671, 11),
   R1_26(R1_26.class, NMSEntityHandlerR1_26.class, 775, 4786, 1, 2, 3);

   private static final Version[] VALUES = values();
   private static final VersionInfo info;
   private final int version;
   private final int revision;
   private final int minProtocolVersion;
   private final int minDataVersion;
   private final Class<? extends VersionHandler> handlerClass;
   private final Class<? extends NMSEntityHandler> entityHandlerClass;
   private final int[] patchVersions;

   Version(Class<? extends VersionHandler> var3, int var4, int var5, int... var6) {
      this(var3, LegacyNMSEntityHandler.class, var4, var5, var6);
   }

   Version(Class<? extends VersionHandler> var3, Class<? extends NMSEntityHandler> var4, int var5, int var6, int... var7) {
      String[] var8 = StringUtil.split(this.name().substring(1), '_');
      this.version = Integer.parseInt(var8[1]);
      this.revision = Integer.parseInt(var8[0]);
      this.handlerClass = var3;
      this.entityHandlerClass = var4;
      this.minProtocolVersion = var5;
      this.minDataVersion = var6;
      this.patchVersions = var7;
   }

   public String getDisplayName() {
      if (this == R3_8) {
         return "1.8.8";
      }

      StringBuilder var1 = new StringBuilder();
      if (this.version < 26) {
         var1.append("1.");
      }

      var1.append(this.version);
      if (this.patchVersions.length == 0) {
         var1.append("R").append(this.revision);
      } else {
         var1.append('.').append(this.patchVersions[this.patchVersions.length - 1]);
      }

      return var1.toString();
   }

   public static VersionHandler getHandler() {
      return info.getHandler();
   }

   public static NMSEntityHandler getEntityHandler() {
      return info.getEntityHandler();
   }

   public static void init() {
   }

   private static VersionInfo detectServerVersion(String var0) {
      Version var1 = null;
      String var2 = "^v\\d+_\\d+_R\\d+$";
      String var3 = Bukkit.getServer().getClass().getPackage().getName();
      String var4 = var3.substring(var3.lastIndexOf(46) + 1);
      if (Pattern.compile("^v\\d+_\\d+_R\\d+$").matcher(var4).matches()) {
         String[] var5 = StringUtil.split(var3, '_');
         String var6 = var5[2] + "_" + var5[1];
         var1 = parse(var6);
      }

      String[] var12 = StringUtil.split(StringUtil.split(var0, '-')[0], '.');
      if (Integer.parseInt(var12[0]) >= 26) {
         var12 = (String[])Util.concatArrays(new String[]{"1"}, var12);
      }

      if (var1 == null) {
         if (var12.length >= 3) {
            var1 = findByVersionAndPatch(Integer.parseInt(var12[1]), Integer.parseInt(var12[2]));
         } else if (var12.length == 2) {
            var1 = findByVersionAndPatch(Integer.parseInt(var12[1]), 0);
         }
      }

      int var13 = 0;
      if (var1 == null) {
         return null;
      }

      if (var12.length == 1) {
         throw new IllegalStateException("Unable to parse version number (1)");
      }

      int var7 = Integer.valueOf(var12[1]);
      if (var12.length >= 3) {
         var13 = Integer.valueOf(var12[2]);
      }

      if (var1.version != var7) {
         throw new IllegalStateException("Parsed version number is different than expected (2)");
      }

      boolean var8 = false;

      try {
         Class.forName("com.destroystokyo.paper.PaperConfig");
         var8 = true;
      } catch (ClassNotFoundException var11) {
      }

      try {
         Class.forName("org.github.paperspigot.PaperSpigotConfig");
         var8 = true;
      } catch (ClassNotFoundException var10) {
      }

      return VersionInfo.create(var1, var13, var8);
   }

   @Nullable
   private static Version findByVersionAndPatch(int var0, int var1) {
      for (Version var5 : VALUES) {
         if (var5.version == var0) {
            for (int var9 : var5.patchVersions) {
               if (var9 == var1) {
                  return var5;
               }
            }
         }
      }

      return null;
   }

   @Nullable
   public static Version parse(String var0) {
      for (Version var4 : VALUES) {
         if (var4.name().equals(var0)) {
            return var4;
         }
      }

      String[] var7 = StringUtil.split(var0, '.');
      if (var7.length == 2 && StringUtil.isInt(var7[0]) && StringUtil.isInt(var7[1]) && StringUtil.parseInt(var7[0]) == 1) {
         int var8 = StringUtil.parseInt(var7[1]);

         for (Version var6 : VALUES) {
            if (var6.version == var8) {
               return var6;
            }
         }
      }

      return null;
   }

   @Nullable
   public static Version fromProtocolVersion(int var0) {
      for (int var1 = VALUES.length - 1; var1 >= 0; var1--) {
         Version var2 = VALUES[var1];
         if (var0 >= var2.minProtocolVersion) {
            return var2;
         }
      }

      return null;
   }

   public static Version getPlayerVersion(Player var0) {
      for (ProtocolHackHook var2 : Service.hookManager.getHooks(ProtocolHackHook.class)) {
         Version var3 = var2.getPlayerVersion(var0);
         if (var3 != null) {
            return var3;
         }
      }

      return info.getVersion();
   }

   @Generated
   public static VersionInfo getInfo() {
      return info;
   }

   @Generated
   public int getVersion() {
      return this.version;
   }

   @Generated
   public int getRevision() {
      return this.revision;
   }

   @Generated
   public int getMinProtocolVersion() {
      return this.minProtocolVersion;
   }

   @Generated
   public int getMinDataVersion() {
      return this.minDataVersion;
   }

   @Generated
   public Class<? extends VersionHandler> getHandlerClass() {
      return this.handlerClass;
   }

   @Generated
   public Class<? extends NMSEntityHandler> getEntityHandlerClass() {
      return this.entityHandlerClass;
   }

   static {
      VersionInfo var0;
      try {
         try {
            var0 = detectServerVersion(Bukkit.getBukkitVersion());
            if (var0 == null) {
               throw new IllegalStateException();
            }
         } catch (Exception var4) {
            var0 = detectServerVersion(Bukkit.getVersion());
            if (var0 == null) {
               throw new IllegalStateException(var4);
            }
         }
      } catch (Throwable var5) {
         var5.printStackTrace();
         Console.warnBoxed(
            "IMPORTANT: We weren't able to fetch your plugin version from the strings: \""
               + Bukkit.getBukkitVersion()
               + "\" and \""
               + Bukkit.getVersion()
               + "\"."
         );
         Console.warn("Currently supported versions: " + VALUES[0].getDisplayName() + " - " + VALUES[VALUES.length - 1].getDisplayName());
         Console.warn("We only support unmodified variants of Spigot and PaperSpigot or your version of spigot isn't supported.");
         Console.warn("Please replace your server file with a supported build to fix the error.");
         Console.warn("Are you running the original jars? Then please check if there's an update or contact us at https://mbedwars.com and report us the error.");
         throw new RuntimeException(var5);
      }

      VersionInfo var1;
      try {
         var1 = var0.initializeHandlers();
         NMSClass.init(var0.getMajorVersion(), var0.getPatchVersion(), var0.getRevision());
         LegacyNMSEntityHandler.init(var0.getMajorVersion(), var0.getPatchVersion(), var0.getRevision());
      } catch (Throwable var3) {
         var3.printStackTrace();
         if (var3.getCause() != null) {
            var3.getCause().printStackTrace();
         }

         Console.warnBoxed(
            "An error occurred while validating if your running server.jar is supported (You are running: " + var0.getVersion().name() + ", Paper: " + var0.isPaper() + ")."
         );
         Console.warn("We only support unmodified variants of Spigot and PaperSpigot.");
         Console.warn("Please replace your server file with a supported build to fix the error.");
         Console.warn("Are you running the original jars? Then please check if there's an update or contact us at https://mbedwars.com and report us the error.");
         throw new RuntimeException(var3);
      }

      info = var1;
   }
}
