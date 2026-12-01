package de.marcely.bedwars.hook.cloud;

import de.dytanic.cloudnet.ext.bridge.server.BridgeServerHelper;
import de.dytanic.cloudnet.wrapper.Wrapper;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.hook.CloudSystemHook.ServerInfoDto;
import de.marcely.bedwars.api.impl.hook.ImplCloudSystemHook;
import de.marcely.bedwars.hook.HookTarget;

public final class CloudNetV3 extends ImplCloudSystemHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.Cloud_CloudNetV3;
   }

   public String getServerName() {
      return Wrapper.getInstance().getServiceId().getName();
   }

   public void applyInfo(ServerInfoDto var1) {
      String var2 = BridgeServerHelper.getState();
      String var3 = toServerState(var1.getStatus());
      String var4 = BridgeServerHelper.getExtra();
      boolean var5 = false;
      if (!var3.equals(var2)) {
         if (var1.getStatus() == ArenaStatus.RUNNING) {
            BridgeServerHelper.changeToIngame();
         } else {
            BridgeServerHelper.setState(var3);
         }

         var5 = true;
      }

      if (var1.getExtra() != null && !var1.getExtra().equals(var4)) {
         BridgeServerHelper.setExtra(var1.getExtra());
         var5 = true;
      }

      if (BridgeServerHelper.getMaxPlayers() != var1.getMaxPlayers()) {
         BridgeServerHelper.setMaxPlayers(var1.getMaxPlayers());
         var5 = true;
      }

      if (var5) {
         Wrapper.getInstance().publishServiceInfoUpdate();
      }
   }

   private static String toServerState(ArenaStatus var0) {
      switch (var0) {
         case RUNNING:
            return "ingame";
         case LOBBY:
            return "lobby";
         default:
            return "offline";
      }
   }
}
