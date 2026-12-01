package de.marcely.bedwars.gui.arenas.element;

import de.marcely.bedwars.api.arena.picker.condition.ArenaCondition;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.VarSound;
import de.marcely.bedwars.tools.gui.GUIItem;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.LoadException;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.collection.Batch;
import de.marcely.bedwars.gui.arenas.ArenasGUILayout;

public final class ChangeLayoutButtonElement implements DynamicElement {
   public static final String ID = "changelayout-button";
   private int x;
   private int y;
   private GUIItem guiItem;
   private VarSound clickSound;
   private String layoutId;
   private boolean hasPlaceholders;
   private ArenaCondition condition;

   public String getId() {
      return "changelayout-button";
   }

   public boolean occupiesSlot(int var1, int var2, int var3) {
      return this.x == var1 && (this.y < 0 ? var3 : 0) + this.y == var2;
   }

   public void setCondition(@Nullable ArenaCondition var1) {
      this.condition = var1;
   }

   public void loadConfig(ConfigurationSection var1) {
      if (!var1.contains("x")) {
         throw new LoadException("Missing \"x\" config");
      }

      if (!var1.contains("y")) {
         throw new LoadException("Missing \"y\" config");
      }

      if (!var1.contains("item")) {
         throw new LoadException("Missing \"item\" config");
      }

      if (!var1.contains("layout")) {
         throw new LoadException("Missing \"layout\" config");
      }

      if (!var1.isInt("x")) {
         throw new LoadException("Value of \"x\" config is not an integer");
      }

      if (!var1.isInt("y")) {
         throw new LoadException("Value of \"y\" config is not an integer");
      }

      if (!var1.isString("item")) {
         throw new LoadException("Value of \"item\" config is not a string");
      }

      if (!var1.isString("layout")) {
         throw new LoadException("Value of \"layout\" config is not a string");
      }

      ItemStack var2 = ItemStackUtil.parseItemStack(var1.getString("item"));
      if (var2 != null && var2.getItemMeta() != null) {
         this.guiItem = this.createGUIItem(var2);
         this.x = var1.getInt("x");
         this.y = var1.getInt("y");
         this.layoutId = var1.getString("layout");
         this.hasPlaceholders = BukkitUtil.hasPlaceholders(var2);
         if (this.x < 0 || this.x >= 9) {
            throw new LoadException("\"x\" must be between 0 and 8");
         }

         if (this.y < -5 || this.y >= 6) {
            throw new LoadException("\"y\" must be between -5 and 5");
         }

         if (var1.contains("click-sound")) {
            try {
               this.clickSound = VarSound.parse(var1.getConfigurationSection("click-sound"));
            } catch (Exception var4) {
               throw new LoadException(var4.getMessage());
            }
         }
      } else {
         throw new LoadException("Value inside \"item\" is not a valid item");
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

   private GUIItem createGUIItem(ItemStack var1) {
      return new GUIItem(var1, (var1x, var2, var3) -> {
         Optional var4 = Registry.ARENAS_GUI_LAYOUT.get(this.layoutId);
         if (!var4.isPresent()) {
            Console.warnArenasGui("An error has occurred: There's no layout with the name \"" + this.layoutId + "\"");
         } else {
            if (this.clickSound != null) {
               this.clickSound.play(var1x);
            }

            Service.arenasGUIRenderer.openGUI(var1x, (ArenasGUILayout)var4.get(), this.condition);
         }
      });
   }

   public ChangeLayoutButtonElement copy() {
      try {
         ChangeLayoutButtonElement var1 = (ChangeLayoutButtonElement)super.clone();
         var1.guiItem = var1.createGUIItem(var1.guiItem.getItem());
         return var1;
      } catch (CloneNotSupportedException var2) {
         var2.printStackTrace();
         return null;
      }
   }

   @Override
   public DynamicElement cloneElement() {
      return this.copy();
   }
}
