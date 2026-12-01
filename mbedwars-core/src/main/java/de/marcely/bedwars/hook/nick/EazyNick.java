package de.marcely.bedwars.hook.nick;

import net.dev.eazynick.api.NickManager;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.api.impl.hook.ImplNicknamingHook;
import de.marcely.bedwars.hook.HookTarget;

public final class EazyNick extends ImplNicknamingHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.Nick_EazyNick;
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
      NickManager var2 = new NickManager(var1);
      return var2.isNicked() ? var2.getNickName() : null;
   }

   @Override
   public String getRealName(Player var1) {
      NickManager var2 = new NickManager(var1);
      return var2.isNicked() ? var2.getRealName() : null;
   }
}
