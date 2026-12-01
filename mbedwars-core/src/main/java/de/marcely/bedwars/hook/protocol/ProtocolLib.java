package de.marcely.bedwars.hook.protocol;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.PacketType.Play.Server;
import com.comphenix.protocol.injector.ListenerManager;
import com.comphenix.protocol.injector.PacketFilterManager;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.hook.HookTarget;
import de.marcely.bedwars.hook.PluginHook;

public final class ProtocolLib extends PluginHook {
   private ProtocolManager protocolManager;

   @Override
   public HookTarget getTarget() {
      return HookTarget.ProtocolLib;
   }

   @Override
   public void onEnable(Plugin var1) {
      this.protocolManager = ProtocolLibrary.getProtocolManager();
   }

   @Override
   public void onDisable() {
   }

   public boolean hasConflictingListeners() {
      return this.hasMainThreadListener(Server.PLAYER_INFO, Server.NAMED_SOUND_EFFECT);
   }

   private boolean hasMainThreadListener(PacketType... var1) {
      try {
         ListenerManager var2 = (ListenerManager)this.protocolManager;

         for (PacketType var15 : var1) {
            if (var2.hasMainThreadListener(var15)) {
               return true;
            }
         }
      } catch (NoClassDefFoundError var11) {
         try {
            PacketFilterManager var3 = (PacketFilterManager)ProtocolLibrary.getProtocolManager();
            Object var4 = ReflectionUtil.getDeclaredFieldValue(PacketFilterManager.class, "playerInjectionHandler", var3);

            for (PacketType var8 : var1) {
               boolean var9 = (Boolean)ReflectionUtil.getDeclaredMethod(var4.getClass(), "hasMainThreadListener", new Class[]{PacketType.class}).invoke(var4, var8);
               if (var9) {
                  return true;
               }
            }
         } catch (Exception var10) {
            var10.printStackTrace();
         }
      }

      return false;
   }
}
