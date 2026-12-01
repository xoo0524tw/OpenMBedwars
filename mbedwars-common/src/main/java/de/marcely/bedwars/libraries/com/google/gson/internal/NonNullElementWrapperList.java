package de.marcely.bedwars.libraries.com.google.gson.internal;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.RandomAccess;

public class NonNullElementWrapperList<E> extends AbstractList<E> implements RandomAccess {
   private final ArrayList<E> delegate;

   public NonNullElementWrapperList(ArrayList<E> var1) {
      this.delegate = Objects.requireNonNull(var1);
   }

   @Override
   public E get(int var1) {
      return this.delegate.get(var1);
   }

   @Override
   public int size() {
      return this.delegate.size();
   }

   private E nonNull(E var1) {
      if (var1 == null) {
         throw new NullPointerException("Element must be non-null");
      } else {
         return (E)var1;
      }
   }

   @Override
   public E set(int var1, E var2) {
      return this.delegate.set(var1, this.nonNull((E)var2));
   }

   @Override
   public void add(int var1, E var2) {
      this.delegate.add(var1, this.nonNull((E)var2));
   }

   @Override
   public E remove(int var1) {
      return this.delegate.remove(var1);
   }

   @Override
   public void clear() {
      this.delegate.clear();
   }

   @Override
   public boolean remove(Object var1) {
      return this.delegate.remove(var1);
   }

   @Override
   public boolean removeAll(Collection<?> var1) {
      return this.delegate.removeAll(var1);
   }

   @Override
   public boolean retainAll(Collection<?> var1) {
      return this.delegate.retainAll(var1);
   }

   @Override
   public boolean contains(Object var1) {
      return this.delegate.contains(var1);
   }

   @Override
   public int indexOf(Object var1) {
      return this.delegate.indexOf(var1);
   }

   @Override
   public int lastIndexOf(Object var1) {
      return this.delegate.lastIndexOf(var1);
   }

   @Override
   public Object[] toArray() {
      return this.delegate.toArray();
   }

   @Override
   public <T> T[] toArray(T[] var1) {
      return (T[])this.delegate.toArray(var1);
   }

   @Override
   public boolean equals(Object var1) {
      return this.delegate.equals(var1);
   }

   @Override
   public int hashCode() {
      return this.delegate.hashCode();
   }
}
