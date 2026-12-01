package de.marcely.bedwars.api.event;

import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayout;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.gui.GUI;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ShopGUIPostProcessEvent extends Event {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Player player;
   private final ShopLayout design;
   private final ShopPage page;
   private GUI gui;

   public ShopGUIPostProcessEvent(Player var1, ShopLayout var2, ShopPage var3, @Nullable GUI var4) {
      this.player = var1;
      this.design = var2;
      this.page = var3;
      this.gui = var4;
   }

   public Player getPlayer() {
      return this.player;
   }

   public ShopLayout getLayout() {
      return this.design;
   }

   @Nullable
   public ShopPage getPage() {
      return this.page;
   }

   @Nullable
   public GUI getGUI() {
      return this.gui;
   }

   public void setGUI(@Nullable GUI var1) {
      this.gui = var1;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
