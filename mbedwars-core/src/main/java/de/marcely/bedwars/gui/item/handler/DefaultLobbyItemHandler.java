package de.marcely.bedwars.gui.item.handler;

import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.game.lobby.LobbyItemHandler;
import de.marcely.bedwars.api.game.lobby.LobbyItemHandlerType;
import de.marcely.bedwars.MBedwars;

public abstract class DefaultLobbyItemHandler extends LobbyItemHandler {
   private final LobbyItemHandlerType type;

   public DefaultLobbyItemHandler(LobbyItemHandlerType var1) {
      super(var1.getId(), MBedwars.instance);
      this.type = var1;
   }

   @Override
   public LobbyItemHandlerType getType() {
      return this.type;
   }

   public static void registerAll() {
      GameAPI.get().registerLobbyItemHandler(new ForceStartItemHandler());
      GameAPI.get().registerLobbyItemHandler(new LeaveItemHandler());
      GameAPI.get().registerLobbyItemHandler(new SelectTeamItemHandler());
      GameAPI.get().registerLobbyItemHandler(new ViewAchievementsItemHandler());
      GameAPI.get().registerLobbyItemHandler(new VoteArenaItemHandler());
   }
}
