package de.marcely.bedwars.util;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;

public final class ColorUtil {
   public static final ChatColor[] CHAT_COLORS = ChatColor.values();
   private static final Pattern HEX_AMPERSAND_PATTERN = Pattern.compile("&#[a-fA-F0-9]{6}");
   public static final Pattern HEX_SECTION_PATTERN = Pattern.compile("§x(§[a-fA-F0-9]){6}");
   public static final Pattern FORMAT_CODE_PATTERN = Pattern.compile("§[k-or]");
   public static final Pattern COLOR_CODE_PATTERN = Pattern.compile("§[a-fA-F0-9]");
   public static DyeColor LIGHT_GRAY_DYE;

   public static void init() {
      LIGHT_GRAY_DYE = DyeColor.valueOf(Version.getInfo().getMajorVersion() <= 12 ? "SILVER" : "LIGHT_GRAY");
   }

   private static int getChatColorRgb(ChatColor var0) {
      switch (var0) {
         case BLACK:
            return 0;
         case DARK_BLUE:
            return 170;
         case DARK_GREEN:
            return 43520;
         case DARK_AQUA:
            return 43690;
         case DARK_RED:
            return 11141120;
         case DARK_PURPLE:
            return 11141290;
         case GOLD:
            return 16755200;
         case GRAY:
            return 11184810;
         case DARK_GRAY:
            return 5592405;
         case BLUE:
            return 5592575;
         case GREEN:
            return 5635925;
         case AQUA:
            return 5636095;
         case RED:
            return 16733525;
         case LIGHT_PURPLE:
            return 16733695;
         case YELLOW:
            return 16777045;
         default:
            return 16777215;
      }
   }

   public static Color toBukkitColor(java.awt.Color var0) {
      return Color.fromRGB(var0.getRed(), var0.getGreen(), var0.getBlue());
   }

   @Nullable
   public static DyeColor parseDyeColor(String var0) {
      if (StringUtil.isInt(var0)) {
         int var1 = Integer.parseInt(var0);

         for (DyeColor var5 : DyeColor.values()) {
            if (var5.getWoolData() == var1) {
               return var5;
            }
         }
      }

      DyeColor var7 = (DyeColor)BukkitUtil.matchEnumOrValue(var0, DyeColor.values(), Enum::name);
      if (var7 != null) {
         return var7;
      }

      var0 = var0.replaceAll("[_-]|\\s+", "").toUpperCase(Locale.ENGLISH);
      return !var0.equals("SILVER") && !var0.equals("LIGHTGRAY") ? null : LIGHT_GRAY_DYE;
   }

   public static String untranslateColorCodes(String var0) {
      char[] var1 = var0.toCharArray();
      if (!supportsHexColors()) {
         for (int var7 = 0; var7 < var1.length - 1; var7++) {
            if (var1[var7] == 167 && "0123456789abcdefklmnor".indexOf(var1[var7 + 1]) > -1) {
               var1[var7] = '&';
               var7++;
            }
         }

         return new String(var1);
      } else {
         StringBuilder var2 = new StringBuilder(7);
         boolean var3 = false;

         for (int var4 = 0; var4 < var1.length - 1; var4++) {
            char var5 = var1[var4 + 1];
            if (var1[var4] == 167 && "0123456789abcdefklmnorxABCDEF".indexOf(var5) != -1) {
               var1[var4] = '&';
               var4++;
               if (var5 == 'x') {
                  var3 = true;
                  var2.setLength(0);
               } else if (var3) {
                  var2.append(var5);
                  if (var2.length() == 6) {
                     String var6 = "#" + var2;
                     var3 = false;
                     var4 -= 4;
                     var1 = (var0 = var0.replace(
                           "§x§"
                              + var6.charAt(1)
                              + "§"
                              + var6.charAt(2)
                              + "§"
                              + var6.charAt(3)
                              + "§"
                              + var6.charAt(4)
                              + "§"
                              + var6.charAt(5)
                              + "§"
                              + var6.charAt(6),
                           "&" + var6
                        ))
                        .toCharArray();
                  }
               }
            } else {
               var3 = false;
            }
         }

         return new String(var1);
      }
   }

   public static String translateColorCodes(String var0) {
      if (supportsHexColors()) {
         Matcher var1 = HEX_AMPERSAND_PATTERN.matcher(var0);

         while (var1.find()) {
            String var2 = var0.substring(var1.start(), var1.end());
            net.md_5.bungee.api.ChatColor var3 = parseBungeeHexColor(var2.substring(1));
            if (var3 != null) {
               var0 = var0.replace(var2, var3.toString());
               var1 = HEX_AMPERSAND_PATTERN.matcher(var0);
            }
         }
      }

      return ChatColor.translateAlternateColorCodes('&', var0);
   }

   public static boolean startsWithColorCode(String var0) {
      Matcher var1 = HEX_SECTION_PATTERN.matcher(var0);
      Matcher var2 = COLOR_CODE_PATTERN.matcher(var0);
      return var2.lookingAt() || var1.lookingAt();
   }

   public static ChatColor toBukkitChatColor(net.md_5.bungee.api.ChatColor var0) {
      try {
         return ChatColor.valueOf(var0.name());
      } catch (IllegalArgumentException var4) {
         try {
            Method var1 = net.md_5.bungee.api.ChatColor.class.getMethod("getColor");
            java.awt.Color var2 = (java.awt.Color)var1.invoke(var0);
            return nearestChatColor(var2.getRed(), var2.getGreen(), var2.getBlue());
         } catch (Exception var3) {
            var3.printStackTrace();
            return ChatColor.WHITE;
         }
      }
   }

   public static ChatColor nearestChatColor(int var0, int var1, int var2) {
      ChatColor var3 = null;
      int var4 = Integer.MAX_VALUE;

      for (ChatColor var8 : CHAT_COLORS) {
         if (var8.isColor()) {
            java.awt.Color var9 = new java.awt.Color(getChatColorRgb(var8));
            int var10 = Math.abs(var0 - var9.getRed()) + Math.abs(var1 - var9.getGreen()) + Math.abs(var2 - var9.getBlue());
            if (var10 < var4) {
               var4 = var10;
               var3 = var8;
            }
         }
      }

      return var3;
   }

   @Nullable
   public static net.md_5.bungee.api.ChatColor parseBungeeChatColor(String var0) {
      if (var0.startsWith("#")) {
         if (supportsHexColors()) {
            return parseBungeeHexColor(var0);
         }

         Color var6 = parseHexColor(var0);
         return var6 == null ? null : nearestChatColor(var6.getRed(), var6.getGreen(), var6.getBlue()).asBungee();
      } else {
         var0 = var0.replaceAll("[_-]|\\s+", "").toUpperCase(Locale.ENGLISH);

         for (ChatColor var4 : CHAT_COLORS) {
            if (StringUtil.remove(var4.name(), '_').equals(var0)) {
               return var4.asBungee();
            }
         }

         return null;
      }
   }

   public static String formatBungeeColor(net.md_5.bungee.api.ChatColor var0) {
      if (var0.name().charAt(0) == 167) {
         try {
            Method var1 = net.md_5.bungee.api.ChatColor.class.getMethod("getColor");
            java.awt.Color var2 = (java.awt.Color)var1.invoke(var0);
            return toHexString(var2.getRGB());
         } catch (Exception var3) {
         }
      }

      return var0.name();
   }

   public static String toHexString(int var0) {
      String var1 = Integer.toHexString(var0 & 16777215);
      if (var1.length() < 6) {
         var1 = "000000".substring(0, 6 - var1.length()) + var1;
      }

      return "#" + var1;
   }

   @Nullable
   public static Color parseHexColor(String var0) {
      if (!var0.startsWith("#")) {
         var0 = "#" + var0;
      }

      try {
         return Color.fromRGB(java.awt.Color.decode(var0).getRGB() & 16777215);
      } catch (Exception var2) {
         return null;
      }
   }

   public static String stripHexCodes(String var0) {
      Matcher var1 = HEX_AMPERSAND_PATTERN.matcher(var0);
      return var1.replaceAll("");
   }

   public static String getLastColors(String var0) {
      MatchResult var1 = findLastMatch(HEX_SECTION_PATTERN, var0);
      MatchResult var2 = findLastMatch(COLOR_CODE_PATTERN, var0);
      String var3 = "";
      if (var1 != null && var2 != null) {
         var3 = var1.end() >= var2.end() ? var1.group() : var2.group();
      } else if (var2 != null) {
         var3 = var2.group();
      }

      String var4 = var3.isEmpty() ? var0 : var0.substring(var0.lastIndexOf(var3) + var3.length());
      Matcher var5 = FORMAT_CODE_PATTERN.matcher(var4);

      while (var5.find()) {
         var3 = var3 + var5.group();
      }

      return var3;
   }

   private static MatchResult findLastMatch(Pattern var0, String var1) {
      Matcher var2 = var0.matcher(var1);
      MatchResult var3 = null;

      while (var2.find()) {
         var3 = var2.toMatchResult();
      }

      return var3;
   }

   private static boolean supportsHexColors() {
      return Version.getInfo().getMajorVersion() >= 16;
   }

   @Nullable
   private static net.md_5.bungee.api.ChatColor parseBungeeHexColor(String var0) {
      try {
         return (net.md_5.bungee.api.ChatColor)net.md_5.bungee.api.ChatColor.class.getMethod("of", String.class).invoke(null, var0);
      } catch (Exception var2) {
         return null;
      }
   }
}
