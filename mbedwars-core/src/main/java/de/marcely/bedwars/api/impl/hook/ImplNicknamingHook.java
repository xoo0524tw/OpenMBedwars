package de.marcely.bedwars.api.impl.hook;

import de.marcely.bedwars.api.hook.HookCategory;
import de.marcely.bedwars.api.hook.NicknamingHook;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.hook.PluginHook;

public abstract class ImplNicknamingHook extends PluginHook implements NicknamingHook {
   @Override
   public HookCategory getCategory() {
      return HookCategory.NICKNAMING;
   }

   @Override
   public void onEnable(Plugin var1) {
      Registry.NICKNAMING_HOOK.put(this, (Runnable)() -> {});
   }

   @Override
   public void onDisable() {
      Registry.NICKNAMING_HOOK.remove(this);
   }

   public String getRealName(Player var1) {
      return null;
   }
}
