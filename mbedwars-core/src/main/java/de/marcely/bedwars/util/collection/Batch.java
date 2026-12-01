package de.marcely.bedwars.util.collection;

import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.CenterFormat;
import de.marcely.bedwars.tools.gui.ClickListener;
import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.gui.arenas.element.Element;
import de.marcely.bedwars.gui.arenas.SessionLayout;
import de.marcely.bedwars.message.Message;

public final class Batch {
   private final SessionLayout layout;
   private final ChestGUI gui;
   private final Player player;

   public Batch(SessionLayout var1, ChestGUI var2, Player var3) {
      this.layout = var1;
      this.gui = var2;
      this.player = var3;
   }

   public int getHeight() {
      return this.gui.getHeight();
   }

   public void setItem(ItemStack var1, int var2, int var3) {
      this.checkBounds(var2, var3);
      this.gui.setItem(var1, var2, var3);
   }

   public void setItem(ItemStack var1, int var2, int var3, ClickListener var4) {
      this.checkBounds(var2, var3);
      this.localizeItem(var1);
      this.gui.setItem(var1, var2, var3, var4);
   }

   public void setItem(GUIItem var1, int var2, int var3) {
      this.checkBounds(var2, var3);
      if (var1 != null) {
         this.localizeItem(var1.getItem());
      }

      this.gui.setItem(var1, var2, var3);
   }

   public void formatRow(int var1, CenterFormat var2, int var3, int var4) {
      this.checkBounds(var3, var1);
      this.checkBounds(var4, var1);
      this.gui.formatRow(var1, var2, var3, var4);
   }

   public void formatColumn(int var1, CenterFormat var2, int var3, int var4) {
      this.checkBounds(var1, var3);
      this.checkBounds(var1, var4);
      this.gui.formatColumn(var1, var2, var3, var4);
   }

   private void localizeItem(ItemStack var1) {
      if (var1 != null) {
         ItemBuilder var2 = ItemBuilder.of(var1);
         boolean var3 = false;
         if (!var2.isMetaless()) {
            if (var2.hasName()) {
               var2.name(Message.ofString(var2.name()).done(this.player));
               var3 = true;
            }

            if (var2.hasLore()) {
               var2.computeLoreComponents(var1x -> Message.ofString(var1x).done(this.player));
               var3 = true;
            }

            if (var3) {
               var2.build();
            }
         }
      }
   }

   private void checkBounds(int var1, int var2) {
      int var3 = this.getHeight();
      if (var1 < 0 || var1 >= 9) {
         throw new RuntimeException("x (" + var1 + ") is out of bounds. Must be between 0 and 8");
      }

      if (var2 < 0 || var2 >= var3) {
         if (var3 == 0) {
            throw new RuntimeException("y (" + var2 + ") is out of bounds. GUI is too small");
         } else if (var3 == 1) {
            throw new RuntimeException("y (" + var2 + ") is out of bounds. Must be at 0");
         } else {
            throw new RuntimeException("y (" + var2 + ") is out of bounds. Must be between 0 and " + (var3 - 1));
         }
      }
   }

   public void renderSlot(int var1, int var2) {
      int var3 = this.getHeight();
      boolean var4 = false;

      for (Element var8 : this.layout.getElements()) {
         if (var8.occupiesSlot(var1, var2, var3) && var8.renderSlot(this, var1, var2)) {
            var4 = true;
         }
      }

      if (!var4) {
         this.setItem((GUIItem)null, var1, var2);
      }
   }

   @Generated
   public ChestGUI getGui() {
      return this.gui;
   }

   @Generated
   public Player getPlayer() {
      return this.player;
   }
}
