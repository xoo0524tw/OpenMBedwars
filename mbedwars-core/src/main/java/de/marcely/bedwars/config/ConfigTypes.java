package de.marcely.bedwars.config;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import lombok.Generated;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.util.StringUtil;

public final class ConfigTypes {
   public enum KickBehaviour {
      Kick,
      BungeeCord,
      Nothing;

      public static ConfigTypes.KickBehaviour fromName(String var0) {
         for (ConfigTypes.KickBehaviour var4 : values()) {
            if (var4.name().equalsIgnoreCase(var0)) {
               return var4;
            }
         }

         return null;
      }
   }

   public enum FilterMode {
      DISABLED,
      BLACKLIST,
      WHITELIST;

      @Nullable
      public static ConfigTypes.FilterMode fromName(String var0) {
         for (ConfigTypes.FilterMode var4 : values()) {
            if (var4.name().equals(var0)) {
               return var4;
            }
         }

         return null;
      }
   }

   public enum VoidKillMode {
      DISABLED,
      BOTTOM_ARENA_BORDER,
      VOID,
      Y_LEVEL;
   }

   public enum ChatListenerType {
      SPIGOT_ASYNC_PLAYER_CHAT,
      PAPER_ASYNC_CHAT;
   }

   public enum SignModeFormat {
      NONE,
      ARENA,
      TEAMS_X_TEAMPLAYERS;

      public String format(Arena var1) {
         switch (this) {
            case NONE:
               return null;
            case ARENA:
               return var1.getDisplayName();
            case TEAMS_X_TEAMPLAYERS:
               return var1.getTeamsHandler().getEnabledTeams().size() + "x" + var1.getPlayersPerTeam();
            default:
               throw new UnsupportedOperationException("Missing implementation for " + this);
         }
      }

      @Nullable
      public static ConfigTypes.SignModeFormat fromName(String var0) {
         for (ConfigTypes.SignModeFormat var4 : values()) {
            if (var4.name().equals(var0)) {
               return var4;
            }
         }

         return null;
      }
   }

   @Retention(RetentionPolicy.RUNTIME)
   @Target(ElementType.FIELD)
   public @interface f {
      @Nullable
      String[] bG() default {};

      @Nullable
      String[] bH() default {};

      boolean bI() default true;

      boolean bJ() default false;

      boolean bK() default false;

      boolean bL() default false;

      boolean bM() default false;
   }

   public static final class DateTimeFormatterPatterned {
      private final DateTimeFormatter formatter;
      private final String pattern;

      public static ConfigTypes.DateTimeFormatterPatterned of(String var0) {
         return new ConfigTypes.DateTimeFormatterPatterned(DateTimeFormatter.ofPattern(var0), var0);
      }

      @Generated
      public DateTimeFormatterPatterned(DateTimeFormatter var1, String var2) {
         this.formatter = var1;
         this.pattern = var2;
      }

      @Generated
      public DateTimeFormatter getFormatter() {
         return this.formatter;
      }

      @Generated
      public String getPattern() {
         return this.pattern;
      }

      @Generated
      @Override
      public boolean equals(Object var1) {
         if (var1 == this) {
            return true;
         } else if (!(var1 instanceof ConfigTypes.DateTimeFormatterPatterned)) {
            return false;
         } else {
            ConfigTypes.DateTimeFormatterPatterned var2 = (ConfigTypes.DateTimeFormatterPatterned)var1;
            DateTimeFormatter var3 = this.getFormatter();
            DateTimeFormatter var4 = var2.getFormatter();
            if (var3 == null ? var4 == null : var3.equals(var4)) {
               String var5 = this.getPattern();
               String var6 = var2.getPattern();
               return var5 == null ? var6 == null : var5.equals(var6);
            } else {
               return false;
            }
         }
      }

      @Generated
      @Override
      public int hashCode() {
         byte var1 = 59;
         int var2 = 1;
         DateTimeFormatter var3 = this.getFormatter();
         var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
         String var4 = this.getPattern();
         return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      }

      @Generated
      @Override
      public String toString() {
         return "ConfigTypes.DateTimeFormatterPatterned(formatter=" + this.getFormatter() + ", pattern=" + this.getPattern() + ")";
      }
   }

   @Retention(RetentionPolicy.RUNTIME)
   @Target(ElementType.FIELD)
   public @interface h {
      String bP();
   }

   public static final class PerformanceLevel {
      public static final ConfigTypes.PerformanceLevel[] PRESETS = new ConfigTypes.PerformanceLevel[]{
         builder().name("Ultra").spawnerHologramUpdateDelay(1).expbarUpdateDelay(1).borderUpdateDelay(2).basePlayersUpdateDelay(1).baseEffectsUpdateDelay(5).threadedTickerPassiveTime(100).build(),
         builder().name("High").spawnerHologramUpdateDelay(1).expbarUpdateDelay(2).borderUpdateDelay(5).basePlayersUpdateDelay(1).baseEffectsUpdateDelay(10).threadedTickerPassiveTime(142).build(),
         builder().name("Normal").spawnerHologramUpdateDelay(2).expbarUpdateDelay(2).borderUpdateDelay(8).basePlayersUpdateDelay(2).baseEffectsUpdateDelay(15).threadedTickerPassiveTime(200).build(),
         builder().name("Low").spawnerHologramUpdateDelay(3).expbarUpdateDelay(3).borderUpdateDelay(14).basePlayersUpdateDelay(3).baseEffectsUpdateDelay(20).threadedTickerPassiveTime(250).build(),
         builder().name("Very_Low").spawnerHologramUpdateDelay(4).expbarUpdateDelay(4).borderUpdateDelay(20).basePlayersUpdateDelay(4).baseEffectsUpdateDelay(20).threadedTickerPassiveTime(333).build()
      };
      public static final ConfigTypes.PerformanceLevel DEFAULT = fromName("Normal");
      public final String name;
      public final int spawnerHologramUpdateDelay;
      public final int expbarUpdateDelay;
      public final int borderUpdateDelay;
      public final int basePlayersUpdateDelay;
      public final int baseEffectsUpdateDelay;
      public final int threadedTickerPassiveTime;

      @Nullable
      public static ConfigTypes.PerformanceLevel fromName(String var0) {
         var0 = StringUtil.remove(var0, '_').toLowerCase(Locale.ENGLISH);

         for (ConfigTypes.PerformanceLevel var4 : PRESETS) {
            if (StringUtil.remove(var4.name, '_').toLowerCase(Locale.ENGLISH).equals(var0)) {
               return var4;
            }
         }

         return null;
      }

      @Generated
      public PerformanceLevel(String var1, int var2, int var3, int var4, int var5, int var6, int var7) {
         this.name = var1;
         this.spawnerHologramUpdateDelay = var2;
         this.expbarUpdateDelay = var3;
         this.borderUpdateDelay = var4;
         this.basePlayersUpdateDelay = var5;
         this.baseEffectsUpdateDelay = var6;
         this.threadedTickerPassiveTime = var7;
      }

      @Generated
      private static ConfigTypes.PerformanceLevel.PerformanceLevelBuilder builder() {
         return new ConfigTypes.PerformanceLevel.PerformanceLevelBuilder();
      }

      @Generated
      public static class PerformanceLevelBuilder {
         @Generated
         private String name;
         @Generated
         private int spawnerHologramUpdateDelay;
         @Generated
         private int expbarUpdateDelay;
         @Generated
         private int borderUpdateDelay;
         @Generated
         private int basePlayersUpdateDelay;
         @Generated
         private int baseEffectsUpdateDelay;
         @Generated
         private int threadedTickerPassiveTime;

         @Generated
         private ConfigTypes.PerformanceLevel.PerformanceLevelBuilder name(String var1) {
            this.name = var1;
            return this;
         }

         @Generated
         private ConfigTypes.PerformanceLevel.PerformanceLevelBuilder spawnerHologramUpdateDelay(int var1) {
            this.spawnerHologramUpdateDelay = var1;
            return this;
         }

         @Generated
         private ConfigTypes.PerformanceLevel.PerformanceLevelBuilder expbarUpdateDelay(int var1) {
            this.expbarUpdateDelay = var1;
            return this;
         }

         @Generated
         private ConfigTypes.PerformanceLevel.PerformanceLevelBuilder borderUpdateDelay(int var1) {
            this.borderUpdateDelay = var1;
            return this;
         }

         @Generated
         private ConfigTypes.PerformanceLevel.PerformanceLevelBuilder basePlayersUpdateDelay(int var1) {
            this.basePlayersUpdateDelay = var1;
            return this;
         }

         @Generated
         private ConfigTypes.PerformanceLevel.PerformanceLevelBuilder baseEffectsUpdateDelay(int var1) {
            this.baseEffectsUpdateDelay = var1;
            return this;
         }

         @Generated
         private ConfigTypes.PerformanceLevel.PerformanceLevelBuilder threadedTickerPassiveTime(int var1) {
            this.threadedTickerPassiveTime = var1;
            return this;
         }

         @Generated
         private ConfigTypes.PerformanceLevel build() {
            return new ConfigTypes.PerformanceLevel(this.name, this.spawnerHologramUpdateDelay, this.expbarUpdateDelay, this.borderUpdateDelay, this.basePlayersUpdateDelay, this.baseEffectsUpdateDelay, this.threadedTickerPassiveTime);
         }

         @Generated
         @Override
         public String toString() {
            return "ConfigTypes.PerformanceLevel.PerformanceLevelBuilder(name="
               + this.name
               + ", spawnerHologram_updateDelay="
               + this.spawnerHologramUpdateDelay
               + ", expbar_update="
               + this.expbarUpdateDelay
               + ", border_update="
               + this.borderUpdateDelay
               + ", basePlayers_update="
               + this.basePlayersUpdateDelay
               + ", baseEffects_update="
               + this.baseEffectsUpdateDelay
               + ", threadedTickerPassiveTime="
               + this.threadedTickerPassiveTime
               + ")";
         }
      }
   }

   public enum PlayerDisplayNameMode {
      AUTO,
      DISPLAY_NAME,
      REAL_NAME;

      @Nullable
      public static ConfigTypes.PlayerDisplayNameMode fromName(String var0) {
         for (ConfigTypes.PlayerDisplayNameMode var4 : values()) {
            if (var4.name().equals(var0)) {
               return var4;
            }
         }

         return null;
      }
   }

   public enum UnusualBlockDropsHandling {
      KEEP,
      REPLACE_WITH_BLOCK_MATERIAL,
      REMOVE;

      @Nullable
      public static ConfigTypes.UnusualBlockDropsHandling fromName(String var0) {
         for (ConfigTypes.UnusualBlockDropsHandling var4 : values()) {
            if (var4.name().equals(var0)) {
               return var4;
            }
         }

         return null;
      }
   }
}
