package de.marcely.bedwars.hook.cloud;

import de.dytanic.cloudnet.bridge.CloudServer;
import de.dytanic.cloudnet.lib.server.ServerState;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.hook.CloudSystemHook.ServerInfoDto;
import de.marcely.bedwars.api.impl.hook.ImplCloudSystemHook;
import de.marcely.bedwars.hook.HookTarget;

public final class CloudNetV2 extends ImplCloudSystemHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.Cloud_CloudNetV2;
   }

   public String getServerName() {
      return CloudServer.getInstance().getServerProcessMeta().getServiceId().getServerId();
   }

   public void applyInfo(ServerInfoDto var1) {
      CloudServer var2 = CloudServer.getInstance();
      ServerState var3 = toServerState(var1.getStatus());
      boolean var4 = false;
      if (var2.getServerState() != var3) {
         if (var3 == ServerState.INGAME) {
            var2.changeToIngame();
         } else {
            var2.setServerState(var3);
         }

         var4 = true;
      }

      if (var1.getMaxPlayers() != var2.getMaxPlayers()) {
         var2.setMaxPlayers(var1.getMaxPlayers());
         var4 = true;
      }

      if (var1.getExtra() != null && !var2.getMotd().equals(var1.getExtra())) {
         var2.setMotd(var1.getExtra());
         var4 = true;
      }

      if (var4) {
         var2.updateAsync();
      }
   }

   private static ServerState toServerState(ArenaStatus var0) {
      switch (var0) {
         case RUNNING:
            return ServerState.INGAME;
         case LOBBY:
            return ServerState.LOBBY;
         default:
            return ServerState.OFFLINE;
      }
   }
}
