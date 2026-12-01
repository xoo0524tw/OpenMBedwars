package de.marcely.bedwars.api.game.shop.price;

import de.marcely.bedwars.api.game.spawner.DropType;

public interface SpawnerItemShopPrice extends ItemShopPrice {
   DropType getDropType();

   void setDropType(DropType var1);
}
