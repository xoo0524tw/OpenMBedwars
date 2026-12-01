package de.marcely.bedwars.util;

import de.marcely.bedwars.tools.Helper;
import java.util.Collection;
import java.util.Random;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public final class TeamInfo {
   private static final String TEAM_NAME_PREFIX;
   private String name;
   private Collection<String> entries;
   private ChatColor color;
   private String prefix = "";
   private String suffix = "";
   private TeamInfo.VisibilityRule nameTagVisibility = TeamInfo.VisibilityRule.ALWAYS;
   private TeamInfo.VisibilityRule collisionRule = TeamInfo.VisibilityRule.ALWAYS;

   public static String formatTeamName(String var0) {
      if (var0.length() > 8) {
         throw new IllegalArgumentException("Name is too long");
      } else {
         return TEAM_NAME_PREFIX + var0;
      }
   }

   public void setEntriesFromPlayers(Collection<Player> var1) {
      this.entries = var1.stream().map(var0 -> ChatColor.stripColor(Helper.get().getPlayerDisplayName(var0))).collect(Collectors.toList());
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public Collection<String> getEntries() {
      return this.entries;
   }

   @Generated
   public ChatColor getColor() {
      return this.color;
   }

   @Generated
   public String getPrefix() {
      return this.prefix;
   }

   @Generated
   public String getSuffix() {
      return this.suffix;
   }

   @Generated
   public TeamInfo.VisibilityRule getNameTagVisibility() {
      return this.nameTagVisibility;
   }

   @Generated
   public TeamInfo.VisibilityRule getCollisionRule() {
      return this.collisionRule;
   }

   @Generated
   public void setName(String var1) {
      this.name = var1;
   }

   @Generated
   public void setEntries(Collection<String> var1) {
      this.entries = var1;
   }

   @Generated
   public void setColor(ChatColor var1) {
      this.color = var1;
   }

   @Generated
   public void setPrefix(String var1) {
      this.prefix = var1;
   }

   @Generated
   public void setSuffix(String var1) {
      this.suffix = var1;
   }

   @Generated
   public void setNameTagVisibility(TeamInfo.VisibilityRule var1) {
      this.nameTagVisibility = var1;
   }

   @Generated
   public void setCollisionRule(TeamInfo.VisibilityRule var1) {
      this.collisionRule = var1;
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      }

      if (!(var1 instanceof TeamInfo)) {
         return false;
      }

      TeamInfo var2 = (TeamInfo)var1;
      String var3 = this.getName();
      String var4 = var2.getName();
      if (var3 == null ? var4 == null : var3.equals(var4)) {
         Collection var5 = this.getEntries();
         Collection var6 = var2.getEntries();
         if (var5 == null ? var6 == null : var5.equals(var6)) {
            ChatColor var7 = this.getColor();
            ChatColor var8 = var2.getColor();
            if (var7 == null ? var8 == null : var7.equals(var8)) {
               String var9 = this.getPrefix();
               String var10 = var2.getPrefix();
               if (var9 == null ? var10 == null : var9.equals(var10)) {
                  String var11 = this.getSuffix();
                  String var12 = var2.getSuffix();
                  if (var11 == null ? var12 == null : var11.equals(var12)) {
                     TeamInfo.VisibilityRule var13 = this.getNameTagVisibility();
                     TeamInfo.VisibilityRule var14 = var2.getNameTagVisibility();
                     if (var13 == null ? var14 == null : var13.equals(var14)) {
                        TeamInfo.VisibilityRule var15 = this.getCollisionRule();
                        TeamInfo.VisibilityRule var16 = var2.getCollisionRule();
                        return var15 == null ? var16 == null : var15.equals(var16);
                     } else {
                        return false;
                     }
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      String var3 = this.getName();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Collection var4 = this.getEntries();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      ChatColor var5 = this.getColor();
      var2 = var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      String var6 = this.getPrefix();
      var2 = var2 * 59 + (var6 == null ? 43 : var6.hashCode());
      String var7 = this.getSuffix();
      var2 = var2 * 59 + (var7 == null ? 43 : var7.hashCode());
      TeamInfo.VisibilityRule var8 = this.getNameTagVisibility();
      var2 = var2 * 59 + (var8 == null ? 43 : var8.hashCode());
      TeamInfo.VisibilityRule var9 = this.getCollisionRule();
      return var2 * 59 + (var9 == null ? 43 : var9.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "TeamInfo(name="
         + this.getName()
         + ", entries="
         + this.getEntries()
         + ", color="
         + this.getColor()
         + ", prefix="
         + this.getPrefix()
         + ", suffix="
         + this.getSuffix()
         + ", nameTagVisibility="
         + this.getNameTagVisibility()
         + ", collisionRule="
         + this.getCollisionRule()
         + ")";
   }

   static {
      String var0 = "abcdefghijklmnopqrstuvwxyzABCDEFGHIKLMNOPQRSTUVWXYZ01233456789";
      char[] var1 = new char[4];
      Random var2 = new Random();

      for (int var3 = 0; var3 < var1.length; var3++) {
         var1[var3] = "abcdefghijklmnopqrstuvwxyzABCDEFGHIKLMNOPQRSTUVWXYZ01233456789"
            .charAt(var2.nextInt("abcdefghijklmnopqrstuvwxyzABCDEFGHIKLMNOPQRSTUVWXYZ01233456789".length()));
      }

      TEAM_NAME_PREFIX = "mbw_" + new String(var1);
   }

   public enum VisibilityRule {
      ALWAYS,
      NEVER,
      FOR_OTHER_TEAMS,
      FOR_OWN_TEAM;

      public int getId() {
         return this.ordinal();
      }
   }
}
