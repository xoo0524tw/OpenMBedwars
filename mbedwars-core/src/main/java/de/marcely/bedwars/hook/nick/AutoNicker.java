package de.marcely.bedwars.hook.nick;

import me.blvckbytes.autonicker.NickSession;
import me.blvckbytes.autonicker.api.NickAPI;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.api.impl.hook.ImplNicknamingHook;
import de.marcely.bedwars.hook.HookTarget;

public final class AutoNicker extends ImplNicknamingHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.Nick_AutoNicker;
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
      NickSession var2 = NickAPI.getSession(var1);
      return var2.isNicked() ? var2.current_nick : null;
   }

   @Override
   public String getRealName(Player var1) {
      NickSession var2 = NickAPI.getSession(var1);
      return var2.isNicked() ? var2.real_name : null;
   }
}
