package de.marcely.bedwars.util;

import it.unimi.dsi.fastutil.chars.CharOpenHashSet;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public final class FastUtil {
   private static final FastUtil.CollectionBackend BACKEND = createBackend();

   public static <T> Map<Integer, T> newIntMap() {
      return BACKEND.newIntMap();
   }

   public static <T> Map<Integer, T> newLinkedIntMap() {
      return BACKEND.newLinkedIntMap();
   }

   public static <T> Map<Integer, T> newLinkedIntMap(Consumer<Map<Integer, T>> var0) {
      Map var1 = BACKEND.newLinkedIntMap();
      var0.accept(var1);
      return var1;
   }

   public static <T> Map<Long, T> newLongMap() {
      return BACKEND.newLongMap();
   }

   public static Set<Character> newCharSet() {
      return BACKEND.newCharSet();
   }

   public static Set<Character> newCharSet(String var0) {
      Set var1 = BACKEND.newCharSet(var0.length());

      for (char var5 : var0.toCharArray()) {
         var1.add(var5);
      }

      return var1;
   }

   public static <T> Set<T> newObjectSet() {
      return BACKEND.newObjectSet();
   }

   public static <T> Set<T> newObjectSet(T... var0) {
      return BACKEND.newObjectSet((T[])var0);
   }

   public static <T> Collector<T, ?, Set<T>> toSetCollector() {
      return BACKEND.toSetCollector();
   }

   private static FastUtil.CollectionBackend createBackend() {
      try {
         Class.forName("it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap");
         return new FastUtil.FastUtilBackend();
      } catch (ClassNotFoundException var1) {
         return new FastUtil.JavaUtilBackend();
      }
   }

   public interface CollectionBackend {
      <T> Map<Integer, T> newIntMap();

      <T> Map<Integer, T> newLinkedIntMap();

      <T> Map<Long, T> newLongMap();

      Set<Character> newCharSet();

      Set<Character> newCharSet(int var1);

      <T> Set<T> newObjectSet();

      <T> Set<T> newObjectSet(T... var1);

      <T> Collector<T, ?, Set<T>> toSetCollector();
   }

   public static class JavaUtilBackend implements FastUtil.CollectionBackend {
      private JavaUtilBackend() {
      }

      @Override
      public <T> Map<Integer, T> newIntMap() {
         return new HashMap<>();
      }

      @Override
      public <T> Map<Integer, T> newLinkedIntMap() {
         return new LinkedHashMap<>();
      }

      @Override
      public <T> Map<Long, T> newLongMap() {
         return new HashMap<>();
      }

      @Override
      public Set<Character> newCharSet() {
         return new HashSet<>();
      }

      @Override
      public Set<Character> newCharSet(int var1) {
         return new HashSet<>();
      }

      @Override
      public <T> Set<T> newObjectSet() {
         return new HashSet<>();
      }

      @Override
      public <T> Set<T> newObjectSet(T... var1) {
         return new HashSet<>(Arrays.asList((T[])var1));
      }

      @Override
      public <T> Collector<T, ?, Set<T>> toSetCollector() {
         return Collectors.toSet();
      }
   }

   public static class FastUtilBackend implements FastUtil.CollectionBackend {
      private FastUtilBackend() {
      }

      @Override
      public <T> Map<Integer, T> newIntMap() {
         return new Int2ObjectOpenHashMap();
      }

      @Override
      public <T> Map<Integer, T> newLinkedIntMap() {
         return new Int2ObjectLinkedOpenHashMap();
      }

      @Override
      public <T> Map<Long, T> newLongMap() {
         return new Long2ObjectOpenHashMap();
      }

      @Override
      public Set<Character> newCharSet() {
         return new CharOpenHashSet();
      }

      @Override
      public Set<Character> newCharSet(int var1) {
         return new CharOpenHashSet(var1);
      }

      @Override
      public <T> Set<T> newObjectSet() {
         return new ObjectOpenHashSet();
      }

      @Override
      public <T> Set<T> newObjectSet(T... var1) {
         return new ObjectOpenHashSet(var1);
      }

      @Override
      public <T> Collector<T, ?, Set<T>> toSetCollector() {
         return Collectors.toCollection(this::newObjectSet);
      }
   }
}
