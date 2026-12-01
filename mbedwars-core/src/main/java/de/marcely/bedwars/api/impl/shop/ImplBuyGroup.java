package de.marcely.bedwars.api.impl.shop;

import de.marcely.bedwars.api.game.shop.BuyGroup;
import de.marcely.bedwars.api.game.shop.ShopItem;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.Generated;
import de.marcely.bedwars.util.FastUtil;

public final class ImplBuyGroup implements BuyGroup, Cloneable {
   private final String name;
   public Map<Integer, List<ImplShopItem>> levels = FastUtil.newLinkedIntMap();
   private boolean stacked = false;
   private ImplBuyGroup original;

   public ImplBuyGroup(String var1) {
      this.name = var1;
   }

   public String getName() {
      return this.name;
   }

   public Set<Integer> getLevels() {
      return this.levels.keySet();
   }

   public int getLowestLevel() {
      return this.levels.keySet().iterator().next();
   }

   public int getHighestLevel() {
      return this.levels.keySet().stream().max(Integer::compareTo).orElse(0);
   }

   public Collection<? extends ShopItem> getItems(int var1) {
      return this.levels.get(var1);
   }

   public boolean isClone() {
      return this.original != null;
   }

   @Override
   public BuyGroup getOriginal() {
      return this.getOriginalImpl();
   }

   public ImplBuyGroup getOriginalImpl() {
      return this.original != null ? this.original.getOriginalImpl() : this;
   }

   @Override
   public BuyGroup clone() {
      return this.cloneImpl();
   }

   public ImplBuyGroup cloneImpl() {
      try {
         ImplBuyGroup var1 = (ImplBuyGroup)super.clone();
         var1.original = this.getOriginalImpl();
         return var1;
      } catch (CloneNotSupportedException var2) {
         var2.printStackTrace();
         return null;
      }
   }

   public void freeze() {
      if (this.levels.isEmpty()) {
         this.levels.put(0, Collections.emptyList());
      } else {
         this.levels.replaceAll((var0, var1) -> Collections.unmodifiableList((List<? extends ImplShopItem>)var1));
      }

      this.levels = Collections.unmodifiableMap(this.levels);
   }

   @Generated
   public boolean isStacked() {
      return this.stacked;
   }

   @Generated
   public void setStacked(boolean var1) {
      this.stacked = var1;
   }
}
