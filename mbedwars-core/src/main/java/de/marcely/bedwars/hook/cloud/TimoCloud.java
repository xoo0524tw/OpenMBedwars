package de.marcely.bedwars.hook.cloud;

import cloud.timo.TimoCloud.api.TimoCloudAPI;
import cloud.timo.TimoCloud.api.objects.ServerObject;
import de.marcely.bedwars.api.hook.CloudSystemHook.ServerInfoDto;
import de.marcely.bedwars.api.impl.hook.ImplCloudSystemHook;
import de.marcely.bedwars.hook.HookTarget;

public final class TimoCloud extends ImplCloudSystemHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.Cloud_TimoCloud;
   }

   public String getServerName() {
      return TimoCloudAPI.getBukkitAPI().getThisServer().getName();
   }

   public void applyInfo(ServerInfoDto var1) {
      ServerObject var2 = TimoCloudAPI.getBukkitAPI().getThisServer();
      String var3 = var1.getStatus().name().toLowerCase();
      if (!var2.getState().equals(var3)) {
         var2.setState(var3);
      }

      if (var1.getExtra() != null && !var2.getExtra().equals(var1.getExtra())) {
         var2.setExtra(var1.getExtra());
      }
   }
}
