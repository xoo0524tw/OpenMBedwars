package de.marcely.bedwars.hook.nick;

import de.domedd.betternick.api.betternickapi.BetterNickAPI;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.api.impl.hook.ImplNicknamingHook;
import de.marcely.bedwars.hook.HookTarget;

public final class BetterNick extends ImplNicknamingHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.Nick_BetterNick;
   }

   @Override
   public void onEnable(Plugin var1) {
      super.onEnable(var1);
   }

   @Override
   public void onDisable() {
      super.onDisable();
   }

   public boolean hasNickname(Player var1) {
      return BetterNickAPI.getApi().isPlayerNicked(var1);
   }

   public String getNickname(Player var1) {
      return this.hasNickname(var1) ? BetterNickAPI.getApi().getNickName(var1) : null;
   }

   @Override
   public String getRealName(Player var1) {
      return this.hasNickname(var1) ? BetterNickAPI.getApi().getRealName(var1) : null;
   }
}
