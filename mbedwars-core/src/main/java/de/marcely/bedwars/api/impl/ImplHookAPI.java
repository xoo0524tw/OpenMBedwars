package de.marcely.bedwars.api.impl;

import de.marcely.bedwars.api.hook.CloudSystemHook;
import de.marcely.bedwars.api.hook.Hook;
import de.marcely.bedwars.api.hook.HookAPI;
import de.marcely.bedwars.api.hook.HookCategory;
import de.marcely.bedwars.api.hook.NicknamingHook;
import de.marcely.bedwars.api.hook.PartiesHook;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.arena.ArenaData;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.HookTarget;
import de.marcely.bedwars.hook.PluginHook;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.Util;

public final class ImplHookAPI implements HookAPI {
   public Collection<Hook> getHooks() {
      Set var1 = FastUtil.newObjectSet();
      var1.addAll(Service.hookManager.getAll());
      var1.addAll(Registry.PARTIES_HOOK.getKeys());
      var1.addAll(Registry.NICKNAMING_HOOK.getKeys());
      var1.addAll(Registry.CLOUD_SYSTEM_HOOK.getKeys());
      return Collections.unmodifiableCollection(var1);
   }

   public Collection<Hook> getHooksByHooked(Plugin var1) {
      Validate.notNull(var1, "plugin");
      return this.getHooks().stream().filter(var1x -> var1x.getHookedPlugin() == var1).collect(Collectors.toList());
   }

   public Collection<Hook> getHooksByManaging(Plugin var1) {
      Validate.notNull(var1, "plugin");
      return this.getHooks().stream().filter(var1x -> var1x.getManagingPlugin() == var1).collect(Collectors.toList());
   }

   public String[] getAutoPluginNames() {
      return Arrays.stream(HookTarget.values()).filter(var0 -> !var0.isInternal()).map(HookTarget::getPluginName).toArray(String[]::new);
   }

   public Collection<? extends Hook> tryAutoHook(Plugin var1) {
      Validate.notNull(var1, "plugin");
      return Service.hookManager.registerPluginHooks(var1, ArenaData.isAnyLoading() && !Service.pluginConfigsLoader.isReloading(), false, false, true);
   }

   public boolean unregisterHook(Hook var1) {
      Validate.notNull(var1, "hook");
      Optional var2 = Optional.empty();
      boolean var3 = true;
      if (var1 instanceof PartiesHook) {
         var2 = Registry.PARTIES_HOOK.remove((PartiesHook)var1);
      } else if (var1 instanceof NicknamingHook) {
         var2 = Registry.NICKNAMING_HOOK.remove((NicknamingHook)var1);
      } else if (var1 instanceof CloudSystemHook) {
         var2 = Registry.CLOUD_SYSTEM_HOOK.remove((CloudSystemHook)var1);
      } else {
         var3 = false;
      }

      if (var3) {
         if (!var2.isPresent()) {
            return false;
         }

         Util.unregisterDisableHook(var1.getManagingPlugin(), (Runnable)var2.get());
      }

      return var1 instanceof PluginHook && Service.hookManager.unhookTarget(((PluginHook)var1).getTarget(), true) ? true : var3;
   }

   public PartiesHook[] getPartiesHooks() {
      return Registry.PARTIES_HOOK.getKeys().toArray(new PartiesHook[Registry.PARTIES_HOOK.size()]);
   }

   public boolean registerPartiesHook(PartiesHook var1) {
      return this.registerHook(var1, Registry.PARTIES_HOOK, HookCategory.PARTIES, () -> Service.hookManager.getPartiesManager().register());
   }

   public NicknamingHook[] getNicknamingHooks() {
      return Registry.NICKNAMING_HOOK.getKeys().toArray(new NicknamingHook[Registry.NICKNAMING_HOOK.size()]);
   }

   public boolean registerNicknamingHook(NicknamingHook var1) {
      return this.registerHook(var1, Registry.NICKNAMING_HOOK, HookCategory.NICKNAMING, null);
   }

   public CloudSystemHook[] getCloudSystemHooks() {
      return Registry.CLOUD_SYSTEM_HOOK.getKeys().toArray(new CloudSystemHook[Registry.CLOUD_SYSTEM_HOOK.size()]);
   }

   public boolean registerCloudSystemHook(CloudSystemHook var1) {
      return this.registerHook(var1, Registry.CLOUD_SYSTEM_HOOK, HookCategory.CLOUD_SYSTEM, () -> Service.hookManager.getCloudSystemManager().register());
   }

   private <T extends Hook> boolean registerHook(T var1, Registry<T, Runnable> var2, HookCategory var3, @Nullable Runnable var4) {
      Validate.notNull(var1, "hook");
      if (var2.containsKey(var1)) {
         return false;
      }

      if (var1.getManagingPlugin() == null) {
         throw new IllegalStateException("Managing plugin of hook is null");
      }

      if (var1.getManagingPlugin() != var1.getManagingPlugin()) {
         throw new IllegalStateException("Managing plugin of hook has weird behaviour");
      }

      if (var1.getCategory() != var3) {
         throw new IllegalStateException("Expected category " + var3);
      }

      Runnable var5 = () -> this.unregisterHook(var1);
      Util.registerDisableHook(var1.getManagingPlugin(), var5);
      var2.put(var1, var5);
      if (var4 != null) {
         var4.run();
      }

      return true;
   }
}
