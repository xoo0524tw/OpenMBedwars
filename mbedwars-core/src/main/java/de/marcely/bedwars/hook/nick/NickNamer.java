package de.marcely.bedwars.hook.nick;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.inventivetalent.nicknamer.api.NickManager;
import org.inventivetalent.nicknamer.api.NickNamerAPI;
import de.marcely.bedwars.api.impl.hook.ImplNicknamingHook;
import de.marcely.bedwars.hook.HookTarget;

public final class NickNamer extends ImplNicknamingHook {
   private NickManager Bu;

   @Override
   public HookTarget getTarget() {
      return HookTarget.Nick_NickNamer;
   }

   @Override
   public void onEnable(Plugin var1) {
      super.onEnable(var1);
      this.Bu = NickNamerAPI.getNickManager();
   }

   @Override
   public void onDisable() {
      super.onDisable();
   }

   public boolean hasNickname(Player var1) {
      return this.Bu.isNicked(var1.getUniqueId());
   }

   public String getNickname(Player var1) {
      return this.hasNickname(var1) ? this.Bu.getNick(var1.getUniqueId()) : null;
   }
}
