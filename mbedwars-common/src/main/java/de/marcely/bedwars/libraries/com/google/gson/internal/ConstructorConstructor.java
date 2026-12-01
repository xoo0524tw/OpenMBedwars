package de.marcely.bedwars.libraries.com.google.gson.internal;

import de.marcely.bedwars.libraries.com.google.gson.InstanceCreator;
import de.marcely.bedwars.libraries.com.google.gson.JsonIOException;
import de.marcely.bedwars.libraries.com.google.gson.ReflectionAccessFilter;
import de.marcely.bedwars.libraries.com.google.gson.ReflectionAccessFilter.FilterResult;
import de.marcely.bedwars.libraries.com.google.gson.internal.reflect.ReflectionHelper;
import de.marcely.bedwars.libraries.com.google.gson.reflect.TypeToken;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;

public final class ConstructorConstructor {
   private final Map<Type, InstanceCreator<?>> instanceCreators;
   private final boolean useJdkUnsafe;
   private final List<ReflectionAccessFilter> reflectionFilters;

   public ConstructorConstructor(Map<Type, InstanceCreator<?>> var1, boolean var2, List<ReflectionAccessFilter> var3) {
      this.instanceCreators = var1;
      this.useJdkUnsafe = var2;
      this.reflectionFilters = var3;
   }

   static String checkInstantiable(Class<?> var0) {
      int var1 = var0.getModifiers();
      if (Modifier.isInterface(var1)) {
         return "Interfaces can't be instantiated! Register an InstanceCreator or a TypeAdapter for this type. Interface name: " + var0.getName();
      } else {
         return Modifier.isAbstract(var1)
            ? "Abstract classes can't be instantiated! Adjust the R8 configuration or register an InstanceCreator or a TypeAdapter for this type. Class name: "
               + var0.getName()
               + "\nSee "
               + TroubleshootingGuide.createUrl("r8-abstract-class")
            : null;
      }
   }

   public <T> ObjectConstructor<T> get(TypeToken<T> var1) {
      return this.get(var1, true);
   }

   public <T> ObjectConstructor<T> get(TypeToken<T> var1, boolean var2) {
      Type var3 = var1.getType();
      Class var4 = var1.getRawType();
      InstanceCreator var5 = this.instanceCreators.get(var3);
      if (var5 != null) {
         return new ConstructorConstructor.InstanceCreatorConstructor<>(var5, var3);
      } else {
         InstanceCreator var6 = this.instanceCreators.get(var4);
         if (var6 != null) {
            return new ConstructorConstructor.InstanceCreatorConstructor<>(var6, var3);
         } else {
            ObjectConstructor var7 = newSpecialCollectionConstructor(var3, var4);
            if (var7 != null) {
               return var7;
            } else {
               FilterResult var8 = ReflectionAccessFilterHelper.getFilterResult(this.reflectionFilters, var4);
               ObjectConstructor var9 = newDefaultConstructor(var4, var8);
               if (var9 != null) {
                  return var9;
               } else {
                  ObjectConstructor var10 = newDefaultImplementationConstructor(var3, var4);
                  if (var10 != null) {
                     return var10;
                  } else {
                     String var11 = checkInstantiable(var4);
                     if (var11 != null) {
                        return new ConstructorConstructor.ThrowingObjectConstructor<>(var11);
                     } else if (!var2) {
                        String var13 = "Unable to create instance of " + var4 + "; Register an InstanceCreator or a TypeAdapter for this type.";
                        return new ConstructorConstructor.ThrowingObjectConstructor<>(var13);
                     } else if (var8 != FilterResult.ALLOW) {
                        String var12 = "Unable to create instance of "
                           + var4
                           + "; ReflectionAccessFilter does not permit using reflection or Unsafe. Register an InstanceCreator or a TypeAdapter for this type or adjust the access filter to allow using reflection.";
                        return new ConstructorConstructor.ThrowingObjectConstructor<>(var12);
                     } else {
                        return this.newUnsafeAllocator(var4);
                     }
                  }
               }
            }
         }
      }
   }

   private static <T> ObjectConstructor<T> newSpecialCollectionConstructor(Type var0, Class<? super T> var1) {
      if (EnumSet.class.isAssignableFrom(var1)) {
         return () -> {
            if (var0 instanceof ParameterizedType) {
               Type var1x = ((ParameterizedType)var0).getActualTypeArguments()[0];
               if (var1x instanceof Class) {
                  return (T)EnumSet.noneOf((Class)var1x);
               } else {
                  throw new JsonIOException("Invalid EnumSet type: " + var0);
               }
            } else {
               throw new JsonIOException("Invalid EnumSet type: " + var0);
            }
         };
      } else {
         return var1 == EnumMap.class ? () -> {
            if (var0 instanceof ParameterizedType) {
               Type var1x = ((ParameterizedType)var0).getActualTypeArguments()[0];
               if (var1x instanceof Class) {
                  return (T)new EnumMap((Class)var1x);
               } else {
                  throw new JsonIOException("Invalid EnumMap type: " + var0);
               }
            } else {
               throw new JsonIOException("Invalid EnumMap type: " + var0);
            }
         } : null;
      }
   }

   private static <T> ObjectConstructor<T> newDefaultConstructor(Class<? super T> var0, FilterResult var1) {
      if (Modifier.isAbstract(var0.getModifiers())) {
         return null;
      }

      Constructor var2;
      try {
         var2 = var0.getDeclaredConstructor();
      } catch (NoSuchMethodException var5) {
         return null;
      }

      boolean var3 = var1 == FilterResult.ALLOW
         || ReflectionAccessFilterHelper.canAccess(var2, null) && (var1 != FilterResult.BLOCK_ALL || Modifier.isPublic(var2.getModifiers()));
      if (!var3) {
         String var6 = "Unable to invoke no-args constructor of "
            + var0
            + "; constructor is not accessible and ReflectionAccessFilter does not permit making it accessible. Register an InstanceCreator or a TypeAdapter for this type, change the visibility of the constructor or adjust the access filter.";
         return new ConstructorConstructor.ThrowingObjectConstructor<>(var6);
      }

      if (var1 == FilterResult.ALLOW) {
         String var4 = ReflectionHelper.tryMakeAccessible(var2);
         if (var4 != null) {
            return new ConstructorConstructor.ThrowingObjectConstructor<>(var4);
         }
      }

      return () -> {
         try {
            return (T)var2.newInstance();
         } catch (InstantiationException var2x) {
            throw new RuntimeException("Failed to invoke constructor '" + ReflectionHelper.constructorToString(var2) + "' with no args", var2x);
         } catch (InvocationTargetException var3x) {
            throw new RuntimeException("Failed to invoke constructor '" + ReflectionHelper.constructorToString(var2) + "' with no args", var3x.getCause());
         } catch (IllegalAccessException var4x) {
            throw ReflectionHelper.createExceptionForUnexpectedIllegalAccess(var4x);
         }
      };
   }

   private static <T> ObjectConstructor<T> newDefaultImplementationConstructor(Type var0, Class<? super T> var1) {
      if (Collection.class.isAssignableFrom(var1)) {
         return (ObjectConstructor<T>)newCollectionConstructor(var1);
      } else {
         return (ObjectConstructor<T>)(Map.class.isAssignableFrom(var1) ? newMapConstructor(var0, var1) : null);
      }
   }

   private static ObjectConstructor<? extends Collection<?>> newCollectionConstructor(Class<?> var0) {
      if (var0.isAssignableFrom(ArrayList.class)) {
         return ArrayList::new;
      } else if (var0.isAssignableFrom(LinkedHashSet.class)) {
         return LinkedHashSet::new;
      } else if (var0.isAssignableFrom(TreeSet.class)) {
         return TreeSet::new;
      } else {
         return var0.isAssignableFrom(ArrayDeque.class) ? ArrayDeque::new : null;
      }
   }

   private static boolean hasStringKeyType(Type var0) {
      if (!(var0 instanceof ParameterizedType)) {
         return true;
      }

      Type[] var1 = ((ParameterizedType)var0).getActualTypeArguments();
      return var1.length == 0 ? false : GsonTypes.getRawType(var1[0]) == String.class;
   }

   private static ObjectConstructor<? extends Map<?, Object>> newMapConstructor(Type var0, Class<?> var1) {
      if (var1.isAssignableFrom(LinkedTreeMap.class) && hasStringKeyType(var0)) {
         return () -> new LinkedTreeMap();
      } else if (var1.isAssignableFrom(LinkedHashMap.class)) {
         return LinkedHashMap::new;
      } else if (var1.isAssignableFrom(TreeMap.class)) {
         return TreeMap::new;
      } else if (var1.isAssignableFrom(ConcurrentHashMap.class)) {
         return ConcurrentHashMap::new;
      } else {
         return var1.isAssignableFrom(ConcurrentSkipListMap.class) ? ConcurrentSkipListMap::new : null;
      }
   }

   private <T> ObjectConstructor<T> newUnsafeAllocator(Class<? super T> var1) {
      if (this.useJdkUnsafe) {
         return () -> {
            try {
               return (T)UnsafeAllocator.INSTANCE.newInstance((Class)var1);
            } catch (Exception var2x) {
               throw new RuntimeException(
                  "Unable to create instance of "
                     + var1
                     + ". Registering an InstanceCreator or a TypeAdapter for this type, or adding a no-args constructor may fix this problem.",
                  var2x
               );
            }
         };
      }

      String var2 = "Unable to create instance of "
         + var1
         + "; usage of JDK Unsafe is disabled. Registering an InstanceCreator or a TypeAdapter for this type, adding a no-args constructor, or enabling usage of JDK Unsafe may fix this problem.";
      if (var1.getDeclaredConstructors().length == 0) {
         var2 = var2 + " Or adjust your R8 configuration to keep the no-args constructor of the class.";
      }

      return new ConstructorConstructor.ThrowingObjectConstructor<>(var2);
   }

   @Override
   public String toString() {
      return this.instanceCreators.toString();
   }

   static final class InstanceCreatorConstructor<T> implements ObjectConstructor<T> {
      private final InstanceCreator<T> instanceCreator;
      private final Type type;

      InstanceCreatorConstructor(InstanceCreator<T> var1, Type var2) {
         this.instanceCreator = var1;
         this.type = var2;
      }

      public T construct() {
         return (T)this.instanceCreator.createInstance(this.type);
      }
   }

   static final class ThrowingObjectConstructor<T> implements ObjectConstructor<T> {
      private final String exceptionMessage;

      ThrowingObjectConstructor(String var1) {
         this.exceptionMessage = var1;
      }

      public T construct() {
         throw new JsonIOException(this.exceptionMessage);
      }
   }
}
