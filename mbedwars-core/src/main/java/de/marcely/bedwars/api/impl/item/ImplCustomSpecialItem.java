package de.marcely.bedwars.api.impl.item;

import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.game.specialitem.DeadSpecialItemUseHandler;
import de.marcely.bedwars.api.game.specialitem.SpecialItem;
import de.marcely.bedwars.api.game.specialitem.SpecialItemType;
import de.marcely.bedwars.api.game.specialitem.SpecialItemUseHandler;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import lombok.Generated;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.compat.material.CustomItemStack;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.nbt.value.StringValue;

public final class ImplCustomSpecialItem implements SpecialItem {
   private final SpecialItemType Fk;
   private final String Fl;
   private final Message Fm;
   private final Plugin Fn;
   private final ItemStack Fo;
   private final ItemStack Fp;
   private SpecialItemUseHandler handler = DeadSpecialItemUseHandler.INSTANCE;

   public ImplCustomSpecialItem(SpecialItemType var1, String var2, Plugin var3, String var4, ItemStack var5) {
      this.Fk = var1;
      this.Fl = var2;
      this.Fn = var3;
      this.Fm = Message.ofString(var4);
      this.Fo = var5;
      this.Fp = tagItemStack(var5.clone(), var2);
   }

   public ItemStack getItemStack() {
      return this.Fp.clone();
   }

   public ItemStack getOriginalItemStack() {
      return this.Fo.clone();
   }

   public boolean isSpecialItem(ItemStack var1) {
      Validate.notNull(var1, "itemStack");
      return var1.getType() == this.Fp.getType() && GameAPI.get().getSpecialItem(var1) == this;
   }

   public String getName(@Nullable CommandSender var1) {
      return this.Fm.done(var1, false);
   }

   public void setHandler(SpecialItemUseHandler var1) {
      Validate.notNull(var1, "handler");
      this.handler = var1;
   }

   public static void tagItemMeta(ItemMeta var0, String var1) {
      CustomItemStack.SPECIAL_ITEM.applyToMeta(var0);
      Version.getHandler().setCustomTag(var0, "id", new StringValue(var1));
   }

   public static ItemStack tagItemStack(ItemStack var0, String var1) {
      ItemMeta var2 = var0.getItemMeta();
      tagItemMeta(var2, var1);
      var0.setItemMeta(var2);
      return var0;
   }

   @Generated
   public SpecialItemType getType() {
      return this.Fk;
   }

   @Generated
   public String getId() {
      return this.Fl;
   }

   @Generated
   public Plugin getPlugin() {
      return this.Fn;
   }

   @Generated
   public SpecialItemUseHandler getHandler() {
      return this.handler;
   }
}
