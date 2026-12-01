package de.marcely.bedwars.gui.arenas.element;

import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.ClickListener.Silent;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.core.LoadException;
import de.marcely.bedwars.util.collection.Batch;

public final class FillDecoElement implements Element {
   public static final String ID = "fill-deco";
   private GUIItem guiItem;
   private boolean hasPlaceholders;

   public String getId() {
      return "fill-deco";
   }

   public boolean occupiesSlot(int var1, int var2, int var3) {
      return true;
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
      this.hasPlaceholders = BukkitUtil.hasPlaceholders(var2);
   }

   public void render(Batch var1) {
      GUIItem var2 = this.resolveItem(var1);

      for (int var3 = 0; var3 < 9; var3++) {
         for (int var4 = 0; var4 < var1.getHeight(); var4++) {
            var1.setItem(var2, var3, var4);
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

   public FillDecoElement copy() {
      try {
         FillDecoElement var1 = (FillDecoElement)super.clone();
         var1.guiItem = this.guiItem.clone();
         return var1;
      } catch (CloneNotSupportedException var2) {
         var2.printStackTrace();
         return null;
      }
   }
}
