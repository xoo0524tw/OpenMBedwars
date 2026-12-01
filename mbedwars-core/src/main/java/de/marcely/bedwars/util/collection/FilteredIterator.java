package de.marcely.bedwars.util.collection;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Function;
import lombok.Generated;

public final class FilteredIterator<S, T> implements Iterator<T> {
   private final Iterator<S> delegate;
   private final Function<S, T> mapper;
   private T nextElement;

   @Override
   public boolean hasNext() {
      return this.findNext() != null;
   }

   @Override
   public T next() {
      this.findNext();
      if (this.nextElement == null) {
         throw new NoSuchElementException();
      }

      Object var1 = this.nextElement;
      this.nextElement = null;
      return (T)var1;
   }

   @Override
   public void remove() {
      this.delegate.remove();
   }

   @Nullable
   private T findNext() {
      if (this.nextElement != null) {
         return this.nextElement;
      }

      while (this.delegate.hasNext()) {
         this.nextElement = this.mapper.apply(this.delegate.next());
         if (this.nextElement != null) {
            return this.nextElement;
         }
      }

      return null;
   }

   @Generated
   public FilteredIterator(Iterator<S> var1, Function<S, T> var2) {
      this.delegate = var1;
      this.mapper = var2;
   }
}
