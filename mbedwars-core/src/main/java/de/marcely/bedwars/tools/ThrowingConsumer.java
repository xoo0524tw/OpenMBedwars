package de.marcely.bedwars.tools;

import java.util.Objects;

@FunctionalInterface
public interface ThrowingConsumer<T> {
   void accept(T var1) throws Exception;

   default ThrowingConsumer<T> andThen(ThrowingConsumer<? super T> var1) {
      Objects.requireNonNull(var1);
      return var2 -> {
         this.accept(var2);
         var1.accept(var2);
      };
   }
}
