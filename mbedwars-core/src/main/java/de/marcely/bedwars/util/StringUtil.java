package de.marcely.bedwars.util;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.util.eval.DoubleEvaluator;

public final class StringUtil {
   private static final Pattern TRIMMED_UUID_PATTERN = Pattern.compile("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})");
   private static final NumberFormat NUMBER_FORMAT = NumberFormat.getNumberInstance(Locale.getDefault());
   private static final DoubleEvaluator DOUBLE_EVALUATOR = new DoubleEvaluator();

   @Nullable
   public static String stripColors(@Nullable String var0) {
      return var0 != null ? ChatColor.stripColor(var0) : null;
   }

   @Nullable
   public static Double evalDouble(String var0) {
      try {
         return (Double)DOUBLE_EVALUATOR.evaluate(var0);
      } catch (IllegalArgumentException var2) {
         return null;
      }
   }

   public static String replaceFirst(String var0, String var1, String var2) {
      int var3 = var0.indexOf(var1);
      return var3 == -1 ? var0 : var0.substring(0, var3) + var2 + var0.substring(var3 + var1.length());
   }

   public static String replaceLast(String var0, String var1, String var2) {
      int var3 = var0.lastIndexOf(var1);
      return var3 == -1 ? var0 : var0.substring(0, var3) + var2 + var0.substring(var3 + var1.length());
   }

   public static String[] split(String var0, char var1) {
      return var0.isEmpty() ? new String[]{var0} : StringUtils.split(var0, var1);
   }

   public static String remove(String var0, char var1) {
      return StringUtils.remove(var0, var1);
   }

   public static String removeStart(String var0, String var1) {
      return StringUtils.removeStart(var0, var1);
   }

   public static String formatNumber(double var0) {
      return NUMBER_FORMAT.format(var0);
   }

   public static String formatNumber(long var0) {
      return NUMBER_FORMAT.format(var0);
   }

   public static String formatNumber(BigDecimal var0) {
      return NUMBER_FORMAT.format(var0);
   }

   @Nullable
   public static Integer parseInt(String var0) {
      try {
         return Integer.parseInt(var0);
      } catch (NumberFormatException var2) {
         return null;
      }
   }

   @Nullable
   public static Long parseLong(String var0) {
      try {
         return Long.parseLong(var0);
      } catch (NumberFormatException var2) {
         return null;
      }
   }

   @Nullable
   public static Double parseDouble(String var0) {
      try {
         return Double.parseDouble(var0);
      } catch (NumberFormatException var2) {
         return null;
      }
   }

   @Nullable
   public static Float parseFloat(String var0) {
      try {
         return Float.parseFloat(var0);
      } catch (NumberFormatException var2) {
         return null;
      }
   }

   @Nullable
   public static Boolean parseBoolean(String var0) {
      if (var0.equalsIgnoreCase("true")) {
         return true;
      } else {
         return var0.equalsIgnoreCase("false") ? false : null;
      }
   }

   @Nullable
   public static BigDecimal parseBigDecimal(String var0) {
      try {
         return new BigDecimal(var0);
      } catch (NumberFormatException var2) {
         return null;
      }
   }

   public static boolean isInt(String var0) {
      try {
         Integer.valueOf(var0);
         return true;
      } catch (NumberFormatException var2) {
         return false;
      }
   }

   public static boolean isLong(String var0) {
      try {
         Long.valueOf(var0);
         return true;
      } catch (NumberFormatException var2) {
         return false;
      }
   }

   public static boolean isDouble(String var0) {
      try {
         Double.valueOf(var0);
         return true;
      } catch (NumberFormatException var2) {
         return false;
      }
   }

   public static boolean isBoolean(String var0) {
      return var0.equalsIgnoreCase("true") || var0.equalsIgnoreCase("false");
   }

   public static boolean isByte(String var0) {
      try {
         Byte.valueOf(var0);
         return true;
      } catch (Exception var2) {
         return false;
      }
   }

   public static boolean isUuid(String var0) {
      try {
         UUID.fromString(var0);
         return true;
      } catch (IllegalArgumentException var2) {
         return false;
      }
   }

   public static String formatEnumName(Enum<?> var0) {
      StringBuilder var1 = new StringBuilder(var0.name().toLowerCase().replace('_', ' '));
      boolean var2 = true;

      for (int var3 = 0; var3 < var1.length(); var3++) {
         char var4 = var1.charAt(var3);
         if (var2) {
            var1.setCharAt(var3, Character.toUpperCase(var4));
            var2 = false;
         } else if (var4 == ' ') {
            var2 = true;
         }
      }

      return var1.toString();
   }

   public static String[] splitNewlines(String var0) {
      return var0.split("\\\\n");
   }

   public static List<String> wrapLines(String[] var0, ChatColor var1) {
      return wrapLines(var0, var1, 40, 50);
   }

   public static List<String> wrapLines(String[] var0, ChatColor var1, int var2, int var3) {
      ArrayList var4 = new ArrayList<>(Arrays.asList(var0));

      for (int var5 = 0; var5 < var4.size(); var5++) {
         String var6 = (String)var4.get(var5);
         var6 = var1 + var6;
         if (var6.length() > var2) {
            for (int var7 = var2; var7 < var6.length(); var7++) {
               if (var6.charAt(var7) == ' ' || var7 >= var3) {
                  String var8 = var6.substring(var7 + 1);
                  var6 = var6.substring(0, var7);
                  if (var5 + 1 == var4.size()) {
                     var4.add(var8);
                  } else {
                     var4.set(var5 + 1, var8 + " " + (String)var4.get(var5 + 1));
                  }
                  break;
               }
            }
         }

         var4.set(var5, var6);
      }

      return var4;
   }

   public static String formatDuration(long var0) {
      int var2 = (int)(var0 / 86400000L);
      int var3 = (int)(var0 / 3600000L % 24L);
      int var4 = (int)(var0 / 60000L % 60L);
      int var5 = (int)(var0 / 1000L) % 60;
      String var6 = PlaceholderReplacer.of(ConfigValue.display_counting_time)
         .set(
            "seconds",
            () -> var5 == 0 && ConfigValue.display_counting_time_entry_only_nonnull
               ? ""
               : ConfigValue.display_counting_time_entry_seconds.replace("{value}", "" + var5)
         )
         .set(
            "minutes",
            () -> var4 == 0 && ConfigValue.display_counting_time_entry_only_nonnull
               ? ""
               : ConfigValue.display_counting_time_entry_minutes.replace("{value}", "" + var4)
         )
         .set(
            "hours",
            () -> var3 == 0 && ConfigValue.display_counting_time_entry_only_nonnull
               ? ""
               : ConfigValue.display_counting_time_entry_hours.replace("{value}", "" + var3)
         )
         .set(
            "days",
            () -> var2 == 0 && ConfigValue.display_counting_time_entry_only_nonnull
               ? ""
               : ConfigValue.display_counting_time_entry_days.replace("{value}", "" + var2)
         )
         .done()
         .replace("  ", " ");

      while (var6.startsWith(" ")) {
         var6 = var6.substring(1);
      }

      return var6.isEmpty() ? ConfigValue.display_counting_time_entry_seconds.replace("{value}", "0") : var6;
   }

   public static String formatCurrentDate() {
      return formatDate(LocalDateTime.now(), ConfigValue.dateformat.getFormatter());
   }

   public static String formatDate(TemporalAccessor var0) {
      return formatDate(var0, ConfigValue.dateformat.getFormatter());
   }

   public static String formatDate(TemporalAccessor var0, DateTimeFormatter var1) {
      if (var0 instanceof OffsetDateTime) {
         var0 = ((OffsetDateTime)var0).atZoneSameInstant(ZoneId.systemDefault());
      }

      return var1.format(var0);
   }

   public static String formatMinutesSeconds(int var0) {
      int var1 = var0 / 60;
      String var2 = String.valueOf(var0 - var1 * 60);
      if (var2.length() == 1) {
         var2 = "0" + var2;
      }

      return var1 + ":" + var2;
   }

   public static String formatByteSize(long var0) {
      boolean var2 = true;
      short var3 = 1000;
      if (var0 < var3) {
         return var0 + " B";
      }

      int var4 = (int)(Math.log(var0) / Math.log(var3));
      String var5 = "kMGTPE".charAt(var4 - 1) + "";
      return String.format("%.1f %sB", var0 / Math.pow(var3, var4), var5);
   }

   public static int countChar(String var0, char var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < var0.length(); var3++) {
         if (var0.charAt(var3) == var1) {
            var2++;
         }
      }

      return var2;
   }

   public static String formatTrimmedUuid(String var0) {
      if (var0.length() == 36) {
         return var0;
      } else if (var0.length() != 32) {
         throw new IllegalArgumentException("UUID not a trimmed");
      } else {
         return TRIMMED_UUID_PATTERN.matcher(var0).replaceAll("$1-$2-$3-$4-$5");
      }
   }

   public static String truncate(String var0, int var1) {
      if (var0.length() <= var1) {
         return var0;
      }

      StringBuilder var2 = new StringBuilder();
      var2.append(var0, 0, var1).append("... (").append(var0.length() - var1).append(" more chars)");
      return var2.toString();
   }

   @Nullable
   public static Locale parseLocale(String var0) {
      switch (var0.toLowerCase()) {
         case "chinese simplified":
            return Locale.SIMPLIFIED_CHINESE;
         case "chinese traditional":
            return Locale.TRADITIONAL_CHINESE;
         case "portuguese, brazilian":
            return new Locale("pt-br");
         default:
            for (Locale var4 : Locale.getAvailableLocales()) {
               if (var4.getDisplayLanguage(Locale.ENGLISH).equalsIgnoreCase(var0)) {
                  return new Locale(var4.getLanguage());
               }
            }

            return null;
      }
   }

   public static Locale[] getExtraLocales() {
      return new Locale[]{Locale.SIMPLIFIED_CHINESE, Locale.TRADITIONAL_CHINESE, new Locale("pt-br")};
   }

   public static boolean containsPlaceholder(String var0) {
      boolean var1 = false;
      boolean var2 = false;
      boolean var3 = false;

      for (int var4 = 0; var4 < var0.length(); var4++) {
         char var5 = var0.charAt(var4);
         switch (var5) {
            case ' ':
               if (!var2) {
                  var1 = false;
               }
               break;
            case '%':
               if (var1 && var2 && var3) {
                  return true;
               }

               var1 = true;
               var2 = false;
               var3 = false;
               break;
            case '_':
               if (var1 && !var2) {
                  if (var3) {
                     var2 = true;
                     var3 = false;
                  } else {
                     var1 = false;
                  }
               }
               break;
            default:
               var3 = true;
         }
      }

      return false;
   }
}
