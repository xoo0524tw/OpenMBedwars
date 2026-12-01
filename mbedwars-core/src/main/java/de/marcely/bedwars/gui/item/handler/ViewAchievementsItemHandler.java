package de.marcely.bedwars.gui.item.handler;

import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.game.lobby.LobbyItem;
import de.marcely.bedwars.api.game.lobby.LobbyItemHandlerType;
import org.bukkit.entity.Player;

public final class ViewAchievementsItemHandler extends DefaultLobbyItemHandler {
   public ViewAchievementsItemHandler() {
      super(LobbyItemHandlerType.VIEW_ACHIEVEMENTS);
   }

   @Override
   public void handleUse(Player var1, Arena var2, LobbyItem var3) {
      GameAPI.get().openAchievementsGUI(var1);
   }

   @Override
   public boolean isVisible(Player var1, Arena var2, LobbyItem var3) {
      return true;
   }
}
