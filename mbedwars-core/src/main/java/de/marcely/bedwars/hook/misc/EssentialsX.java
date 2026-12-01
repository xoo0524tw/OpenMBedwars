package de.marcely.bedwars.hook.misc;

import net.ess3.api.IEssentials;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.hook.HookTarget;
import de.marcely.bedwars.hook.PluginHook;

public final class EssentialsX extends PluginHook {
   private IEssentials essentials;

   @Override
   public HookTarget getTarget() {
      return HookTarget.EssentialsX;
   }

   @Override
   public void onEnable(Plugin var1) {
      this.essentials = (IEssentials)var1;
   }

   @Override
   public void onDisable() {
   }

   public int getTeleportInvulnerability() {
      return (int)this.essentials.getSettings().getTeleportInvulnerability();
   }
}
