package de.marcely.bedwars.gui.item.handler;

import de.marcely.bedwars.api.Permissions;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.game.lobby.LobbyItem;
import de.marcely.bedwars.api.game.lobby.LobbyItemHandlerType;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.config.ConfigValue;

public final class ForceStartItemHandler extends DefaultLobbyItemHandler {
   private final Map<UUID, Boolean> permissionCache = new HashMap<>();

   public ForceStartItemHandler() {
      super(LobbyItemHandlerType.FORCE_START);
   }

   @Override
   public void handleUse(Player var1, Arena var2, LobbyItem var3) {
      de.marcely.bedwars.arena.Arena var4 = (de.marcely.bedwars.arena.Arena)var2.getNative();
      var4.forceStart(var1);
   }

   @Override
   public boolean isVisible(Player var1, Arena var2, LobbyItem var3) {
      de.marcely.bedwars.arena.Arena var4 = (de.marcely.bedwars.arena.Arena)var2.getNative();
      boolean var5 = var4.getPlayersCount() >= var4.getMinPlayers();
      boolean var6 = var4.getExpBar() != null && var4.getExpBar().getValue() <= ConfigValue.forcestart_time;
      if (var6) {
         return false;
      }

      if (!var5 && !ConfigValue.forcestart_ignoreminplayers) {
         return false;
      }

      if (this.permissionCache.isEmpty()) {
         Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> this.permissionCache.clear(), 1200L);
      }

      UUID var7 = var1.getUniqueId();
      Boolean var8 = this.permissionCache.get(var7);
      if (var8 == null) {
         this.permissionCache.put(var7, var8 = Permissions.COMMAND_FORCESTART.has(var1));
      }

      return var8;
   }
}
