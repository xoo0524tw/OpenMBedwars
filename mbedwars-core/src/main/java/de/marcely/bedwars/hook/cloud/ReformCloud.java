package de.marcely.bedwars.hook.cloud;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.hook.CloudSystemHook.ServerInfoDto;
import systems.reformcloud.ReformCloudAPISpigot;
import systems.reformcloud.meta.enums.ServerState;
import systems.reformcloud.meta.info.ServerInfo;
import de.marcely.bedwars.api.impl.hook.ImplCloudSystemHook;
import de.marcely.bedwars.hook.HookTarget;

public final class ReformCloud extends ImplCloudSystemHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.Cloud_ReformCloud;
   }

   public String getServerName() {
      return ReformCloudAPISpigot.getInstance().getServerInfo().getCloudProcess().getName();
   }

   public void applyInfo(ServerInfoDto var1) {
      ServerInfo var2 = ReformCloudAPISpigot.getInstance().getServerInfo();
      ServerState var3 = var2.getServerState();
      ServerState var4 = toServerState(var1.getStatus());
      boolean var5 = var1.getActivePlayers() >= var1.getMaxPlayers();
      boolean var6 = false;
      if (var3 != var4) {
         var2.setServerState(var4);
         var6 = true;
      }

      if (var2.isFull() != var5) {
         var2.setFull(var5);
         var6 = true;
      }

      if (var2.getOnline() != var1.getActivePlayers()) {
         var2.setOnline(var1.getActivePlayers());
         var6 = true;
      }

      if (var1.getExtra() != null && !var2.getMotd().equals(var1.getExtra())) {
         var2.setMotd(var1.getExtra());
         var6 = true;
      }

      if (var6) {
         ReformCloudAPISpigot.getInstance().update();
      }
   }

   private static ServerState toServerState(ArenaStatus var0) {
      switch (var0) {
         case RUNNING:
         case STOPPED:
            return ServerState.HIDDEN;
         case LOBBY:
            return ServerState.READY;
         case END_LOBBY:
         case RESETTING:
            return ServerState.NOT_READY;
         default:
            return ServerState.READY;
      }
   }
}
