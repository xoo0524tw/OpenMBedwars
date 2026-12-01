package de.marcely.bedwars.hook.misc;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import kernitus.plugin.OldCombatMechanics.ModuleLoader;
import kernitus.plugin.OldCombatMechanics.module.ModuleFishingKnockback;
import kernitus.plugin.OldCombatMechanics.module.OCMModule;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.hook.HookTarget;
import de.marcely.bedwars.hook.PluginHook;

public final class OldCombatMechanics extends PluginHook {
   private ModuleFishingKnockback fishingKnockbackModule;

   @Override
   public HookTarget getTarget() {
      return HookTarget.OldCombatMechanics;
   }

   @Override
   public void onEnable(Plugin var1) {
      try {
         Class.forName("kernitus.plugin.OldCombatMechanics.module.Module");
         Console.warnBoxed(
            "Hook",
            "We failed to hook into OldCombatMechanics.\nMake sure you are using OldCombatMechanics v1.12.0 or higher!\nIf updating does not help, please report this as a bug."
         );
      } catch (Exception var3) {
         this.fishingKnockbackModule = findModule(ModuleFishingKnockback.class);
      }
   }

   @Override
   public void onDisable() {
   }

   public boolean isFishingKnockbackEnabled() {
      return this.fishingKnockbackModule != null && this.fishingKnockbackModule.module().getBoolean("enabled");
   }

   public boolean isCheckCancelled() {
      return !this.hookedPlugin.getDescription().getVersion().startsWith("1") ? true : this.fishingKnockbackModule != null && this.fishingKnockbackModule.module().getBoolean("checkCancelled");
   }

   public boolean isUseEntityDamageEvent() {
      return !this.hookedPlugin.getDescription().getVersion().startsWith("1") ? true : this.fishingKnockbackModule != null && this.fishingKnockbackModule.module().getBoolean("useEntityDamageEvent");
   }

   @Nullable
   private static <T extends OCMModule> T findModule(Class<T> var0) {
      for (OCMModule var2 : ModuleLoader.getModules()) {
         if (var2.getClass() == var0) {
            return (T)var2;
         }
      }

      return null;
   }
}
