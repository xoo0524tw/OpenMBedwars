package de.marcely.bedwars.nms;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.function.Consumer;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;

public abstract class PaperHandler {
   public abstract boolean isSupported();

   public abstract void getChunkAtAsync(World var1, int var2, int var3, Consumer<Chunk> var4);

   public abstract void teleportAsync(Entity var1, Location var2, @Nullable Consumer<Boolean> var3);

   public abstract <T> void loadChunksAsync(World var1, PaperHandler.SectionDataSupplier<T> var2, PaperHandler.ChunkLoadPredicate<T> var3, Collection<long[]> var4);

   @FunctionalInterface
   public interface ChunkLoadPredicate<T> {
      boolean test(long var1, T var3);
   }

   @FunctionalInterface
   public interface SectionDataSupplier<T> {
      @Nullable
      T test(int var1, int var2);
   }
}
