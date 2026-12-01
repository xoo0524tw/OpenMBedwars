package de.marcely.bedwars.hook.slime.polar;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.NotNull;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import live.minehub.polarpaper.Polar;
import live.minehub.polarpaper.PolarPaper;
import live.minehub.polarpaper.core.config.Config;
import live.minehub.polarpaper.core.generator.PolarGenerator;
import live.minehub.polarpaper.core.generator.PolarStreamLoader;
import live.minehub.polarpaper.core.source.FilePolarSource;
import live.minehub.polarpaper.core.source.PolarSource;
import live.minehub.polarpaper.core.world.PolarDataConverter;
import live.minehub.polarpaper.core.world.PolarWorldAccess;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.arena.regen.world.CustomWorldFormat;
import de.marcely.bedwars.arena.regen.world.WorldFormatHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.hook.slime.PropertiesSerializer;

public final class PolarPaperManager extends WorldFormatHandler {
   private final PolarPaper polarPaper;
   private final String pluginPrefix;

   public PolarPaperManager(Plugin var1) {
      this.polarPaper = (PolarPaper)var1;
      this.pluginPrefix = var1.getName() + "_";
   }

   @Override
   public CustomWorldFormat getFormat() {
      return CustomWorldFormat.POLAR;
   }

   @Override
   public PropertiesSerializer createPropertiesSerializer(Object var1) {
      return new PolarPropertiesSerializer(var1);
   }

   @Override
   public boolean isFormatWorld(World var1) {
      return var1.getGenerator() instanceof PolarGenerator;
   }

   @Override
   public boolean isLoaded(World var1) {
      return var1.getGenerator() instanceof PolarPaperManager.ManagedPolarLoader;
   }

   @Override
   public void saveWorld(World var1, File var2, PropertiesSerializer var3) { try {
      PolarGenerator var4 = this.getPolarGenerator(var1);
      Config var5 = null;
      if (var4 == null) {
         throw new IllegalStateException("Can't convert vanilla world into polar format");
      }

      if (this.polarPaper.getConfig().contains("worlds." + var1.getName())) {
         var5 = Config.readFromConfig(this.polarPaper.getConfig(), var1.getName());
      }

      if (var5 == null) {
         var5 = var4.getConfig();
      }

      FilePolarSource var6 = new FilePolarSource(var2.toPath());
      Polar.saveWorld(var1, var6).get();
      var3.set(var5);
    } catch (Throwable _st) { throw PolarPaperManager._sneakyThrow(_st); } }

   @Override
   public void loadWorld(String var1, File var2, PropertiesSerializer var3, Consumer<Optional<Throwable>> var4) {
      unloadWorldSafely(var1);
      String var5 = this.stripPluginPrefix(var1);
      FilePolarSource var6 = new FilePolarSource(var2.toPath());
      CompletableFuture<?> var7;
      if (var3.isPresent()) {
         var7 = Polar.createWorld(var6, var5, (Config)var3.get());
      } else {
         var7 = Polar.createWorld(var6, var5);
      }

      var7.thenAccept(var1x -> Service.synchronizer.runOnMainThread(() -> var4.accept(Optional.empty()))).exceptionally(var1x -> {
         Service.synchronizer.runOnMainThread(() -> var4.accept(Optional.of(var1x)));
         return null;
      });
   }

   @Nullable
   private PolarGenerator getPolarGenerator(World var1) {
      ChunkGenerator var2 = var1.getGenerator();
      return var2 instanceof PolarGenerator ? (PolarGenerator)var2 : null;
   }

   private String stripPluginPrefix(String var1) {
      return StringUtil.removeStart(var1, this.pluginPrefix);
   }

   public static final class ManagedPolarLoader extends PolarStreamLoader {
      public ManagedPolarLoader(@NotNull Config var1, @Nullable PolarSource var2, @NotNull PolarWorldAccess var3, @NotNull PolarDataConverter var4) {
         super(var1, var2, var3, var4);
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
