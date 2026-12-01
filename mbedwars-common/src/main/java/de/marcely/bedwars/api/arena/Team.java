package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.api.unsafe.TeamWrapper;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;

public enum Team {
   YELLOW,
   ORANGE,
   RED,
   BLUE,
   LIGHT_BLUE,
   CYAN,
   LIGHT_GREEN,
   GREEN,
   PURPLE,
   PINK,
   WHITE,
   LIGHT_GRAY,
   GRAY,
   BROWN,
   BLACK,
   MAGENTA;

   public static Team[] VALUES = values();
   public final TeamWrapper wrapper = null;

   public ChatColor getBungeeChatColor() {
      return this.wrapper.getChatColor();
   }

   public void setBungeeChatColor(ChatColor var1) {
      this.wrapper.setChatColor(var1);
   }

   public DyeColor getDyeColor() {
      return this.wrapper.getDyeColor();
   }

   public void setDyeColor(DyeColor var1) {
      this.wrapper.setDyeColor(var1);
   }

   public Color getBukkitColor() {
      return this.wrapper.getBukkitColor();
   }

   public void setBukkitColor(Color var1) {
      this.wrapper.setBukkitColor(var1);
   }

   public String getInitials() {
      return this.wrapper.getInitials();
   }

   public void setEnforcedInitials(@Nullable String var1) {
      this.wrapper.setEnforcedInitials(var1);
   }

   @Nullable
   public String getEnforcedInitials() {
      return this.wrapper.getEnforcedInitials();
   }

   public String getDisplayName() {
      return this.getDisplayName(null);
   }

   public String getDisplayName(@Nullable CommandSender var1) {
      return this.wrapper.getDisplayName(var1);
   }

   public Message getNameAsMessage() {
      return this.wrapper.getNameAsMessage();
   }

   public void setConfigName(String var1) {
      this.wrapper.setConfigName(var1);
   }

   public String getConfigName() {
      return this.wrapper.getConfigName();
   }

   public ItemStack newItemInstance() {
      return this.newItemInstance(null);
   }

   public ItemStack newItemInstance(@Nullable CommandSender var1) {
      return this.wrapper.newItemInstance(var1);
   }

   public boolean isHidden() {
      return this == MAGENTA;
   }

   @Nullable
   public static Team getByName(String var0) {
      return BedwarsAPILayer.INSTANCE.getTeamByName(var0);
   }
}
