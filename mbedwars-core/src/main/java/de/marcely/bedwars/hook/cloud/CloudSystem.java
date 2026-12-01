package de.marcely.bedwars.hook.cloud;

import de.devcubehd.cloudsystem.api.CloudSystemAPI;
import de.devcubehd.cloudsystem.api.Ping;
import de.marcely.bedwars.api.hook.CloudSystemHook.ServerInfoDto;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.api.impl.hook.ImplCloudSystemHook;
import de.marcely.bedwars.hook.HookTarget;

public final class CloudSystem extends ImplCloudSystemHook {
   private ServerInfoDto Bf;

   @Override
   public HookTarget getTarget() {
      return HookTarget.Cloud_CloudSystem;
   }

   public String getServerName() {
      return CloudSystemAPI.getBasicAPI().getServerName();
   }

   public void applyInfo(ServerInfoDto var1) {
      this.Bf = var1;
   }

   @Override
   public void onEnable(Plugin var1) {
      super.onEnable(var1);
      CloudSystemAPI.getPingAPI().setPing(new Ping() {
         public JsonObject getPingData() {
            JsonObject var1x = new JsonObject();
            var1x.addProperty("message", "PING");
            if (CloudSystem.this.Bf != null) {
               String var2 = CloudSystem.this.Bf.getExtra();
               var1x.addProperty("players", CloudSystem.this.Bf.getActivePlayers());
               var1x.addProperty("maxplayers", CloudSystem.this.Bf.getMaxPlayers());
               var1x.addProperty("status", CloudSystem.this.Bf.getStatus().name());
               if (var2 != null) {
                  var1x.addProperty("extra", var2);
               }
            } else {
               var1x.addProperty("players", -1);
               var1x.addProperty("maxplayers", -1);
               var1x.addProperty("status", "MBW: WARNING");
               var1x.addProperty("extra", "NO INFO");
            }

            return var1x;
         }
      });
   }
}
