package de.marcely.bedwars.libraries.com.google.gson.internal.bind;

import de.marcely.bedwars.libraries.com.google.gson.Gson;
import de.marcely.bedwars.libraries.com.google.gson.TypeAdapter;
import de.marcely.bedwars.libraries.com.google.gson.TypeAdapterFactory;
import de.marcely.bedwars.libraries.com.google.gson.internal.GsonTypes;
import de.marcely.bedwars.libraries.com.google.gson.reflect.TypeToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonReader;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonWriter;
import java.lang.reflect.Array;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Type;
import java.util.ArrayList;

public final class ArrayTypeAdapter<E> extends TypeAdapter<Object> {
   public static final TypeAdapterFactory FACTORY = new TypeAdapterFactory() {
      public <T> TypeAdapter<T> create(Gson var1, TypeToken<T> var2) {
         Type var3 = var2.getType();
         if (var3 instanceof GenericArrayType || var3 instanceof Class && ((Class)var3).isArray()) {
            Type var4 = GsonTypes.getArrayComponentType(var3);
            TypeAdapter var5 = var1.getAdapter(TypeToken.get(var4));
            return new ArrayTypeAdapter(var1, var5, GsonTypes.getRawType(var4));
         } else {
            return null;
         }
      }
   };
   private final Class<E> componentType;
   private final TypeAdapter<E> componentTypeAdapter;

   public ArrayTypeAdapter(Gson var1, TypeAdapter<E> var2, Class<E> var3) {
      this.componentTypeAdapter = new TypeAdapterRuntimeTypeWrapper(var1, var2, var3);
      this.componentType = var3;
   }

   @Override
   public Object read(JsonReader var1) {
      if (var1.peek() == JsonToken.NULL) {
         var1.nextNull();
         return null;
      }

      ArrayList var2 = new ArrayList();
      var1.beginArray();

      while (var1.hasNext()) {
         Object var3 = this.componentTypeAdapter.read(var1);
         var2.add(var3);
      }

      var1.endArray();
      int var6 = var2.size();
      if (!this.componentType.isPrimitive()) {
         Object[] var7 = (Object[])Array.newInstance(this.componentType, var6);
         return var2.toArray(var7);
      }

      Object var4 = Array.newInstance(this.componentType, var6);

      for (int var5 = 0; var5 < var6; var5++) {
         Array.set(var4, var5, var2.get(var5));
      }

      return var4;
   }

   @Override
   public void write(JsonWriter var1, Object var2) {
      if (var2 == null) {
         var1.nullValue();
      } else {
         var1.beginArray();
         int var3 = 0;

         for (int var4 = Array.getLength(var2); var3 < var4; var3++) {
            Object var5 = Array.get(var2, var3);
            this.componentTypeAdapter.write(var1, (E)var5);
         }

         var1.endArray();
      }
   }
}
