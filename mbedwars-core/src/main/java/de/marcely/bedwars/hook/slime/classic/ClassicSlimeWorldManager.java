package de.marcely.bedwars.hook.slime.classic;

import com.grinderwolf.swm.api.world.SlimeWorld;
import com.grinderwolf.swm.api.world.properties.SlimePropertyMap;
import com.grinderwolf.swm.nms.CraftSlimeWorld;
import com.grinderwolf.swm.nms.world.AbstractSlimeNMSWorld;
import com.grinderwolf.swm.plugin.SWMPlugin;
import com.grinderwolf.swm.plugin.config.ConfigManager;
import com.grinderwolf.swm.plugin.config.WorldData;
import com.grinderwolf.swm.plugin.config.WorldsConfig;
import com.grinderwolf.swm.plugin.world.importer.WorldImporter;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ExecutionChain;
import java.io.File;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.regen.world.CustomWorldFormat;
import de.marcely.bedwars.arena.regen.world.WorldFormatHandler;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.hook.slime.PropertiesSerializer;

public final class ClassicSlimeWorldManager extends WorldFormatHandler {
   private final SWMPlugin swmPlugin;

   public ClassicSlimeWorldManager(Plugin var1) {
      this.swmPlugin = (SWMPlugin)var1;
   }

   @Override
   public CustomWorldFormat getFormat() {
      return CustomWorldFormat.SWM;
   }

   @Override
   public PropertiesSerializer createPropertiesSerializer(Object var1) {
      try {
         Class.forName("com.grinderwolf.swm.internal.nbt.CompoundTag");
         return new ClassicV2D8PropertiesSerializer(var1);
      } catch (Exception var3) {
         return new ClassicV2D7PropertiesSerializer(var1);
      }
   }

   @Override
   public boolean isFormatWorld(World var1) {
      return this.getSlimeWorld(var1) != null;
   }

   @Override
   public boolean isLoaded(World var1) {
      SlimeWorld var2 = this.getSlimeWorld(var1);
      return var2 == null ? false : var2.getLoader() instanceof ClassicSingleFileSlimeLoader;
   }

   @Override
   public void saveWorld(World var1, File var2, PropertiesSerializer var3) {
      String var4 = var1.getName();
      SlimeWorld var5 = this.getSlimeWorld(var1);
      SlimePropertyMap var6 = null;
      if (var5 == null) {
         var5 = WorldImporter.readFromDirectory(var1.getWorldFolder());
      } else {
         WorldsConfig var7 = ConfigManager.getWorldConfig();
         WorldData var8 = (WorldData)var7.getWorlds().get(var4);
         if (var8 != null) {
            var6 = var8.toPropertyMap();
         }
      }

      if (var6 == null) {
         var6 = var5.getPropertyMap();
      }

      ClassicSingleFileSlimeLoader var11 = new ClassicSingleFileSlimeLoader(var2);

      byte[] var12;
      try {
         Class.forName("com.grinderwolf.swm.nms.world.AbstractSlimeNMSWorld");
         var12 = (byte[])((AbstractSlimeNMSWorld)var5).serialize().join();
      } catch (Exception var10) {
         var12 = ((CraftSlimeWorld)var5).serialize();
      }

      var11.saveWorld(var4, var12, false);
      var3.set(var6);
   }

   @Override
   public void loadWorld(String var1, File var2, PropertiesSerializer var3, Consumer<Optional<Throwable>> var4) {
      AtomicReference var5 = new AtomicReference();
      ExecutionChain.init(MBedwars.instance)
         .error(var1x -> var4.accept(Optional.of(var1x)))
         .thenThrowing(() -> {
            World var2x = Bukkit.getWorld(var1);
            if (var2x != null) {
               SlimeWorld var3x = this.getSlimeWorld(var2x);
               unloadWorldSafely(var1);
               if (var3x != null && var3x.isLocked()) {
                  var3x.getLoader().unlockWorld(var2x.getName());
               }
            }
         })
         .async()
         .thenThrowing(
            () -> var5.set(
               this.swmPlugin.loadWorld(new ClassicSingleFileSlimeLoader(var2), var1, true, var3.isPresent() ? (SlimePropertyMap)var3.get() : new SlimePropertyMap())
            )
         )
         .sync()
         .thenLoose(
            (var2x, var3x) -> {
               try {
                  if (!this.isAsyncWorldGenerate()) {
                     this.swmPlugin.generateWorld((SlimeWorld)var5.get());
                     var2x.run();
                     return;
                  }

                  ExecutorService var4x = this.getWorldGeneratorService();
                  if (var4x == null) {
                     throw new IllegalStateException("Apparently makes use of async generation, but the service is null - are you using a SWM fork?");
                  }

                  if (!(var4x instanceof ThreadPoolExecutor)) {
                     throw new IllegalStateException("Gen service does not inherit ThreadPoolExecutor - are you using a SWM fork?");
                  }

                  ThreadPoolExecutor var5x = (ThreadPoolExecutor)var4x;
                  final BooleanSupplier var6 = () -> var5x.getActiveCount() != 0
                     ? false
                     : !Bukkit.getScheduler().getPendingTasks().stream().anyMatch(var1xxx -> var1xxx.getOwner() == this.swmPlugin && var1xxx.isSync());
                  final Runnable var7 = () -> {
                     this.swmPlugin.generateWorld((SlimeWorld)var5.get());
                     var5x.execute(() -> {
                        if (MBedwars.getState().isTaskable()) {
                           Bukkit.getScheduler().runTaskLater(MBedwars.instance, var2x, 1L);
                        }
                     });
                  };
                  (new BukkitRunnable() {
                     public byte idleTicks = 0;

                     public void run() {
                        try {
                           if (!var6.getAsBoolean()) {
                              this.idleTicks = 0;
                              return;
                           }

                           if (++this.idleTicks < 2) {
                              return;
                           }

                           var7.run();
                           this.cancel();
                        } catch (Exception var2x) {
                           var3x.accept(var2x);
                           this.cancel();
                        }
                     }
                  }).runTaskTimer(MBedwars.instance, 0L, 1L);
               } catch (Exception var8) {
                  var3x.accept(var8);
               }
            }
         )
         .then(() -> {
            this.disableWorldAutoSave(((SlimeWorld)var5.get()).getName());
            var4.accept(Optional.empty());
         })
         .run();
   }

   private boolean isAsyncWorldGenerate() {
      return ConfigManager.getMainConfig().isAsyncWorldGenerate();
   }

   private ExecutorService getWorldGeneratorService() {
      return (ExecutorService)ReflectionUtil.getDeclaredFieldValue(SWMPlugin.class, "worldGeneratorService", this.swmPlugin);
   }

   @Nullable
   private SlimeWorld getSlimeWorld(World var1) {
      return this.swmPlugin.getNms().getSlimeWorld(var1);
   }
}
