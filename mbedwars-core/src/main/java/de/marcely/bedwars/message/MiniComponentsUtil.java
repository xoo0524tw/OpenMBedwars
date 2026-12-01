package de.marcely.bedwars.message;

import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;

public final class MiniComponentsUtil {
   public static Component deserialize(String var0) {
      if (var0.isEmpty()) {
         return Component.empty();
      } else if (containsMiniMessageTags(var0)) {
         var0 = legacyToMiniMessage(var0);
         return MiniMessage.miniMessage().deserialize(var0);
      } else {
         return LegacyComponentSerializer.legacySection().deserialize(var0);
      }
   }

   private static String legacyToMiniMessage(String var0) {
      int var1 = var0.length();
      StringBuilder var2 = new StringBuilder(Math.max(16, var1));
      byte var3 = 0;
      short var4 = 167;
      StringBuilder var5 = null;
      boolean var6 = true;
      int var7 = 0;

      for (int var8 = 0; var8 < var1; var8++) {
         char var9 = var0.charAt(var8);
         switch (var3) {
            case 0:
               if (var9 == 167) {
                  if (var7 != var8) {
                     var2.append(var0, var7, var8);
                  }

                  var3 = 1;
                  var7 = var8 + 2;
               }
               break;
            case 1:
               ChatColor var10 = ChatColor.getByChar(var9);
               if (var10 != null) {
                  var3 = 0;
                  var2.append(chatColorToTag(var10));
               } else if (isHexPrefix(var9)) {
                  var3 = 2;
                  var5 = new StringBuilder(6);
                  var6 = true;
               } else if (var9 == 167) {
                  var7++;
               } else {
                  var2.append('§').append(var9);
                  var3 = 0;
               }
               break;
            case 2:
               if (var6) {
                  if (var9 == 167) {
                     var6 = false;
                  } else {
                     var3 = 0;
                     var7 = var8;
                  }
               } else if (!isHexDigit(var9)) {
                  var3 = 0;
                  var7 = var8 + 1;
               } else {
                  var5.append(var9);
                  var6 = true;
                  if (var5.length() == 6) {
                     var2.append(hexToTag(var5.toString()));
                     var3 = 0;
                     var7 = var8 + 1;
                  }
               }
         }
      }

      if (var7 == 0) {
         return var0;
      }

      if (var7 < var1) {
         var2.append(var0, var7, var1);
      }

      return var2.toString();
   }

   private static String chatColorToTag(ChatColor var0) {
      switch (var0) {
         case UNDERLINE:
            return "<u>";
         case MAGIC:
            return "<obf>";
         default:
            StringBuilder var1 = new StringBuilder();
            var1.append('<').append(var0.name().toLowerCase(Locale.ENGLISH)).append('>');
            return var1.toString();
      }
   }

   private static String hexToTag(String var0) {
      return "<color:#" + var0 + ">";
   }

   private static boolean isHexPrefix(char var0) {
      return var0 == 'x';
   }

   private static boolean isHexDigit(char var0) {
      return var0 >= '0' && var0 <= '9' || var0 >= 'a' && var0 <= 'f' || var0 >= 'A' && var0 <= 'F';
   }

   private static boolean containsMiniMessageTags(String var0) {
      int var1 = var0.indexOf(60);
      return var1 == -1 ? false : var0.lastIndexOf(62) > var1;
   }
}
