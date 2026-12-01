package de.marcely.bedwars.hook.slime.asp;

import com.infernalsuite.aswm.api.world.SlimeWorld;
import com.infernalsuite.aswm.api.world.properties.SlimePropertyMap;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ExecutionChain;
import java.io.File;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import org.bukkit.World;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.regen.world.CustomWorldFormat;
import de.marcely.bedwars.arena.regen.world.WorldFormatHandler;
import de.marcely.bedwars.hook.cloud.V2APIWrapper;
import de.marcely.bedwars.hook.cloud.V3APIWrapper;
import de.marcely.bedwars.hook.slime.PropertiesSerializer;
import de.marcely.bedwars.hook.slime.aswm.AswmAPIWrapper;
import de.marcely.bedwars.hook.slime.aswm.AswmAdvancedPropertiesSerializer;
import de.marcely.bedwars.hook.slime.aswm.AswmAdvancedSingleFileSlimeLoader;

public final class AdvancedSlimePaperWorldManager extends WorldFormatHandler {
   private final AswmAPIWrapper apiWrapper;

   public AdvancedSlimePaperWorldManager(Plugin var1, int var2) {
      switch (var2) {
         case 2:
            this.apiWrapper = new V2APIWrapper(var1);
            break;
         case 3:
            this.apiWrapper = new V3APIWrapper(var1);
            break;
         default:
            throw new IllegalArgumentException("Unsupported version: " + var2);
      }
   }

   @Override
   public CustomWorldFormat getFormat() {
      return CustomWorldFormat.SWM;
   }

   @Override
   public PropertiesSerializer createPropertiesSerializer(Object var1) {
      return new AswmAdvancedPropertiesSerializer(var1);
   }

   @Override
   public boolean isFormatWorld(World var1) {
      return this.getSlimeWorld(var1) != null;
   }

   @Override
   public boolean isLoaded(World var1) {
      SlimeWorld var2 = this.getSlimeWorld(var1);
      return var2 == null ? false : var2.getLoader() instanceof AswmAdvancedSingleFileSlimeLoader;
   }

   @Override
   public void saveWorld(World var1, File var2, PropertiesSerializer var3) { try {
      String var4 = var1.getName();
      AswmAdvancedSingleFileSlimeLoader var5 = new AswmAdvancedSingleFileSlimeLoader(var2);
      SlimeWorld var6 = this.getSlimeWorld(var1);
      SlimePropertyMap var7 = null;
      if (var6 == null) {
         var6 = this.apiWrapper.importWorld(var2.getParentFile(), var4, var5);
      } else {
         var7 = this.apiWrapper.getWorldProperties(var4);
      }

      if (var7 == null) {
         var7 = var6.getPropertyMap();
      }

      byte[] var8 = (byte[])Class.forName("com.infernalsuite.aswm.serialization.slime.SlimeSerializer")
         .getMethod("serialize", SlimeWorld.class)
         .invoke(null, var6);
      var5.saveWorld(var1.getName(), var8);
      var3.set(var7);
    } catch (Throwable _st) { throw AdvancedSlimePaperWorldManager._sneakyThrow(_st); } }

   @Override
   public void loadWorld(String var1, File var2, PropertiesSerializer var3, Consumer<Optional<Throwable>> var4) {
      AtomicReference var5 = new AtomicReference();
      ExecutionChain.init(MBedwars.instance)
         .error(var1x -> var4.accept(Optional.of(var1x)))
         .thenThrowing(() -> {
            SlimeWorld var2x = this.apiWrapper.getWorld(var1);
            if (unloadWorldSafely(var1)) {
               if (var2x != null) {
                  this.apiWrapper.unlockWorld(var2x.getLoader(), var1);
               }
            }
         })
         .async()
         .thenThrowing(
            () -> var5.set(
               this.apiWrapper.loadWorld(new AswmAdvancedSingleFileSlimeLoader(var2), var1, true, var3.isPresent() ? (SlimePropertyMap)var3.get() : new SlimePropertyMap())
            )
         )
         .sync()
         .thenThrowing(() -> this.apiWrapper.generateWorld((SlimeWorld)var5.get()))
         .then(() -> {
            this.disableWorldAutoSave(((SlimeWorld)var5.get()).getName());
            var4.accept(Optional.empty());
         })
         .run();
   }

   @Nullable
   private SlimeWorld getSlimeWorld(World var1) {
      return this.apiWrapper.getWorld(var1.getName());
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
