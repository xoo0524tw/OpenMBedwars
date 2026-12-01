package de.marcely.bedwars.gui.arenas.element;

import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.ClickListener.Silent;
import java.util.function.BiConsumer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.core.LoadException;
import de.marcely.bedwars.util.collection.Batch;

public final class BorderDecoElement implements Element {
   public static final String ID = "border-deco";
   private GUIItem guiItem;
   private boolean top;
   private boolean bottom;
   private boolean left;
   private boolean right;
   private boolean hasPlaceholders;

   public String getId() {
      return "border-deco";
   }

   public boolean occupiesSlot(int var1, int var2, int var3) {
      return this.left && var1 == 0 || this.right && var1 == 8 || this.top && var2 == 0 || this.bottom && var2 == var3 - 1;
   }

   public void loadConfig(ConfigurationSection var1) {
      if (!var1.contains("item")) {
         throw new LoadException("Missing \"item\" config");
      }

      if (!var1.isString("item")) {
         throw new LoadException("Value of \"item\" config is not a string");
      }

      ItemStack var2 = ItemStackUtil.parseItemStack(var1.getString("item"));
      if (var2 == null) {
         throw new LoadException("Value inside \"item\" is not a valid item");
      }

      this.guiItem = new GUIItem(var2, Silent.INSTANCE);
      this.top = getBooleanOrDefault(var1, "top", true);
      this.bottom = getBooleanOrDefault(var1, "bottom", true);
      this.left = getBooleanOrDefault(var1, "left", true);
      this.right = getBooleanOrDefault(var1, "right", true);
      this.hasPlaceholders = BukkitUtil.hasPlaceholders(var2);
   }

   public void render(Batch var1) {
      GUIItem var2 = this.resolveItem(var1);
      BiConsumer<Integer, Integer> var3 = (var2x, var3x) -> var1.setItem(var2, var2x, var3x);
      int var4 = var1.getHeight();

      for (int var5 = 0; var5 < 9; var5++) {
         if (this.top) {
            var3.accept(var5, 0);
         }

         if (this.bottom) {
            var3.accept(var5, var4 - 1);
         }
      }

      for (int var6 = 0; var6 < var4; var6++) {
         if (this.left) {
            var3.accept(0, var6);
         }

         if (this.right) {
            var3.accept(8, var6);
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

   private static boolean getBooleanOrDefault(ConfigurationSection var0, String var1, boolean var2) {
      if (!var0.contains(var1)) {
         return var2;
      } else if (!var0.isBoolean(var1)) {
         throw new LoadException("\"" + var1 + "\" is not a boolean");
      } else {
         return var0.getBoolean(var1);
      }
   }

   public BorderDecoElement copy() {
      try {
         BorderDecoElement var1 = (BorderDecoElement)super.clone();
         var1.guiItem = this.guiItem.clone();
         return var1;
      } catch (CloneNotSupportedException var2) {
         var2.printStackTrace();
         return null;
      }
   }
}
