package de.marcely.bedwars.api.game.shop.product;

public interface CommandShopProduct extends ShopProduct {
   String getCommand();

   void setCommand(String var1);

   boolean isAsConsole();

   void setAsConsole(boolean var1);
}
