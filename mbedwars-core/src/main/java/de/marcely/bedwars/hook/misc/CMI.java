package de.marcely.bedwars.hook.misc;

import com.Zrips.CMI.Containers.CMIUser;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.api.impl.hook.ImplNicknamingHook;
import de.marcely.bedwars.hook.HookTarget;

public final class CMI extends ImplNicknamingHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.Nick_CMI;
   }

   @Override
   public void onEnable(Plugin var1) {
      super.onEnable(var1);
   }

   @Override
   public void onDisable() {
      super.onDisable();
   }

   public String getNickname(Player var1) {
      CMIUser var2 = com.Zrips.CMI.CMI.getInstance().getPlayerManager().getUser(var1);
      return var2 != null ? var2.getNickName() : null;
   }

   @Override
   public String getRealName(Player var1) {
      CMIUser var2 = com.Zrips.CMI.CMI.getInstance().getPlayerManager().getUser(var1);
      return var2 != null ? var2.getName() : null;
   }
}
