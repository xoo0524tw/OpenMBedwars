package de.marcely.bedwars.hook.nick;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import xyz.haoshoku.nick.api.NickAPI;
import de.marcely.bedwars.api.impl.hook.ImplNicknamingHook;
import de.marcely.bedwars.hook.HookTarget;

public final class HaoNick extends ImplNicknamingHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.HaoNick_NickAPI;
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
      return NickAPI.isNicked(var1);
   }

   public String getNickname(Player var1) {
      return this.hasNickname(var1) ? NickAPI.getName(var1) : null;
   }

   @Override
   public String getRealName(Player var1) {
      return this.hasNickname(var1) ? NickAPI.getOriginalName(var1) : null;
   }
}
