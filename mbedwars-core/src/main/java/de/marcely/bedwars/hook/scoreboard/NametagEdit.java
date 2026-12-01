package de.marcely.bedwars.hook.scoreboard;

import com.nametagedit.plugin.api.data.Nametag;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.api.impl.hook.ImplNicknamingHook;
import de.marcely.bedwars.hook.HookTarget;

public final class NametagEdit extends ImplNicknamingHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.Nick_NametagEdit;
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
      Nametag var2 = com.nametagedit.plugin.NametagEdit.getApi().getNametag(var1);
      boolean var3 = !var2.getPrefix().isEmpty() || !var2.getSuffix().isEmpty();
      return var3 ? var2.getPrefix() + var1.getName() + var2.getSuffix() : null;
   }
}
