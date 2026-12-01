package de.marcely.bedwars.message;

import de.marcely.bedwars.api.message.DefaultMessageMappings;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import lombok.Generated;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;

public final class LocalesPack {
   private final Map<String, MessagesContainer> containers = new HashMap<>();
   private MessagesContainer defaultContainer = new MessagesContainer(Locale.ENGLISH);
   private MessagesContainer fallbackContainer = new MessagesContainer(Locale.ENGLISH);
   private boolean forceWriteDefault = true;

   public void registerContainer(Locale var1, MessagesContainer var2, boolean var3) {
      String var4 = formatLocale(var1);
      if (!var2.getLocaleCode().equals(var4)) {
         throw new IllegalArgumentException("Container's locale mismatch");
      }

      if ((!var1.getCountry().isEmpty() || !var1.getVariant().isEmpty()) && !Util.arrayContains(StringUtil.getExtraLocales(), var1)) {
         throw new IllegalArgumentException("Locale " + var1 + " is not supported in its complex form");
      }

      this.containers.put(var4, var2);
      if (var3) {
         this.defaultContainer = var2;
      }
   }

   @Nullable
   public MessagesContainer getContainer(Locale var1) {
      MessagesContainer var2 = this.containers.get(formatLocale(var1));
      return var2 != null ? var2 : this.containers.get(var1.getLanguage());
   }

   public void clear() {
      this.containers.clear();
      this.defaultContainer.clear();
      this.fallbackContainer.clear();
   }

   @Nullable
   public MessageConstruct getConstruct(@Nullable String var1, String var2) {
      return this.getConstruct(var1 != null ? this.getContainerByLocaleCode(var1) : null, var2);
   }

   @Nullable
   public MessageConstruct getConstruct(@Nullable String var1, Messages var2) {
      return this.getConstruct(var1, var2.getId());
   }

   @Nullable
   public MessageConstruct getConstruct(@Nullable MessagesContainer var1, String var2) {
      MessageConstruct var3;
      if (var1 != null && (var3 = var1.get(var2)) != null) {
         return var3;
      }

      if ((var3 = this.defaultContainer.get(var2)) != null) {
         return var3;
      }

      if ((var3 = this.fallbackContainer.get(var2)) != null) {
         return var3;
      }

      var2 = var2.toLowerCase();

      for (DefaultMessageMappings var5 : Registry.DEFAULT_MESSAGE_MAPPINGS.getKeys()) {
         String var6 = var5.get(var2);
         if (var6 != null) {
            return MessageConstructParser.parse(var6, this, null);
         }
      }

      return null;
   }

   public String replacePercentPlaceholders(String var1, @Nullable String var2) {
      MessagesContainer var3 = this.containers.getOrDefault(var2 != null ? var2.toLowerCase() : null, this.defaultContainer);
      StringBuilder var4 = new StringBuilder();
      int var5 = 0;
      boolean var6 = true;

      for (int var7 = 0; var7 < var1.length(); var7++) {
         char var8 = var1.charAt(var7);
         if (var8 == '%') {
            if (!var6) {
               String var9 = var1.substring(var5, var7).toLowerCase();
               if (MessagesContainer.isValidKey(var9)) {
                  var6 = true;
                  MessageConstruct var10 = this.getConstruct(var3, var9);
                  if (var10 != null) {
                     var4.append(var10.render(null));
                  } else {
                     var4.append("%").append(var9).append("%");
                  }
               } else {
                  var4.append(var1, var5 - 1, var7);
               }
            } else {
               var6 = false;
               var4.append(var1, var5, var7);
            }

            var5 = var7 + 1;
         }
      }

      if (var5 == 0) {
         return var1;
      }

      if (!var6) {
         var4.append('%');
      }

      var4.append(var1.substring(var5));
      return var4.toString();
   }

   @Nullable
   public MessagesContainer getContainerByLocaleCode(String var1) {
      var1 = format(var1);
      MessagesContainer var2 = this.containers.get(var1);
      if (var2 != null) {
         return var2;
      }

      int var5 = var1.indexOf(95);
      if (var5 == -1) {
         return null;
      }

      String var3 = var1.substring(0, var5);
      return this.containers.get(var3);
   }

   private static String format(String var0) {
      return var0.toLowerCase(Locale.ENGLISH);
   }

   public static String formatLocale(Locale var0) {
      return format(var0.toString());
   }

   @Generated
   public Map<String, MessagesContainer> getContainers() {
      return this.containers;
   }

   @Generated
   public MessagesContainer getDefaultContainer() {
      return this.defaultContainer;
   }

   @Generated
   public MessagesContainer getFallbackContainer() {
      return this.fallbackContainer;
   }

   @Generated
   public void setFallbackContainer(MessagesContainer var1) {
      this.fallbackContainer = var1;
   }

   @Generated
   public boolean isForceWriteDefault() {
      return this.forceWriteDefault;
   }

   @Generated
   public void setForceWriteDefault(boolean var1) {
      this.forceWriteDefault = var1;
   }
}
