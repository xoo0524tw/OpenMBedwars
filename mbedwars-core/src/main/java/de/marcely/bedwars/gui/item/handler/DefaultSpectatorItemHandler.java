package de.marcely.bedwars.gui.item.handler;

import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.game.spectator.SpectatorItemHandler;
import de.marcely.bedwars.api.game.spectator.SpectatorItemHandlerType;
import de.marcely.bedwars.MBedwars;

public abstract class DefaultSpectatorItemHandler extends SpectatorItemHandler {
   private final SpectatorItemHandlerType type;

   public DefaultSpectatorItemHandler(SpectatorItemHandlerType var1) {
      super(var1.getId(), MBedwars.instance);
      this.type = var1;
   }

   @Override
   public SpectatorItemHandlerType getType() {
      return this.type;
   }

   public static void registerAll() {
      GameAPI.get().registerSpectatorItemHandler(new ChangeSpeedItemHandler());
      GameAPI.get().registerSpectatorItemHandler(new SecondaryLeaveItemHandler());
      GameAPI.get().registerSpectatorItemHandler(new NextRoundItemHandler());
      GameAPI.get().registerSpectatorItemHandler(new ViewPlayersItemHandler());
   }
}
