package de.marcely.bedwars.api.impl.hook;

import de.marcely.bedwars.api.hook.PartiesHook;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.PluginHook;

public abstract class ImplPartiesHook extends PluginHook implements PartiesHook {
   @Override
   public void onEnable(Plugin var1) {
      Registry.PARTIES_HOOK.put(this, (Runnable)() -> {});
      Service.hookManager.getPartiesManager().register();
   }

   @Override
   public void onDisable() {
      Registry.PARTIES_HOOK.remove(this);
   }
}
