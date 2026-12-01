package de.marcely.bedwars.gui.arenas.element;

import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.ClickListener.Silent;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.core.LoadException;
import de.marcely.bedwars.util.collection.Batch;

public final class AreaDecoElement implements Element {
   public static final String ID = "area-deco";
   private int minX;
   private int minY;
   private int maxX;
   private int maxY;
   private GUIItem guiItem;
   private boolean hasPlaceholders;

   public String getId() {
      return "area-deco";
   }

   public boolean occupiesSlot(int var1, int var2, int var3) {
      if (var1 >= this.minX && var1 <= this.maxX) {
         int var4 = (this.minY < 0 ? var3 : 0) + this.minY;
         int var5 = (this.maxY < 0 ? var3 : 0) + this.maxY;
         return var2 >= var4 && var2 <= var5;
      } else {
         return false;
      }
   }

   public void loadConfig(ConfigurationSection var1) {
      if (!var1.contains("x1")) {
         throw new LoadException("Missing \"x1\" config");
      }

      if (!var1.contains("y1")) {
         throw new LoadException("Missing \"y1\" config");
      }

      if (!var1.contains("x2")) {
         throw new LoadException("Missing \"x2\" config");
      }

      if (!var1.contains("y2")) {
         throw new LoadException("Missing \"y2\" config");
      }

      if (!var1.contains("item")) {
         throw new LoadException("Missing \"item\" config");
      }

      if (!var1.isInt("x1")) {
         throw new LoadException("Value of \"x1\" config is not an integer");
      }

      if (!var1.isInt("y1")) {
         throw new LoadException("Value of \"y1\" config is not an integer");
      }

      if (!var1.isInt("x2")) {
         throw new LoadException("Value of \"x2\" config is not an integer");
      }

      if (!var1.isInt("y2")) {
         throw new LoadException("Value of \"y2\" config is not an integer");
      }

      if (!var1.isString("item")) {
         throw new LoadException("Value of \"item\" config is not a string");
      }

      ItemStack var2 = ItemStackUtil.parseItemStack(var1.getString("item"));
      if (var2 == null) {
         throw new LoadException("Value inside \"item\" is not a valid item");
      }

      this.guiItem = new GUIItem(var2, Silent.INSTANCE);
      this.hasPlaceholders = BukkitUtil.hasPlaceholders(var2);
      int var3 = var1.getInt("x1");
      int var4 = var1.getInt("y1");
      int var5 = var1.getInt("x2");
      int var6 = var1.getInt("y2");
      if (var3 < 0 || var3 >= 9) {
         throw new LoadException("\"x\" must be between 0 and 8");
      }

      if (var4 < -5 || var4 >= 6) {
         throw new LoadException("\"y\" must be between -5 and 5");
      }

      if (var5 < 0 || var5 >= 9) {
         throw new LoadException("\"x\" must be between 0 and 8");
      }

      if (var6 >= -5 && var6 < 6) {
         this.minX = Math.min(var3, var5);
         this.minY = Math.min(var4, var6);
         this.maxX = Math.max(var3, var5);
         this.maxY = Math.max(var4, var6);
      } else {
         throw new LoadException("\"y\" must be between -5 and 5");
      }
   }

   public void render(Batch var1) {
      GUIItem var2 = this.resolveItem(var1);
      int var3 = var1.getHeight();
      int var4 = (this.minY < 0 ? var3 : 0) + this.minY;
      int var5 = (this.maxY < 0 ? var3 : 0) + this.maxY;

      for (int var6 = this.minX; var6 <= this.maxX; var6++) {
         for (int var7 = var4; var7 <= var5; var7++) {
            var1.setItem(var2, var6, var7);
         }
      }
   }

   public boolean renderSlot(Batch var1, int var2, int var3) {
      var1.setItem(this.resolveItem(var1), var2, var3);
      return true;
   }

   private GUIItem resolveItem(Batch var1) {
      if (this.hasPlaceholders) {
         ItemStack var2 = this.guiItem.getItem().clone();
         return new GUIItem(BukkitUtil.replacePlaceholders(var2, var1.getPlayer()), this.guiItem.getListener());
      } else {
         return this.guiItem;
      }
   }

   public AreaDecoElement copy() {
      try {
         AreaDecoElement var1 = (AreaDecoElement)super.clone();
         var1.guiItem = this.guiItem.clone();
         return var1;
      } catch (CloneNotSupportedException var2) {
         var2.printStackTrace();
         return null;
      }
   }
}
