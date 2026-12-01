package de.marcely.bedwars.gui.arenas;

import de.marcely.bedwars.api.message.MessageAPI;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.message.MessagesContainer;

public final class RenderVariant {
   private final int flags;
   private final RenderVariant.LineLimitMode lineLimitMode;
   private final String locale;

   public boolean hasFlag(RenderVariant.Flag var1) {
      return (this.flags & flagMask((Enum<?>)var1)) != 0;
   }

   public static RenderVariant ofPlayer(Player var0) {
      return create(BukkitUtil.getPlayerVersion(var0), Version.getInfo().getVersion(), MessageAPI.get().getLocaleFetcher().fetchAsString(var0));
   }

   public static RenderVariant create(Version var0, Version var1, @Nullable String var2) {
      RenderVariant.LineLimitMode var3 = RenderVariant.LineLimitMode.min(RenderVariant.LineLimitMode.fromProtocolVersion(var0.getVersion()), RenderVariant.LineLimitMode.fromProtocolVersion(var1.getVersion()));
      int var4 = 0;
      if (var0.getVersion() < 16) {
         var4 |= flagMask((Enum<?>)RenderVariant.Flag.PLAYER_NO_HEX);
      }

      if (var2 != null) {
         MessagesContainer var5 = Messages.getLocalesPack().getContainerByLocaleCode(var2);
         var2 = var5 != null ? var5.getLocaleCode() : null;
      }

      if (var2 == null) {
         var2 = Messages.getLocalesPack().getDefaultContainer().getLocaleCode();
      }

      return new RenderVariant(var4, var3, var2);
   }

   private static int flagMask(Enum<?> var0) {
      return 1 << var0.ordinal();
   }

   @Generated
   private RenderVariant(int var1, RenderVariant.LineLimitMode var2, String var3) {
      this.flags = var1;
      this.lineLimitMode = var2;
      this.locale = var3;
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof RenderVariant)) {
         return false;
      } else {
         RenderVariant var2 = (RenderVariant)var1;
         if (this.flags != var2.flags) {
            return false;
         } else {
            RenderVariant.LineLimitMode var3 = this.getLineLimitMode();
            RenderVariant.LineLimitMode var4 = var2.getLineLimitMode();
            if (var3 == null ? var4 == null : var3.equals(var4)) {
               String var5 = this.getLocale();
               String var6 = var2.getLocale();
               return var5 == null ? var6 == null : var5.equals(var6);
            } else {
               return false;
            }
         }
      }
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.flags;
      RenderVariant.LineLimitMode var3 = this.getLineLimitMode();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      String var4 = this.getLocale();
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }

   @Generated
   public RenderVariant.LineLimitMode getLineLimitMode() {
      return this.lineLimitMode;
   }

   @Generated
   public String getLocale() {
      return this.locale;
   }

   public enum Flag {
      PLAYER_NO_HEX;
   }

   public enum LineLimitMode {
      LEGACY(16),
      RESTRICTED(64),
      RESTRICTED_IGNORE_COLOR(64),
      MODERN(Integer.MAX_VALUE);

      private final int maxLength;

      LineLimitMode(int var3) {
         this.maxLength = var3;
      }

      public int measureLength(String var1) {
         switch (this) {
            case RESTRICTED_IGNORE_COLOR:
            case MODERN:
               return ChatColor.stripColor(var1).length();
            default:
               return var1.length();
         }
      }

      public static RenderVariant.LineLimitMode min(RenderVariant.LineLimitMode var0, RenderVariant.LineLimitMode var1) {
         return var0.ordinal() <= var1.ordinal() ? var0 : var1;
      }

      public static RenderVariant.LineLimitMode fromProtocolVersion(int var0) {
         if (var0 <= 12) {
            return LEGACY;
         } else if (var0 <= 15) {
            return RESTRICTED;
         } else {
            return var0 <= 20 ? RESTRICTED_IGNORE_COLOR : MODERN;
         }
      }

      @Generated
      public int getMaxLength() {
         return this.maxLength;
      }
   }
}
