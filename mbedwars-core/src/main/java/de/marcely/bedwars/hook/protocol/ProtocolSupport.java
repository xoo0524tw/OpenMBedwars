package de.marcely.bedwars.hook.protocol;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import protocolsupport.api.ProtocolSupportAPI;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.hook.HookTarget;

public final class ProtocolSupport extends ProtocolHackHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.ProtocolHack_ProtocolSupport;
   }

   @Override
   public void onEnable(Plugin var1) {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public Version getPlayerVersion(Player var1) {
      return Version.fromProtocolVersion(ProtocolSupportAPI.getProtocolVersion(var1).getId());
   }
}
