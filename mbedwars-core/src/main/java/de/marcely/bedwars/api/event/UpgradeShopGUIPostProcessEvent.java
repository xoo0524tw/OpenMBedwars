package de.marcely.bedwars.api.event;

import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayout;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.gui.GUI;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class UpgradeShopGUIPostProcessEvent extends Event {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Player player;
   private final UpgradeShopLayout layout;
   private GUI gui;

   public UpgradeShopGUIPostProcessEvent(Player var1, UpgradeShopLayout var2, @Nullable GUI var3) {
      this.player = var1;
      this.layout = var2;
      this.gui = var3;
   }

   public Player getPlayer() {
      return this.player;
   }

   public UpgradeShopLayout getLayout() {
      return this.layout;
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
