package de.marcely.bedwars.tools.gui;

import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.apache.commons.lang.mutable.MutableInt;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ScrollableItems {
   private static final Consumer<Player> DEF_PAGE_CHANGE = var0 -> BedwarsAPILayer.INSTANCE.playSetupGuiClickSwitchSound(var0);
   private final ChestGUI gui;
   private final int minX;
   private final int maxX;
   private final int minY;
   private final int maxY;
   private final int size;
   private final List<GUIItem> items = new ArrayList<>();
   private boolean autoRedraw = false;
   private GUIItem prevPageItem;
   private GUIItem nextPageItem;
   private int currentPage;
   private Consumer<Player> pageChangeListener = DEF_PAGE_CHANGE;

   public ScrollableItems(ChestGUI var1, int var2, int var3, int var4, int var5) {
      Validate.notNull(var1, "gui");
      Validate.isTrue(var2 >= 0, "minX must be >= 0");
      Validate.isTrue(var4 >= 0, "minY must be >= 0");
      Validate.isTrue(var3 <= 8, "maxX must be <= 8");
      Validate.isTrue(var5 <= 5, "maxY must be <= 5");
      Validate.isTrue(var2 <= var3, "minX must be <= maxX");
      Validate.isTrue(var4 <= var5, "minY must be <= maxY");
      this.gui = var1;
      this.minX = var2;
      this.maxX = var3;
      this.minY = var4;
      this.maxY = var5;
      this.size = (var3 - var2 + 1) * (var5 - var4 + 1);
      Validate.isTrue(this.size > 2, "The defined area must be big enough to at least show one item and the page change buttons");
   }

   public void addItem(GUIItem var1) {
      Validate.notNull(var1, "item");
      this.items.add(var1);
      this.attemptDraw();
   }

   public void setItems(List<GUIItem> var1) {
      Validate.notNull(var1, "items");
      this.items.clear();
      this.items.addAll(var1);
      this.attemptDraw();
   }

   public List<GUIItem> getItems() {
      return this.items;
   }

   public int getMaxPages() {
      int var1 = this.items.size();
      return var1 == 0 ? 1 : Math.max(1, (var1 + this.size - 5) / (this.size - 2));
   }

   public void setCurrentPage(int var1) {
      var1 = Math.max(Math.min(var1, this.getMaxPages() - 1), 0);
      if (this.currentPage != var1) {
         this.currentPage = var1;
         this.attemptDraw();
      }
   }

   public int getCurrentPage() {
      return this.currentPage;
   }

   public void setPrevPageItem(ItemStack var1) {
      Validate.notNull(var1, "is");
      this.prevPageItem = new GUIItem(var1, (var1x, var2, var3) -> {
         this.setCurrentPage(this.currentPage - 1);
         if (this.pageChangeListener != null) {
            this.pageChangeListener.accept(var1x);
         }
      });
      this.attemptDraw();
   }

   public void setNextPageItem(ItemStack var1) {
      Validate.notNull(var1, "is");
      this.nextPageItem = new GUIItem(var1, (var1x, var2, var3) -> {
         this.setCurrentPage(this.currentPage + 1);
         if (this.pageChangeListener != null) {
            this.pageChangeListener.accept(var1x);
         }
      });
      this.attemptDraw();
   }

   public void setPageChangeListener(@Nullable Consumer<Player> var1) {
      this.pageChangeListener = var1;
   }

   public void setDefaultPageChangeItems(@Nullable Player var1) {
      this.setPrevPageItem(ItemBuilder.of(Material.ARROW).name(ChatColor.WHITE + Message.buildByKey("SetupGUI_PrevPage").done(var1)).build());
      this.setNextPageItem(ItemBuilder.of(Material.ARROW).name(ChatColor.WHITE + Message.buildByKey("SetupGUI_NextPage").done(var1)).build());
   }

   private void attemptDraw() {
      if (this.autoRedraw) {
         this.draw();
      }
   }

   public void draw() {
      MutableInt var1 = new MutableInt(this.minX);
      MutableInt var2 = new MutableInt(this.minY);
      Consumer<GUIItem> var3 = var3x -> {
         this.gui.setItem(var3x, var1.intValue(), var2.intValue());
         var1.increment();
         if (var1.intValue() > this.maxX) {
            var1.setValue(this.minX);
            var2.increment();
         }
      };
      if (this.nextPageItem != null && this.prevPageItem != null) {
         if (this.currentPage > 0) {
            var3.accept(this.prevPageItem);
         }

         int var4 = this.getMaxPages();
         boolean var5 = var4 > this.currentPage + 1;
         int var6 = this.currentPage * (this.size - 1) - Math.max(0, this.currentPage - 1);
         boolean var7 = false;

         for (int var8 = var6; var8 < this.items.size(); var8++) {
            var7 = var1.intValue() == this.maxX && var2.intValue() == this.maxY;
            if (var5 && var7) {
               break;
            }

            var3.accept(this.items.get(var8));
            if (var7) {
               break;
            }
         }

         if (var5) {
            var3.accept(this.nextPageItem);
         } else if (!var7) {
            do {
               var7 = var1.intValue() == this.maxX && var2.intValue() == this.maxY;
               var3.accept(null);
            } while (!var7);
         }

         this.autoRedraw = true;
      } else {
         throw new IllegalStateException("Missing prev / next page items");
      }
   }

   public void disableRedraw() {
      this.autoRedraw = false;
   }
}
