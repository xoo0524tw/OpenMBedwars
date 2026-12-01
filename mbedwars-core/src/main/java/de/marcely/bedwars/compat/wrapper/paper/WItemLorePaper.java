package de.marcely.bedwars.compat.wrapper.paper;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import lombok.Generated;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.message.MiniComponentsUtil;
import de.marcely.bedwars.compat.wrapper.WItemLore;

public final class WItemLorePaper implements WItemLore {
   private final ItemMeta itemMeta;
   private final List<Component> loreComponents;

   public void add(String var1) {
      this.loreComponents.add(removeItalic(MiniComponentsUtil.deserialize(var1)));
   }

   public void addAll(List<String> var1) {
      for (String var3 : var1) {
         this.loreComponents.add(removeItalic(MiniComponentsUtil.deserialize(var3)));
      }
   }

   public void addEmptyLine() {
      this.loreComponents.add(Component.empty());
   }

   public void setLine(int var1, String var2) {
      if (var1 >= 0 && var1 < this.loreComponents.size()) {
         this.loreComponents.set(var1, removeItalic(MiniComponentsUtil.deserialize(var2)));
      }
   }

   public void transformLines(UnaryOperator<String> var1) {
      for (int var2 = 0; var2 < this.loreComponents.size(); var2++) {
         Component var3 = this.loreComponents.get(var2);
         Component var4 = this.transformComponent(var3, var1);
         if (var3 != var4) {
            this.loreComponents.set(var2, var4);
         }
      }
   }

   public boolean hasLore() {
      return !this.loreComponents.isEmpty();
   }

   public int size() {
      return this.loreComponents.size();
   }

   public void apply() {
      this.itemMeta.lore(this.loreComponents);
   }

   private Component transformComponent(Component var1, UnaryOperator<String> var2) {
      ArrayList var3 = new ArrayList(var1.children());
      boolean var4 = false;

      for (int var5 = 0; var5 < var3.size(); var5++) {
         Component var6 = (Component)var3.get(var5);
         Component var7 = this.transformComponent(var6, var2);
         if (var6 != var7) {
            var3.set(var5, var7);
            var4 = true;
         }
      }

      if (var1 instanceof TextComponent) {
         TextComponent var9 = (TextComponent)var1;
         String var10 = var9.content();
         String var11 = var2.apply(var10);
         if (!var10.equals(var11)) {
            Component var8 = MiniComponentsUtil.deserialize(var11);
            if (!var10.isEmpty()) {
               var1 = var9.content("");
               var4 = true;
            }

            var3.add(0, var8);
         }
      }

      if (var4) {
         var1 = var1.children(var3);
      }

      return (Component)var1;
   }

   public static WItemLore fromMeta(ItemMeta var0) {
      List var1 = var0.lore();
      return new WItemLorePaper(var0, var1 != null ? var1 : new ArrayList<>());
   }

   public static WItemLore createEmpty(ItemMeta var0) {
      return new WItemLorePaper(var0, new ArrayList<>());
   }

   private static Component removeItalic(Component var0) {
      return var0.decoration(TextDecoration.ITALIC, false);
   }

   @Generated
   private WItemLorePaper(ItemMeta var1, List<Component> var2) {
      this.itemMeta = var1;
      this.loreComponents = var2;
   }
}
