package de.marcely.bedwars.arena.regen.world;

import de.marcely.bedwars.util.io.SerializeableObject.RawBytesObject;
import java.io.File;
import java.io.IOException;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.ArenaUpdateListener;
import de.marcely.bedwars.hook.HookTarget;
import de.marcely.bedwars.hook.PluginHook;
import de.marcely.bedwars.hook.slime.asp.AdvancedSlimePaperManager;
import de.marcely.bedwars.hook.slime.asp.AdvancedSlimePaperWorldManager;
import de.marcely.bedwars.hook.slime.classic.ClassicSlimeWorldManager;
import de.marcely.bedwars.hook.slime.polar.PolarPaperManager;
import de.marcely.bedwars.hook.slime.PropertiesSerializer;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.util.io.SerializeableObject;
import de.marcely.bedwars.arena.regen.Regenerator;

public final class WorldFormatHook extends PluginHook implements ArenaUpdateListener {
   private WorldFormatHandler Dz;
   private HookTarget target = HookTarget.SlimeWorldManager;

   @Override
   public HookTarget getTarget() {
      return this.target;
   }

   @Override
   public void onEnable(Plugin var1) {
      if (var1.getName().equals(HookTarget.PolarPaper.getPluginName())) {
         this.Dz = new PolarPaperManager(var1);
         this.target = HookTarget.PolarPaper;
      } else if (ReflectionUtil.classExists("com.infernalsuite.asp.plugin.SWPlugin")) {
         this.Dz = new AdvancedSlimePaperManager(var1, 4);
         this.target = HookTarget.AdvancedSlimePaperV4;
      } else if (ReflectionUtil.classExists("com.infernalsuite.aswm.plugin.SWPlugin")) {
         this.Dz = new AdvancedSlimePaperWorldManager(var1, 3);
         this.target = HookTarget.AdvancedSlimePaperV3;
      } else if (ReflectionUtil.classExists("com.infernalsuite.aswm.api.SlimePlugin")) {
         this.Dz = new AdvancedSlimePaperWorldManager(var1, 2);
      } else {
         this.Dz = new ClassicSlimeWorldManager(var1);
      }

      Service.arenasContainer.addListener(this);

      for (Arena var3 : Service.arenasContainer.getAll()) {
         if (var3.getCustomWorldFormat() == this.getFormat()) {
            try {
               if (!(var3.getCustomWorldProperties() instanceof PropertiesSerializer)) {
                  PropertiesSerializer var4 = this.Dz.createPropertiesSerializer(null);
                  var4.deserialize(var3.getCustomWorldProperties().serialize());
                  var3.setCustomWorldProperties(var4);
               }

               if (!var3.getGameWorldName().equals("%notdefined")) {
                  this.ensureWorldLoaded(var3.getGameWorldName(), Regenerator.getSaveFile(var3), var3.getCustomWorldProperties(), var0 -> {
                     if (var0.isPresent()) {
                        var0.get().printStackTrace();
                     }
                  });
               }
            } catch (Exception var5) {
               var5.printStackTrace();
            }
         }
      }
   }

   @Override
   public void onDisable() {
      Service.arenasContainer.removeListener(this);

      for (Arena var2 : Service.arenasContainer.getAll()) {
         if (var2.getCustomWorldFormat() == this.getFormat()) {
            try {
               if (var2.getCustomWorldProperties() instanceof PropertiesSerializer) {
                  de.marcely.bedwars.util.io.SerializeableObject.RawBytesObject var3 = new de.marcely.bedwars.util.io.SerializeableObject.RawBytesObject(null);
                  var3.deserialize(var2.getCustomWorldProperties().serialize());
                  var2.setCustomWorldProperties(var3);
               }
            } catch (Exception var4) {
               var4.printStackTrace();
            }
         }
      }
   }

   public void onUpdate(Arena var1, de.marcely.bedwars.event.ArenaUpdateListener.UpdateType var2) {
      if (var2 == de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.ADD && !(var1.getCustomWorldProperties() instanceof PropertiesSerializer)) {
         if (var1.getCustomWorldFormat() == this.getFormat()) {
            try { if (false) throw (IOException)null;
               PropertiesSerializer var3 = this.Dz.createPropertiesSerializer(null);
               var3.deserialize(var1.getCustomWorldProperties().serialize());
               var1.setCustomWorldProperties(var3);
            } catch (IOException var4) {
               var4.printStackTrace();
            }
         }
      }
   }

   public CustomWorldFormat getFormat() {
      return this.Dz.getFormat();
   }

   public boolean isFormatWorld(World var1) {
      return this.Dz.isFormatWorld(var1);
   }

   public boolean isLoaded(World var1) {
      return this.Dz.isLoaded(var1);
   }

   public void saveWorld(World var1, File var2, SerializeableObject var3) {
      this.Dz.saveWorld(var1, var2, this.toPropertiesSerializer(var3));
   }

   public void loadWorld(String var1, File var2, SerializeableObject var3, Consumer<Optional<Exception>> var4) {
      PropertiesSerializer var5;
      try {
         var5 = this.toPropertiesSerializer(var3);
      } catch (Exception var7) {
         var4.accept(Optional.of(var7));
         return;
      }

      this.Dz.loadWorld(var1, var2, var5, var1x -> {
         if (var1x.isPresent()) {
            if (var1x.get() instanceof Exception) {
               var4.accept(Optional.of((Exception)var1x.get()));
            } else {
               var4.accept(Optional.of(new Exception((Throwable)var1x.get())));
            }
         } else {
            var4.accept(Optional.empty());
         }
      });
   }

   public void ensureWorldLoaded(String var1, File var2, SerializeableObject var3, Consumer<Optional<Exception>> var4) {
      boolean var5 = false;

      try {
         World var6 = Bukkit.getWorld(var1);
         if (var6 != null && this.isLoaded(var6)) {
            var5 = true;
            var4.accept(Optional.empty());
            return;
         }
      } catch (Exception var7) {
         if (!var5) {
            var4.accept(Optional.of(var7));
         }
      }

      this.loadWorld(var1, var2, var3, var4);
   }

   private PropertiesSerializer toPropertiesSerializer(SerializeableObject var1) {
      if (var1 instanceof PropertiesSerializer) {
         return (PropertiesSerializer)var1;
      }

      PropertiesSerializer var2 = this.Dz.createPropertiesSerializer(var1.get());
      var2.deserialize(var1.serialize());
      return var2;
   }
}
