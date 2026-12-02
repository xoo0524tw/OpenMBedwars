package de.marcely.bedwars.tools.gui;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.gui.ClickListener.Silent;
import org.bukkit.inventory.ItemStack;

public interface ClickableGUI extends GUI {
   int getWidth();

   int getHeight();

   default int getSize() {
      return this.getWidth() * this.getHeight();
   }

   void setItem(GUIItem var1, int var2);

   @Nullable
   GUIItem getItem(int var1);

   void fill(GUIItem var1);

   void fillSpace(GUIItem var1);

   default void fill(ItemStack var1) {
      this.fill(new GUIItem(var1, Silent.INSTANCE));
   }

   default void fill(ItemStack var1, ClickListener var2) {
      this.fill(new GUIItem(var1, var2));
   }

   default void fillSpace(ItemStack var1) {
      this.fillSpace(new GUIItem(var1, Silent.INSTANCE));
   }

   default void fillSpace(ItemStack var1, ClickListener var2) {
      this.fillSpace(new GUIItem(var1, var2));
   }

   default void setItem(GUIItem var1, int var2, int var3) {
      this.setItem(var1, this.calcSlot(var2, var3));
   }

   default void setItem(ItemStack var1, int var2, ClickListener var3) {
      this.setItem(var1 != null ? new GUIItem(var1, var3) : null, var2);
   }

   default void setItem(ItemStack var1, int var2, int var3, ClickListener var4) {
      this.setItem(var1, this.calcSlot(var2, var3), var4);
   }

   default void setItem(ItemStack var1, int var2) {
      this.setItem(var1 != null ? new GUIItem(var1, Silent.INSTANCE) : null, var2);
   }

   default void setItem(ItemStack var1, int var2, int var3) {
      this.setItem(var1, this.calcSlot(var2, var3));
   }

   @Nullable
   default GUIItem getItem(int var1, int var2) {
      return this.getItem(this.calcSlot(var1, var2));
   }

   int getNextSpace(@Nullable AddItemCondition var1);

   default int getNextSpace() {
      return this.getNextSpace(null);
   }

   default int addItem(GUIItem var1, @Nullable AddItemCondition var2) {
      int var3 = this.getNextSpace(var2);
      if (var3 != -1) {
         this.setItem(var1, var3);
      }

      return var3;
   }

   default int addItem(GUIItem var1) {
      return this.addItem(var1, null);
   }

   default int addItem(ItemStack var1, ClickListener var2, @Nullable AddItemCondition var3) {
      return this.addItem(new GUIItem(var1, var2), var3);
   }

   default int addItem(ItemStack var1, ClickListener var2) {
      return this.addItem(new GUIItem(var1, var2), null);
   }

   default int addItem(ItemStack var1, @Nullable AddItemCondition var2) {
      return this.addItem(new GUIItem(var1, Silent.INSTANCE), var2);
   }

   default int addItem(ItemStack var1) {
      return this.addItem(new GUIItem(var1, Silent.INSTANCE), null);
   }

   default void formatRow(int var1, CenterFormat var2, int var3, int var4) {
      if (++var4 - var3 > 0) {
         GUIItem[] var5 = new GUIItem[var4 - var3];
         int var6 = 0;

         for (int var7 = 0; var7 < var5.length; var7++) {
            int var8 = var3 + var7;
            if ((var5[var7] = this.getItem(var8, var1)) != null) {
               this.setItem((GUIItem)null, var8, var1);
               var6++;
            }
         }

         int var11 = 0;

         for (int var12 = 0; var12 < var5.length; var12++) {
            GUIItem var9 = var5[var12];
            if (var9 != null) {
               this.setItem(var9, var2.calculate(var11++, var6, var3, var4), var1);
            }
         }
      }
   }

   default void formatRow(int var1, CenterFormat var2) {
      this.formatRow(var1, var2, 0, this.getWidth() - 1);
   }

   default void formatColumn(int var1, CenterFormat var2, int var3, int var4) {
      if (++var4 - var3 > 0) {
         GUIItem[] var5 = new GUIItem[var4 - var3];
         int var6 = 0;

         for (int var7 = 0; var7 < var5.length; var7++) {
            int var8 = var3 + var7;
            if ((var5[var7] = this.getItem(var1, var8)) != null) {
               this.setItem((GUIItem)null, var1, var8);
               var6++;
            }
         }

         int var13 = 0;

         for (GUIItem var11 : var5) {
            if (var11 != null) {
               this.setItem(var11, var1, var2.calculate(var13++, var6, var3, var4));
            }
         }
      }
   }

   default void formatColumn(int var1, CenterFormat var2) {
      this.formatColumn(var1, var2, 0, this.getHeight() - 1);
   }

   default void formatAnyRow(CenterFormat var1, int var2, int var3) {
      for (int var4 = 0; var4 < this.getHeight(); var4++) {
         this.formatRow(var4, var1, var2, var3);
      }
   }

   default void formatAnyColumn(CenterFormat var1, int var2, int var3) {
      for (int var4 = 0; var4 < this.getWidth(); var4++) {
         this.formatColumn(var4, var1, var2, var3);
      }
   }

   default void formatAnyRow(CenterFormat var1) {
      for (int var2 = 0; var2 < this.getHeight(); var2++) {
         this.formatRow(var2, var1);
      }
   }

   default void formatAnyColumn(CenterFormat var1) {
      for (int var2 = 0; var2 < this.getWidth(); var2++) {
         this.formatColumn(var2, var1);
      }
   }

   default int calcSlot(int var1, int var2) {
      return var2 * this.getWidth() + var1;
   }
}
