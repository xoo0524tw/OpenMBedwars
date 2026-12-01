package de.marcely.bedwars.api.game.shop;

public enum ShopOpenCause {
   DEALER,
   MINI_SHOP,
   VILLAGER,
   CHANGE_PAGE,
   REFRESH,
   COMMAND,
   API_ITEM_BUY,
   PLUGIN;

   public boolean isInitial() {
      switch (this) {
         case DEALER:
         case MINI_SHOP:
         case VILLAGER:
         case COMMAND:
         case PLUGIN:
            return true;
         case CHANGE_PAGE:
         case REFRESH:
         case API_ITEM_BUY:
         default:
            return false;
      }
   }
}
