package de.marcely.bedwars.util.collection;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.function.Supplier;

public final class Pool<T extends Pool.Poolable> {
   private final Supplier<T> factory;
   private final Queue<T> available = new ArrayDeque<>(1);

   public Pool(Supplier<T> var1) {
      this.factory = var1;
   }

   public synchronized T acquire() {
      Pool.Poolable var1 = this.available.poll();
      return (T)(var1 != null ? var1 : this.factory.get());
   }

   public synchronized void release(T var1) {
      var1.reset();
      this.available.add((T)var1);
   }

   public interface Poolable {
      void reset();
   }
}
