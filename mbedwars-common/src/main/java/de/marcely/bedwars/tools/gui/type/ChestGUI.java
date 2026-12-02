package de.marcely.bedwars.tools.gui.type;

import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.gui.AddItemCondition;
import de.marcely.bedwars.tools.gui.ClickableGUI;
import de.marcely.bedwars.tools.gui.GUIItem;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class ChestGUI implements ClickableGUI {
   private final List<Consumer<Player>> closeListeners = new ArrayList<>();
   private Inventory inv;
   private GUIItem[] items;
   private boolean ignoresCancelEvent = false;
   private String title;

   public ChestGUI() {
      this(1, "");
   }

   public ChestGUI(int var1) {
      this(var1, "");
   }

   public ChestGUI(String var1) {
      this(1, var1);
   }

   public ChestGUI(int var1, String var2) {
      Validate.notNull(var2, "title");
      var1 = Math.max(1, Math.min(6, var1));
      this.inv = Bukkit.createInventory(null, var1 * 9, this.title = var2);
      this.items = new GUIItem[var1 * 9];
   }

   public void open(Player var1) {
      var1.openInventory(this.inv);
      BedwarsAPILayer.INSTANCE.open(this, var1);
   }

   public void closeAll() {
      List var1 = this.inv.getViewers();

      for (int var2 = var1.size() - 1; var2 >= 0; var2--) {
         ((HumanEntity)var1.get(var2)).closeInventory();
      }
   }

   public void setTitle(String var1) {
      Validate.notNull(var1, "title");
      if (!var1.equals(this.title)) {
         Inventory var2 = this.inv;
         ArrayList var3 = new ArrayList(var2.getViewers());
         this.inv = Bukkit.createInventory(null, var2.getSize(), this.title = var1);
         this.inv.setContents(var2.getContents());
         this.ignoresCancelEvent = true;
         var3.forEach(var1x -> ((HumanEntity)var1x).openInventory(this.inv));
         this.ignoresCancelEvent = false;
      }
   }

   public String getTitle() {
      return this.title;
   }

   public boolean areItemsMoveable() {
      return false;
   }

   public boolean ignoresCancelEvent() {
      return this.ignoresCancelEvent;
   }

   public Collection<Player> getPlayers() {
      return this.inv.getViewers().stream().map(var0 -> (Player)var0).collect(Collectors.toList());
   }

   public boolean hasOpen(Player var1) {
      Validate.notNull(var1, "player");
      return this.inv.getViewers().contains(var1);
   }

   public boolean addCloseListener(Consumer<Player> var1) {
      Validate.notNull(var1, "callback");
      return this.closeListeners.contains(var1) ? false : this.closeListeners.add(var1);
   }

   public boolean removeCloseListener(Consumer<Player> var1) {
      Validate.notNull(var1, "callback");
      return this.closeListeners.remove(var1);
   }

   public int getWidth() {
      return 9;
   }

   public int getHeight() {
      return this.inv.getSize() / 9;
   }

   public void setItem(GUIItem var1, int var2) {
      this.items[var2] = var1;
      this.inv.setItem(var2, var1 != null ? var1.getItem() : null);
   }

   @Nullable
   public GUIItem getItem(int var1) {
      return this.items[var1];
   }

   public void setHeight(int var1) {
      if (this.getHeight() != var1) {
         Inventory var2 = this.inv;
         ArrayList var3 = new ArrayList(var2.getViewers());
         GUIItem[] var4 = this.items;
         this.inv = Bukkit.createInventory(null, 9 * var1, this.getTitle());
         this.items = new GUIItem[9 * var1];
         this.inv.setContents(Arrays.copyOfRange(var2.getContents(), 0, Math.min(var4.length, this.items.length)));
         System.arraycopy(var4, 0, this.items, 0, Math.min(var4.length, this.items.length));
         this.ignoresCancelEvent = true;
         var3.forEach(var1x -> ((HumanEntity)var1x).openInventory(this.inv));
         this.ignoresCancelEvent = false;
      }
   }

   public void clear() {
      Arrays.fill(this.items, null);
      this.inv.setContents(new ItemStack[0]);
   }

   public void fill(GUIItem var1) {
      for (int var2 = 0; var2 < this.items.length; var2++) {
         this.setItem(var1, var2);
      }
   }

   public void fillSpace(GUIItem var1) {
      for (int var2 = 0; var2 < this.items.length; var2++) {
         if (this.items[var2] == null) {
            this.setItem(var1, var2);
         }
      }
   }

   public int getNextSpace(@Nullable AddItemCondition var1) {
      int var2 = 0;
      int var3 = 8;
      int var4 = 0;
      int var5 = 5;
      if (var1 != null) {
         int[] var6 = var1.getParameters();
         var2 = var6[0];
         var3 = var6[1];
         var4 = var6[2];
         var5 = var6[3];
      }

      int var11 = var5 * 9 + var3;
      int var7 = var4 * 9 + var2 - 1;

      while (++var7 <= var11) {
         boolean var8 = false;

         do {
            int var9 = var7 % 9;
            int var10 = var7 / 9;
            var8 = false;
            if (var9 > var3) {
               var7 = (var10 + 1) * 9 + var2;
               var8 = true;
            }

            if (var10 > var5) {
               return -1;
            }
         } while (var8);

         if (var7 >= this.items.length) {
            return -1;
         }

         if (this.items[var7] == null) {
            return var7;
         }
      }

      return -1;
   }

   public int addItem(GUIItem var1, @Nullable AddItemCondition var2) {
      int var3 = -1;

      while ((var3 = ClickableGUI.super.addItem(var1, var2)) == -1 && this.getHeight() <= 5) {
         this.setHeight(this.getHeight() + 1);
      }

      return var3;
   }

   public boolean mergeFrom(ChestGUI var1, boolean var2) {
      Validate.notNull(var1, "gui");
      if (this == var1) {
         return true;
      }

      if (!this.title.equals(var1.title) || var1.getHeight() != this.getHeight()) {
         if (!var2) {
            return false;
         }

         this.setTitle(var1.getTitle());
         this.setHeight(var1.getHeight());
      }

      for (int var3 = 0; var3 < this.items.length; var3++) {
         this.setItem(var1.getItem(var3), var3);
      }

      return true;
   }

   @Generated
   public List<Consumer<Player>> getCloseListeners() {
      return this.closeListeners;
   }
}
