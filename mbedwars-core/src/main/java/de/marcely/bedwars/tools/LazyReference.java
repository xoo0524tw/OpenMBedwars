package de.marcely.bedwars.tools;

import java.util.function.Supplier;

public class LazyReference<T> implements Supplier<T> {
   private final Supplier<T> factory;
   private T cached;

   public LazyReference(Supplier<T> var1) {
      this.factory = var1;
   }

   @Override
   public T get() {
      if (this.cached != null) {
         return this.cached;
      } else {
         this.cached = this.factory.get();
         if (this.cached == null) {
            throw new IllegalStateException("Factory may not return null");
         } else {
            return this.cached;
         }
      }
   }

   public void clear() {
      this.cached = null;
   }

   public boolean isCached() {
      return this.cached != null;
   }

   public static <T> Supplier<T> of(Supplier<T> var0) {
      return new LazyReference<>(var0);
   }
}
