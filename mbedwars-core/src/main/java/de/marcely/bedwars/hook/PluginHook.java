package de.marcely.bedwars.hook;

import de.marcely.bedwars.api.hook.Hook;
import de.marcely.bedwars.api.hook.HookCategory;
import lombok.Generated;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;

public abstract class PluginHook implements Hook {
   public Plugin hookedPlugin;

   public abstract HookTarget getTarget();

   public abstract void onEnable(Plugin var1);

   public abstract void onDisable();

   public Plugin getManagingPlugin() {
      return MBedwars.instance;
   }

   public HookCategory getCategory() {
      return HookCategory.MISCELLANEOUS;
   }

   @Generated
   public Plugin getHookedPlugin() {
      return this.hookedPlugin;
   }
}
