package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.gui.VillagerOffer;
import de.marcely.bedwars.tools.gui.type.VillagerGUI;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class PlayerTradeVillagerGUIEvent extends PlayerEvent implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final VillagerGUI gui;
   private final Inventory inventory;
   private final VillagerOffer offer;
   private final ItemStack givenResult;
   private final ItemStack givenPrice1;
   private final ItemStack givenPrice2;
   private final boolean isShiftClick;
   private final boolean isLeftClick;
   private boolean cancelled = false;

   public PlayerTradeVillagerGUIEvent(
      Player var1, VillagerGUI var2, Inventory var3, VillagerOffer var4, ItemStack var5, ItemStack var6, @Nullable ItemStack var7, boolean var8, boolean var9
   ) {
      super(var1);
      Validate.notNull(var1, "who");
      Validate.notNull(var2, "gui");
      Validate.notNull(var3, "inv");
      Validate.notNull(var4, "offer");
      Validate.notNull(var5, "givenResult");
      Validate.notNull(var6, "givenPrice1");
      this.gui = var2;
      this.inventory = var3;
      this.offer = var4;
      this.givenResult = var5;
      this.givenPrice1 = var6;
      this.givenPrice2 = var7;
      this.isShiftClick = var8;
      this.isLeftClick = var9;
   }

   public VillagerGUI getGUI() {
      return this.gui;
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public VillagerOffer getOffer() {
      return this.offer;
   }

   public ItemStack getGivenResult() {
      return this.givenResult.clone();
   }

   public ItemStack getFirstGivenPrice() {
      return this.givenPrice1.clone();
   }

   @Nullable
   public ItemStack getSecondGivenPrice() {
      return this.givenPrice2 != null ? this.givenPrice2.clone() : null;
   }

   public boolean isShiftClick() {
      return this.isShiftClick;
   }

   public boolean isLeftClick() {
      return this.isLeftClick;
   }

   public boolean isRightClick() {
      return !this.isLeftClick;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   @Generated
   public boolean isCancelled() {
      return this.cancelled;
   }

   @Generated
   public void setCancelled(boolean var1) {
      this.cancelled = var1;
   }
}
