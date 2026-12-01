package de.marcely.bedwars.api.game.shop;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.Set;

public interface BuyGroup extends Cloneable {
   String getName();

   Set<Integer> getLevels();

   int getLowestLevel();

   int getHighestLevel();

   @Nullable
   Collection<? extends ShopItem> getItems(int var1);

   boolean isStacked();

   void setStacked(boolean var1);

   boolean isClone();

   BuyGroup getOriginal();

   BuyGroup clone();
}
