package de.marcely.bedwars.api.game.shop.product;

import de.marcely.bedwars.api.game.spawner.DropType;

public interface SpawnerItemShopProduct extends ItemShopProduct {
   DropType getDropType();

   void setDropType(DropType var1);
}
