package de.marcely.bedwars.api.impl.hook;

import de.marcely.bedwars.api.hook.CloudSystemHook;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.PluginHook;

public abstract class ImplCloudSystemHook extends PluginHook implements CloudSystemHook {
   @Override
   public void onEnable(Plugin var1) {
      Registry.CLOUD_SYSTEM_HOOK.put(this, (Runnable)() -> {});
      Service.hookManager.getCloudSystemManager().register();
   }

   @Override
   public void onDisable() {
      Registry.CLOUD_SYSTEM_HOOK.remove(this);
   }
}
