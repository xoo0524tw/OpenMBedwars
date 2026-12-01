package de.marcely.bedwars.hook.misc;

import org.anjocaido.groupmanager.GroupManager;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.hook.HookTarget;
import de.marcely.bedwars.hook.PluginHook;

public final class EssentialsGroupManager extends PluginHook {
   public GroupManager groupManager = null;

   @Override
   public HookTarget getTarget() {
      return HookTarget.EssentialsGroupManager;
   }

   @Override
   public void onEnable(Plugin var1) {
      this.groupManager = (GroupManager)var1;
   }

   @Override
   public void onDisable() {
   }

   public String getPlayerGroup(Player var1) {
      return this.groupManager.getWorldsHolder().getWorldPermissions(var1).getGroup(BukkitUtil.getRealName(var1));
   }
}
