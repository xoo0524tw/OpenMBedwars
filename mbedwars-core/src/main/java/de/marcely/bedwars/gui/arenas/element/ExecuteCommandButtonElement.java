package de.marcely.bedwars.gui.arenas.element;

import de.marcely.bedwars.tools.VarSound;
import de.marcely.bedwars.tools.gui.GUIItem;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.core.LoadException;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.util.collection.Batch;

public final class ExecuteCommandButtonElement implements Element {
   public static final String ID = "executecommand-button";
   private int x;
   private int y;
   private GUIItem guiItem;
   private String command;
   private VarSound clickSound;
   private boolean asConsole;
   private boolean closeInventory;
   private boolean hasPlaceholders;

   public String getId() {
      return "executecommand-button";
   }

   public boolean occupiesSlot(int var1, int var2, int var3) {
      return this.x == var1 && (this.y < 0 ? var3 : 0) + this.y == var2;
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

      if (!var1.contains("command")) {
         throw new LoadException("Missing \"command\" config");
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

      if (!var1.isString("command")) {
         throw new LoadException("Value of \"command\" config is not a string");
      }

      ItemStack var2 = ItemStackUtil.parseItemStack(var1.getString("item"));
      if (var2 != null && var2.getItemMeta() != null) {
         this.guiItem = new GUIItem(var2, (var1x, var2x, var3) -> {
            if (this.closeInventory) {
               var1x.closeInventory();
            }

            if (this.clickSound != null) {
               this.clickSound.play(var1x);
            }

            if (!this.command.isEmpty()) {
               String var4x = PlaceholderReplacer.of(this.command).set("player", var1x.getName()).set("playeruuid", () -> var1x.getUniqueId().toString()).done();
               Bukkit.dispatchCommand((CommandSender)(this.asConsole ? Bukkit.getConsoleSender() : var1x), var4x);
            }
         });
         this.x = var1.getInt("x");
         this.y = var1.getInt("y");
         this.command = var1.getString("command");
         this.asConsole = var1.getBoolean("as-console");
         this.closeInventory = var1.getBoolean("close-inventory", false);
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

   public ExecuteCommandButtonElement copy() {
      try {
         ExecuteCommandButtonElement var1 = (ExecuteCommandButtonElement)super.clone();
         var1.guiItem = this.guiItem.clone();
         return var1;
      } catch (CloneNotSupportedException var2) {
         var2.printStackTrace();
         return null;
      }
   }
}
