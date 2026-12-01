package de.marcely.bedwars.api.hook;

import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import java.util.Collection;
import org.bukkit.plugin.Plugin;

public interface HookAPI {
   Collection<Hook> getHooks();

   Collection<Hook> getHooksByHooked(Plugin var1);

   Collection<Hook> getHooksByManaging(Plugin var1);

   String[] getAutoPluginNames();

   Collection<? extends Hook> tryAutoHook(Plugin var1);

   boolean unregisterHook(Hook var1);

   PartiesHook[] getPartiesHooks();

   boolean registerPartiesHook(PartiesHook var1);

   NicknamingHook[] getNicknamingHooks();

   boolean registerNicknamingHook(NicknamingHook var1);

   CloudSystemHook[] getCloudSystemHooks();

   boolean registerCloudSystemHook(CloudSystemHook var1);

   static HookAPI get() {
      return BedwarsAPILayer.INSTANCE.getHookAPI();
   }
}
