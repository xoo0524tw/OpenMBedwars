package de.marcely.bedwars.hook.cloud;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.hook.CloudSystemHook.ServerInfoDto;
import eu.cloudnetservice.driver.inject.InjectionLayer;
import eu.cloudnetservice.modules.bridge.BridgeServiceHelper;
import eu.cloudnetservice.wrapper.holder.ServiceInfoHolder;
import java.lang.reflect.Method;
import de.marcely.bedwars.api.impl.hook.ImplCloudSystemHook;
import de.marcely.bedwars.hook.HookTarget;

public final class CloudNetV4 extends ImplCloudSystemHook {
   private static BridgeServiceHelper Bb;
   private static ServiceInfoHolder Bc;
   private static String Bd;

   @Override
   public HookTarget getTarget() {
      return HookTarget.Cloud_CloudNetV4;
   }

   public String getServerName() {
      return Bd;
   }

   public void applyInfo(ServerInfoDto var1) {
      String var2 = (String)Bb.state().get();
      String var3 = toServerState(var1.getStatus());
      String var4 = (String)Bb.extra().get();
      boolean var5 = false;
      if (!var3.equals(var2)) {
         if (var1.getStatus() == ArenaStatus.RUNNING) {
            Bb.changeToIngame();
         } else {
            Bb.state().set(var3);
         }

         var5 = true;
      }

      if (var1.getExtra() != null && !var1.getExtra().equals(var4)) {
         Bb.extra().set(var1.getExtra());
         var5 = true;
      }

      if (Bb.maxPlayers().get() != var1.getMaxPlayers()) {
         Bb.maxPlayers().set(var1.getMaxPlayers());
         var5 = true;
      }

      if (var5) {
         Bc.publishServiceInfoUpdate();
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

   static {
      try {
         Object var0 = InjectionLayer.class.getMethod("ext").invoke(null);
         Method var1 = InjectionLayer.class.getMethod("instance", Class.class);
         Method var2 = Class.forName("eu.cloudnetservice.driver.base.Named").getMethod("name");
         Bb = (BridgeServiceHelper)var1.invoke(var0, BridgeServiceHelper.class);
         Bc = (ServiceInfoHolder)var1.invoke(var0, ServiceInfoHolder.class);
         Bd = (String)var2.invoke(Bc.lastServiceInfo());
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }
}
