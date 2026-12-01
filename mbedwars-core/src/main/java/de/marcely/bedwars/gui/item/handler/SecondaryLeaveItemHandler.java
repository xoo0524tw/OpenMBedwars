package de.marcely.bedwars.gui.item.handler;

import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.api.game.spectator.Spectator;
import de.marcely.bedwars.api.game.spectator.SpectatorItem;
import de.marcely.bedwars.api.game.spectator.SpectatorItemHandlerType;
import org.bukkit.entity.Player;
import de.marcely.bedwars.config.Sounds;

public final class SecondaryLeaveItemHandler extends DefaultSpectatorItemHandler {
   public SecondaryLeaveItemHandler() {
      super(SpectatorItemHandlerType.LEAVE);
   }

   @Override
   public void handleUse(Spectator var1, SpectatorItem var2) {
      Player var3 = var1.getPlayer();
      Sounds.SPECTATOR_LEAVE.play(var3);
      var1.kick(KickSpectatorReason.LEAVE);
   }

   @Override
   public boolean isVisible(Spectator var1, SpectatorItem var2) {
      return var1.getReason() != SpectateReason.DEATH;
   }
}
