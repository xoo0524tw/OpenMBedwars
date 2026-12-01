package de.marcely.bedwars.compat;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import de.marcely.bedwars.nms.PaperHandler;
import de.marcely.bedwars.util.ReflectionUtil;

public final class SoftForkPaperHandler extends PaperHandler {
   private final boolean autoSaveOnChunkLoad;
   private final Method teleportAsyncMethod;
   private final Method getChunkAtAsyncMethod;
   private final boolean useDirectChunkAsync;

   public SoftForkPaperHandler(int var1, int var2) { try {
      this.autoSaveOnChunkLoad = var1 >= 20 || var1 == 19 && var2 >= 4;
      if (var1 >= 14) {
         this.getChunkAtAsyncMethod = World.class.getMethod("getChunkAtAsync", int.class, int.class, boolean.class, Consumer.class);
         this.useDirectChunkAsync = false;
      } else {
         this.getChunkAtAsyncMethod = null;
         this.useDirectChunkAsync = true;
      }

      if (ReflectionUtil.methodExists(Entity.class, "teleportAsync", new Class[]{Location.class})) {
         this.teleportAsyncMethod = Entity.class.getMethod("teleportAsync", Location.class);
      } else {
         this.teleportAsyncMethod = null;
      }
    } catch (Throwable _st) { throw SoftForkPaperHandler._sneakyThrow(_st); } }

   @Override
   public boolean isSupported() {
      return false;
   }

   @Override
   public void getChunkAtAsync(World var1, int var2, int var3, Consumer<Chunk> var4) {
      try {
         if (this.getChunkAtAsyncMethod != null) {
            this.getChunkAtAsyncMethod.invoke(var1, var2, var3, true, var4);
         } else if (this.useDirectChunkAsync) {
            var1.getChunkAtAsync(var2, var3, var1x -> var4.accept(var1x));
         } else {
            var4.accept(var1.getChunkAt(var2, var3));
         }
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   @Override
   public void teleportAsync(Entity var1, Location var2, @Nullable Consumer<Boolean> var3) {
      try {
         if (this.teleportAsyncMethod != null) {
            CompletableFuture var6 = (CompletableFuture)this.teleportAsyncMethod.invoke(var1, var2);
            if (var3 != null) {
               var6.thenAccept(var3);
            }

            return;
         }

         boolean var4 = var1.teleport(var2);
         if (var3 != null) {
            var3.accept(var4);
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   @Override
   public <T> void loadChunksAsync(World var1, PaperHandler.SectionDataSupplier<T> var2, PaperHandler.ChunkLoadPredicate<T> var3, Collection<long[]> var4) {
      if (this.autoSaveOnChunkLoad) {
         var1.setAutoSave(true);
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
