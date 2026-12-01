package de.marcely.bedwars.shop.upgrade.trap;

import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.specialitem.DefaultSpecialItemUseSession;

public final class TrapUseHandler extends DefaultSpecialItemUseSession {
   public TrapUseHandler(PlayerUseSpecialItemEvent var1) {
      super(var1);
   }

   @Override
   public void handleUse(PlayerUseSpecialItemEvent var1) {
      var1.setNaturalInteractionCancelled(false);
      this.stop();
   }

   @Override
   public void handleStop() {
   }
}
