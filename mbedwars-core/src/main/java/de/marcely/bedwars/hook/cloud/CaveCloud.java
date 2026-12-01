package de.marcely.bedwars.hook.cloud;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.hook.CloudSystemHook.ServerInfoDto;
import net.cavecloud.spigot.SpigotApi;
import net.cavecloud.spigot.utils.ServerData;
import de.marcely.bedwars.api.impl.hook.ImplCloudSystemHook;
import de.marcely.bedwars.hook.HookTarget;

public final class CaveCloud extends ImplCloudSystemHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.Cloud_CaveCloud;
   }

   public String getServerName() {
      return SpigotApi.getSelfGroupName();
   }

   public void applyInfo(ServerInfoDto var1) {
      ServerData var2 = SpigotApi.getSelfServer().getServerData();
      String var3 = toGameState(var1.getStatus());
      boolean var4 = false;
      if (!var2.getGameState().name.equals(var3)) {
         var2.setGameState(SpigotApi.getGamestate(var3));
         var4 = true;
      }

      if (var2.getMaxplayers() != var1.getMaxPlayers()) {
         var2.setMaxplayers(var1.getMaxPlayers());
         var4 = true;
      }

      if (var2.getPlayers() != var1.getActivePlayers()) {
         var2.setPlayers(var1.getActivePlayers());
         var4 = true;
      }

      if (var1.getExtra() != null && !var1.getExtra().equals(var2.getMotd())) {
         var2.setMotd(var1.getExtra());
         var4 = true;
      }

      if (var4) {
         SpigotApi.updateSelfServerData();
      }
   }

   private static String toGameState(ArenaStatus var0) {
      switch (var0) {
         case RUNNING:
            return "ingame";
         case LOBBY:
            return "lobby";
         default:
            return "end";
      }
   }
}
