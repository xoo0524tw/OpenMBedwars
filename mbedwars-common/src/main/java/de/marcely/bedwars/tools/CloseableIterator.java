package de.marcely.bedwars.tools;

import java.io.Closeable;
import java.util.Iterator;
import java.util.NoSuchElementException;

public interface CloseableIterator<T> extends Closeable, Iterator<T> {
   class AlwaysClosed<T> implements CloseableIterator<T> {
      @Override
      public void close() {
      }

      @Override
      public boolean hasNext() {
         return false;
      }

      @Override
      public T next() {
         throw new NoSuchElementException();
      }
   }
}
