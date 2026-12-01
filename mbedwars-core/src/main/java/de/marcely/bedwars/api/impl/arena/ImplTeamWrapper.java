package de.marcely.bedwars.api.impl.arena;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.unsafe.TeamWrapper;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.Validate;
import java.lang.reflect.Field;
import lombok.Generated;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.compat.material.CustomItemStack;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.nbt.value.StringValue;
import de.marcely.bedwars.util.ColorUtil;
import de.marcely.bedwars.util.Util;

public final class ImplTeamWrapper implements TeamWrapper {
   private final Team Fv;
   private ChatColor Fw;
   private net.md_5.bungee.api.ChatColor Fx;
   private DyeColor Fy;
   private Color Fz;
   private String configName;
   private String enforcedInitials;
   private String cachedInitials;

   public ImplTeamWrapper(Team var1, net.md_5.bungee.api.ChatColor var2, DyeColor var3, Color var4, Messages var5) {
      this.Fv = var1;
      this.setChatColor(var2);
      this.Fy = var3;
      this.Fz = var4;
      this.configName = "%" + var5 + "%";
      this.setEnforcedInitials(null);
   }

   public void setChatColor(net.md_5.bungee.api.ChatColor var1) {
      Validate.notNull(var1, "chatColor");
      this.Fw = ColorUtil.toBukkitChatColor(var1);
      this.Fx = var1;
   }

   public void setDyeColor(DyeColor var1) {
      Validate.notNull(var1, "dyeColor");
      this.Fy = var1;
   }

   public void setBukkitColor(Color var1) {
      Validate.notNull(var1, "color");
      this.Fz = var1;
   }

   public String getDisplayName() {
      return this.getDisplayName(null);
   }

   public String getDisplayName(CommandSender var1) {
      String var2 = Message.ofString(this.configName).done(var1);
      return !var2.isEmpty() ? Character.toUpperCase(var2.charAt(0)) + var2.substring(1) : "";
   }

   public de.marcely.bedwars.api.message.Message getNameAsMessage() {
      return Message.ofString(this.configName);
   }

   public ItemStack newItemInstance(@Nullable CommandSender var1) {
      ItemBuilder var2 = ItemBuilder.of(MaterialUtil.toItemMaterial(ConfigValue.bed_block.getMaterial()))
         .dye(this.Fy)
         .name(String.format(Util.BED_ITEM_TITLE_FORMAT, this.Fx + this.getDisplayName(var1)));
      ItemMeta var3 = var2.getInternalMeta();
      CustomItemStack.TEAM_BED.applyToMeta(var3);
      Version.getHandler().setCustomTag(var3, "team", new StringValue(this.Fv.name()));
      return var2.build();
   }

   public String getInitials() {
      return this.cachedInitials != null ? this.cachedInitials : (this.cachedInitials = this.computeInitials());
   }

   public void setEnforcedInitials(@Nullable String var1) {
      this.enforcedInitials = this.cachedInitials = var1;
   }

   public void setConfigName(String var1) {
      Validate.notNull(var1, "configName");
      this.configName = var1;
   }

   private String computeInitials() {
      String var1 = Message.ofString(this.configName).done();
      if (var1.isEmpty()) {
         return "";
      }

      StringBuilder var2 = new StringBuilder(2);
      boolean var3 = true;

      for (char var7 : var1.toCharArray()) {
         if (var7 == ' ') {
            var3 = true;
         } else if (var3) {
            var3 = false;
            var2.append(Character.toUpperCase(var7));
         }
      }

      return var2.toString();
   }

   public static void initDefaults() {
      registerWrapper(Team.YELLOW, net.md_5.bungee.api.ChatColor.YELLOW, DyeColor.YELLOW, Color.YELLOW, Messages.Color_Yellow);
      registerWrapper(Team.ORANGE, net.md_5.bungee.api.ChatColor.GOLD, DyeColor.ORANGE, Color.ORANGE, Messages.Color_Orange);
      registerWrapper(Team.RED, net.md_5.bungee.api.ChatColor.RED, DyeColor.RED, Color.RED, Messages.Color_Red);
      registerWrapper(Team.BLUE, net.md_5.bungee.api.ChatColor.BLUE, DyeColor.BLUE, Color.BLUE, Messages.Color_Blue);
      registerWrapper(Team.LIGHT_BLUE, net.md_5.bungee.api.ChatColor.AQUA, DyeColor.LIGHT_BLUE, Color.fromRGB(173, 216, 230), Messages.Color_LightBlue);
      registerWrapper(Team.CYAN, net.md_5.bungee.api.ChatColor.DARK_AQUA, DyeColor.CYAN, Color.fromRGB(0, 255, 255), Messages.Color_Cyan);
      registerWrapper(Team.LIGHT_GREEN, net.md_5.bungee.api.ChatColor.GREEN, DyeColor.LIME, Color.LIME, Messages.Color_LightGreen);
      registerWrapper(Team.GREEN, net.md_5.bungee.api.ChatColor.DARK_GREEN, DyeColor.GREEN, Color.GREEN, Messages.Color_Green);
      registerWrapper(Team.PURPLE, net.md_5.bungee.api.ChatColor.DARK_PURPLE, DyeColor.PURPLE, Color.PURPLE, Messages.Color_Purple);
      registerWrapper(Team.PINK, net.md_5.bungee.api.ChatColor.LIGHT_PURPLE, DyeColor.PINK, Color.FUCHSIA, Messages.Color_Pink);
      registerWrapper(Team.WHITE, net.md_5.bungee.api.ChatColor.WHITE, DyeColor.WHITE, Color.WHITE, Messages.Color_White);
      registerWrapper(Team.LIGHT_GRAY, net.md_5.bungee.api.ChatColor.GRAY, ColorUtil.LIGHT_GRAY_DYE, Color.SILVER, Messages.Color_LightGray);
      registerWrapper(Team.GRAY, net.md_5.bungee.api.ChatColor.DARK_GRAY, DyeColor.GRAY, Color.GRAY, Messages.Color_Gray);
      registerWrapper(Team.BROWN, net.md_5.bungee.api.ChatColor.DARK_RED, DyeColor.BROWN, Color.fromRGB(139, 69, 19), Messages.Color_Brown);
      registerWrapper(Team.BLACK, net.md_5.bungee.api.ChatColor.BLACK, DyeColor.BLACK, Color.BLACK, Messages.Color_Black);
      registerWrapper(Team.MAGENTA, net.md_5.bungee.api.ChatColor.LIGHT_PURPLE, DyeColor.MAGENTA, Color.fromRGB(195, 81, 195), Messages.Color_Magenta);
   }

   private static void registerWrapper(Team var0, net.md_5.bungee.api.ChatColor var1, DyeColor var2, Color var3, Messages var4) {
      try {
         Field var5 = Team.class.getDeclaredField("wrapper");
         var5.setAccessible(true);
         var5.set(var0, new ImplTeamWrapper(var0, var1, var2, var3, var4));
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   @Generated
   public ChatColor getBukkitChatColor() {
      return this.Fw;
   }

   @Generated
   public net.md_5.bungee.api.ChatColor getChatColor() {
      return this.Fx;
   }

   @Generated
   public DyeColor getDyeColor() {
      return this.Fy;
   }

   @Generated
   public Color getBukkitColor() {
      return this.Fz;
   }

   @Generated
   public String getConfigName() {
      return this.configName;
   }

   @Generated
   public String getEnforcedInitials() {
      return this.enforcedInitials;
   }
}
