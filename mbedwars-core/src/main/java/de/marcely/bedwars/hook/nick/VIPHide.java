package de.marcely.bedwars.hook.nick;

import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.api.impl.hook.ImplNicknamingHook;
import de.marcely.bedwars.hook.HookTarget;

public final class VIPHide extends ImplNicknamingHook {
   private me.BukkitPVP.VIPHide.VIPHide Bv;

   @Override
   public HookTarget getTarget() {
      return HookTarget.Nick_VipHide;
   }

   @Override
   public void onEnable(Plugin var1) {
      super.onEnable(this.Bv = (me.BukkitPVP.VIPHide.VIPHide)Bukkit.getPluginManager().getPlugin("VIPHide"));
   }

   @Override
   public void onDisable() {
      super.onDisable();
   }

   public boolean hasNickname(Player var1) {
      return this.Bv.isDisguised(var1);
   }

   public String getNickname(Player var1) {
      return this.hasNickname(var1) ? this.Bv.getName(var1) : null;
   }

   @Generated
   public me.BukkitPVP.VIPHide.VIPHide getPlugin() {
      return this.Bv;
   }
}
