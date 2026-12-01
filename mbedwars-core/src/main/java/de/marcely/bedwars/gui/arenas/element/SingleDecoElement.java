package de.marcely.bedwars.gui.arenas.element;

import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.ClickListener.Silent;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.core.LoadException;
import de.marcely.bedwars.util.collection.Batch;

public final class SingleDecoElement implements Element {
   public static final String ID = "single-deco";
   private int x;
   private int y;
   private GUIItem guiItem;
   private boolean hasPlaceholders;

   public String getId() {
      return "single-deco";
   }

   public boolean occupiesSlot(int var1, int var2, int var3) {
      return this.x == var1 && (this.y < 0 ? var3 : 0) + this.y == var2;
   }

   public void loadConfig(ConfigurationSection var1) {
      if (!var1.contains("x")) {
         throw new LoadException("Missing \"x\" config");
      } else if (!var1.contains("y")) {
         throw new LoadException("Missing \"y\" config");
      } else if (!var1.contains("item")) {
         throw new LoadException("Missing \"item\" config");
      } else if (!var1.isInt("x")) {
         throw new LoadException("Value of \"x\" config is not an integer");
      } else if (!var1.isInt("y")) {
         throw new LoadException("Value of \"y\" config is not an integer");
      } else if (!var1.isString("item")) {
         throw new LoadException("Value of \"item\" config is not a string");
      } else {
         ItemStack var2 = ItemStackUtil.parseItemStack(var1.getString("item"));
         if (var2 == null) {
            throw new LoadException("Value inside \"item\" is not a valid item");
         } else {
            this.guiItem = new GUIItem(var2, Silent.INSTANCE);
            this.x = var1.getInt("x");
            this.y = var1.getInt("y");
            this.hasPlaceholders = BukkitUtil.hasPlaceholders(var2);
            if (this.x < 0 || this.x >= 9) {
               throw new LoadException("\"x\" must be between 0 and 8");
            } else if (this.y < -5 || this.y >= 6) {
               throw new LoadException("\"y\" must be between -5 and 5");
            }
         }
      }
   }

   public void render(Batch var1) {
      var1.setItem(this.resolveItem(var1), this.x, (this.y < 0 ? var1.getHeight() : 0) + this.y);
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

   public SingleDecoElement copy() {
      try {
         SingleDecoElement var1 = (SingleDecoElement)super.clone();
         var1.guiItem = this.guiItem.clone();
         return var1;
      } catch (CloneNotSupportedException var2) {
         var2.printStackTrace();
         return null;
      }
   }
}
