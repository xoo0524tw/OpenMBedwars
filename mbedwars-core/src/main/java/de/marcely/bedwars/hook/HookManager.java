package de.marcely.bedwars.hook;

import de.marcely.bedwars.api.event.ConfigsLoadEvent;
import de.marcely.bedwars.api.event.PluginHookEvent;
import de.marcely.bedwars.api.event.PluginPostHookEvent;
import de.marcely.bedwars.api.event.PluginUnhookEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.regen.world.CustomWorldFormat;
import de.marcely.bedwars.arena.regen.world.WorldFormatHook;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.hook.cloud.CloudSystemManager;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.hook.party.PartiesManager;

public final class HookManager {
   private static final byte STATUS_CLOUD_DISABLED = -2;
   private static final byte STATUS_INCOMPATIBLE = -1;
   private static final byte STATUS_UNAVAILABLE = 0;
   private static final byte STATUS_AVAILABLE = 1;
   private static final byte STATUS_INTERNAL = 2;
   private final Map<Class<? extends PluginHook>, List<PluginHook>> hooksByClass;
   private final PartiesManager partiesManager = new PartiesManager();
   private final CloudSystemManager cloudSystemManager = new CloudSystemManager();

   public HookManager() {
      this.hooksByClass = new ConcurrentHashMap<>();
   }

   public void init() {
      this.registerAllHooks(false, true, true, true);
      Listener var1 = new Listener() {
         @EventHandler(priority = EventPriority.LOWEST)
         public void onConfigsLoad(ConfigsLoadEvent var1) {
            try {
               HookManager.this.registerAllHooks(true, true, true, true);
            } finally {
               HandlerList.unregisterAll(this);
            }
         }
      };
      Bukkit.getPluginManager().registerEvents(var1, MBedwars.instance);
   }

   private byte checkHookAvailability(HookTarget var1, boolean var2) {
      if (var1.isDelayedLoad() && !var2) {
         return 0;
      }

      if (var1.isInternal()) {
         return 2;
      }

      if (!Bukkit.getPluginManager().isPluginEnabled(var1.getPluginName())) {
         return 0;
      }

      if (var1.getRequiredClass() != null) {
         try {
            Class.forName(var1.getRequiredClass());
         } catch (ClassNotFoundException var4) {
            return -1;
         } catch (Throwable var5) {
            var5.printStackTrace();
         }
      }

      return 1;
   }

   @Nullable
   public PluginHook registerHook(HookTarget var1, boolean var2, boolean var3, boolean var4, boolean var5) {
      if (!Bukkit.isPrimaryThread()) {
         throw new SecurityException("Hook registration must be done on primary thread");
      }

      if (this.hooksByClass.containsKey(var1.getHookClass())) {
         return null;
      }

      if (var3 && var1.isDelayedLoad() != var2) {
         return null;
      }

      byte var6 = this.checkHookAvailability(var1, var2);
      if (var6 <= 0) {
         if (var4) {
            switch (var6) {
               case -2:
                  Console.warnBoxed(
                     "Hook", "Didn't hook into plugin \"" + var1.getPluginName() + "\" as it's a CloudSystem and the config \"cloudsystem-enabled\" has been set to false"
                  );
                  break;
               case -1:
                  Console.infoHook(
                     "Not hooking into \""
                        + var1.getPluginName()
                        + "\" as we detected an incompatibility. There could be the following reason for this: You installed a different plugin but under the same name or the plugin updated its API. You might want to clearify if the given plugin is being supported. If yes, make sure the plugin and this Bedwars plugin are on the latest version. Please report us this issue if it occurs on the latest version of it."
                  );
            }
         }

         return null;
      } else {
         Plugin var7 = Bukkit.getPluginManager().getPlugin(var1.getPluginName());
         if (!var1.isInternal()) {
            if (var7 == null || !var7.isEnabled()) {
               return null;
            }

            PluginHookEvent var8 = new PluginHookEvent(var7);
            Bukkit.getPluginManager().callEvent(var8);
            if (var8.isCancelled()) {
               return null;
            }
         }

         boolean var18 = false;

         try {
            PluginHook var9 = (PluginHook)var1.getHookClass().newInstance();
            var9.hookedPlugin = var7;

            for (Class var11 : collectHookHierarchy(var1.getHookClass())) {
               List var12 = this.hooksByClass.computeIfAbsent(var11, var0 -> new CopyOnWriteArrayList<>());
               var12.add(var9);
            }

            var9.onEnable(var7);
            if (var5) {
               if (var1.isInternal()) {
                  Console.infoHook("Loaded internal component \"" + var1.getPluginName() + "\"");
               } else {
                  Console.infoHook("Hooked into plugin \"" + var1.getPluginName() + "\"");
               }
            }

            var18 = true;
            return var9;
         } catch (Throwable var16) {
            Console.infoHook("An error has occurred while trying to hook into \"" + var1.getPluginName() + "\"");
            var16.printStackTrace();
            this.hooksByClass.remove(var1.getHookClass());
            return null;
         } finally {
            if (!var1.isInternal()) {
               Bukkit.getPluginManager().callEvent(new PluginPostHookEvent(var7, var18));
            }
         }
      }
   }

   public boolean unhookTarget(HookTarget var1, boolean var2) {
      Plugin var3 = null;
      if (!var1.isInternal()) {
         var3 = Bukkit.getPluginManager().getPlugin(var1.getPluginName());
      }

      return this.unhook(var1, var2, var3);
   }

   public boolean unhook(HookTarget var1, boolean var2, @Nullable Plugin var3) {
      if (!Bukkit.isPrimaryThread()) {
         throw new SecurityException("Hook removal must be done on primary thread");
      }

      PluginHook var4 = this.getHook(var1.getHookClass());
      if (var4 == null) {
         return false;
      }

      try {
         var4.onDisable();
      } catch (Throwable var7) {
         var7.printStackTrace();
      }

      for (Class var6 : collectHookHierarchy(var1.getHookClass())) {
         this.hooksByClass.computeIfPresent(var6, (var1x, var2x) -> {
            var2x.remove(var4);
            return var2x.isEmpty() ? null : var2x;
         });
      }

      if (var2) {
         if (var1.isInternal()) {
            Console.infoHook("Unloaded internal component \"" + var1.getPluginName() + "\"");
         } else {
            Console.infoHook("Removed hook from plugin \"" + var1.getPluginName() + "\"");
         }
      }

      if (var3 != null) {
         Bukkit.getPluginManager().callEvent(new PluginUnhookEvent(var3));
      }

      return true;
   }

   public boolean unhookPlugin(Plugin var1, boolean var2) {
      HookTarget[] var3 = HookTarget.getByPluginName(var1.getName());

      for (HookTarget var7 : var3) {
         if (!var7.isInternal() && this.unhook(var7, var2, var1)) {
            return true;
         }
      }

      return true;
   }

   public Collection<PluginHook> registerPluginHooks(Plugin var1, boolean var2, boolean var3, boolean var4, boolean var5) {
      HookTarget[] var6 = Arrays.stream(HookTarget.getByPluginName(var1.getName())).filter(var0 -> !var0.isInternal()).toArray(HookTarget[]::new);
      if (var6.length == 0) {
         return Collections.emptyList();
      }

      ArrayList var7 = new ArrayList(var6.length);
      boolean var8 = false;

      for (HookTarget var12 : var6) {
         if (var12.getRequiredClass() != null) {
            try {
               Class.forName(var12.getRequiredClass());
            } catch (ClassNotFoundException var14) {
               continue;
            }

            PluginHook var13 = this.registerHook(var12, var2, var3, var4, var5);
            if (var13 != null) {
               var7.add(var13);
            }

            var8 = true;
         }
      }

      if (!var8) {
         this.registerHook(var6[0], var2, var3, var4, var5);
      }

      return var7;
   }

   public void registerAllHooks(boolean var1, boolean var2, boolean var3, boolean var4) {
      for (Plugin var8 : Bukkit.getPluginManager().getPlugins()) {
         this.registerPluginHooks(var8, var1, var2, var3, var4);
      }

      for (HookTarget var12 : HookTarget.VALUES) {
         if (var12.getRequiredClass() == null) {
            this.registerHook(var12, var1, var2, var3, var4);
         }
      }
   }

   public void unhookAll(boolean var1) {
      Arrays.stream(HookTarget.VALUES).filter(this::isHooked).forEach(var2 -> this.unhookTarget(var2, var1));
   }

   public Collection<PluginHook> getAll() {
      return Arrays.stream(HookTarget.VALUES).map(var1 -> this.getHook(var1.getHookClass())).filter(Objects::nonNull).collect(Collectors.toList());
   }

   @Nullable
   public <T extends PluginHook> T getHook(Class<T> var1) {
      List var2 = this.hooksByClass.get(var1);
      return (T)(var2 == null ? null : var2.get(0));
   }

   public <T extends PluginHook> Collection<T> getHooks(Class<T> var1) {
      Collection var2 = this.hooksByClass.get(var1);
      return var2 == null ? Collections.emptyList() : var2;
   }

   public boolean hasHook(Class<? extends PluginHook> var1) {
      return this.hooksByClass.containsKey(var1);
   }

   public boolean isHooked(HookTarget var1) {
      return this.hasHook(var1.getHookClass());
   }

   @Nullable
   public WorldFormatHook getWorldFormatHook(CustomWorldFormat var1) {
      for (WorldFormatHook var3 : this.getHooks(WorldFormatHook.class)) {
         if (var3.getFormat() == var1) {
            return var3;
         }
      }

      return null;
   }

   public boolean hasWorldFormatHook(CustomWorldFormat var1) {
      return this.getWorldFormatHook(var1) != null;
   }

   private static Collection<Class<? extends PluginHook>> collectHookHierarchy(Class<?> var0) {
      if (var0 != null && var0 != PluginHook.class && PluginHook.class.isAssignableFrom(var0)) {
         Set var1 = FastUtil.newObjectSet();
         var1.add(var0);
         var1.addAll(collectHookHierarchy(var0.getSuperclass()));

         for (Class var5 : var0.getInterfaces()) {
            var1.addAll(collectHookHierarchy(var5));
         }

         return var1;
      } else {
         return Collections.emptyList();
      }
   }

   @Generated
   public Map<Class<? extends PluginHook>, List<PluginHook>> getHooksMap() {
      return this.hooksByClass;
   }

   @Generated
   public PartiesManager getPartiesManager() {
      return this.partiesManager;
   }

   @Generated
   public CloudSystemManager getCloudSystemManager() {
      return this.cloudSystemManager;
   }
}
