package de.marcely.bedwars.specialitem;

import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.api.game.specialitem.SpecialItemUseSession;

public abstract class DefaultSpecialItemUseSession extends SpecialItemUseSession {
   public DefaultSpecialItemUseSession(PlayerUseSpecialItemEvent var1) {
      super(var1);
   }

   public abstract void handleUse(PlayerUseSpecialItemEvent var1);
}
