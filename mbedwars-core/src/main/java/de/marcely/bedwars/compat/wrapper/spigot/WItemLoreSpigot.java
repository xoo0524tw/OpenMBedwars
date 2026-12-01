package de.marcely.bedwars.compat.wrapper.spigot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import lombok.Generated;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.compat.wrapper.WItemLore;

public final class WItemLoreSpigot implements WItemLore {
   private final ItemMeta itemMeta;
   private final List<String> loreLines;

   public void add(String var1) {
      this.loreLines.add(var1);
   }

   public void addAll(List<String> var1) {
      this.loreLines.addAll(var1);
   }

   public void addEmptyLine() {
      this.loreLines.add("");
   }

   public void setLine(int var1, String var2) {
      if (var1 >= 0 && var1 < this.loreLines.size()) {
         this.loreLines.set(var1, var2);
      }
   }

   public void transformLines(UnaryOperator<String> var1) {
      for (int var2 = 0; var2 < this.loreLines.size(); var2++) {
         String var3 = this.loreLines.get(var2);
         String var4 = var1.apply(var3);
         if (var3 != var4) {
            this.loreLines.set(var2, var4);
         }
      }
   }

   public boolean hasLore() {
      return !this.loreLines.isEmpty();
   }

   public int size() {
      return this.loreLines.size();
   }

   public void apply() {
      this.itemMeta.setLore(this.loreLines);
   }

   public static WItemLore fromMeta(ItemMeta var0) {
      List var1 = var0.getLore();
      return new WItemLoreSpigot(var0, var1 != null ? new ArrayList<>(var1) : new ArrayList<>());
   }

   public static WItemLore createEmpty(ItemMeta var0) {
      return new WItemLoreSpigot(var0, new ArrayList<>());
   }

   @Generated
   private WItemLoreSpigot(ItemMeta var1, List<String> var2) {
      this.itemMeta = var1;
      this.loreLines = var2;
   }
}
