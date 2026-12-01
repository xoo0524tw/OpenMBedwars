package de.marcely.bedwars.specialitem;

import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.api.game.specialitem.SpecialItemUseHandler;
import de.marcely.bedwars.api.game.specialitem.SpecialItemUseSession;
import java.util.function.Function;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;

public final class DefaultSpecialItemUseHandler implements SpecialItemUseHandler {
   private final Function<PlayerUseSpecialItemEvent, DefaultSpecialItemUseSession> sessionFactory;

   public DefaultSpecialItemUseHandler(Function<PlayerUseSpecialItemEvent, DefaultSpecialItemUseSession> var1) {
      this.sessionFactory = var1;
   }

   public Plugin getPlugin() {
      return MBedwars.instance;
   }

   public SpecialItemUseSession openSession(PlayerUseSpecialItemEvent var1) {
      DefaultSpecialItemUseSession var2 = this.sessionFactory.apply(var1);
      if (var2 == null) {
         return null;
      }

      try {
         var2.handleUse(var1);
      } catch (Throwable var4) {
         var4.printStackTrace();
      }

      return var2;
   }
}
