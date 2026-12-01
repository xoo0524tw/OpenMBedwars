package de.marcely.bedwars.hook.nick;

import cloud.evaped.nickapi.api.APIManager;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.api.impl.hook.ImplNicknamingHook;
import de.marcely.bedwars.hook.HookTarget;

public final class NickAPI_Nick extends ImplNicknamingHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.Nick_NickAPI;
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
      return APIManager.getNickAPI().isNicked(var1);
   }

   public String getNickname(Player var1) {
      return this.hasNickname(var1) ? var1.getName() : null;
   }

   @Override
   public String getRealName(Player var1) {
      return this.hasNickname(var1) ? APIManager.getNickAPI().getRealName(var1) : null;
   }
}
