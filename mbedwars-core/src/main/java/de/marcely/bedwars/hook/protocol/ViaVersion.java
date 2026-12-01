package de.marcely.bedwars.hook.protocol;

import com.viaversion.viaversion.api.Via;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.hook.HookTarget;

public final class ViaVersion extends ProtocolHackHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.ProtocolHack_ViaVersion;
   }

   @Override
   public void onEnable(Plugin var1) {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public Version getPlayerVersion(Player var1) {
      return Version.fromProtocolVersion(Via.getAPI().getPlayerVersion(var1));
   }
}
