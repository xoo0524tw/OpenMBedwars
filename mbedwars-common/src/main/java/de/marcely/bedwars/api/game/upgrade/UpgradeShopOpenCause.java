package de.marcely.bedwars.api.game.upgrade;

public enum UpgradeShopOpenCause {
   UPGRADE_DEALER,
   REFRESH,
   COMMAND,
   PLUGIN;

   public boolean isInitial() {
      switch (this) {
         case UPGRADE_DEALER:
         case COMMAND:
         case PLUGIN:
            return true;
         case REFRESH:
         default:
            return false;
      }
   }
}
