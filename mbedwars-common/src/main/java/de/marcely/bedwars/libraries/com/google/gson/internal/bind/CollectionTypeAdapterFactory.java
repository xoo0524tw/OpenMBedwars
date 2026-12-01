package de.marcely.bedwars.libraries.com.google.gson.internal.bind;

import de.marcely.bedwars.libraries.com.google.gson.Gson;
import de.marcely.bedwars.libraries.com.google.gson.TypeAdapter;
import de.marcely.bedwars.libraries.com.google.gson.TypeAdapterFactory;
import de.marcely.bedwars.libraries.com.google.gson.internal.ConstructorConstructor;
import de.marcely.bedwars.libraries.com.google.gson.internal.GsonTypes;
import de.marcely.bedwars.libraries.com.google.gson.internal.ObjectConstructor;
import de.marcely.bedwars.libraries.com.google.gson.reflect.TypeToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonReader;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonWriter;
import java.lang.reflect.Type;
import java.util.Collection;

public final class CollectionTypeAdapterFactory implements TypeAdapterFactory {
   private final ConstructorConstructor constructorConstructor;

   public CollectionTypeAdapterFactory(ConstructorConstructor var1) {
      this.constructorConstructor = var1;
   }

   public <T> TypeAdapter<T> create(Gson var1, TypeToken<T> var2) {
      Type var3 = var2.getType();
      Class var4 = var2.getRawType();
      if (!Collection.class.isAssignableFrom(var4)) {
         return null;
      }

      Type var5 = GsonTypes.getCollectionElementType(var3, var4);
      TypeAdapter var6 = var1.getAdapter(TypeToken.get(var5));
      TypeAdapterRuntimeTypeWrapper var7 = new TypeAdapterRuntimeTypeWrapper(var1, var6, var5);
      boolean var8 = false;
      ObjectConstructor var9 = this.constructorConstructor.get(var2, var8);
      return new CollectionTypeAdapterFactory.Adapter(var7, var9);
   }

   static final class Adapter<E> extends TypeAdapter<Collection<E>> {
      private final TypeAdapter<E> elementTypeAdapter;
      private final ObjectConstructor<? extends Collection<E>> constructor;

      Adapter(TypeAdapter<E> var1, ObjectConstructor<? extends Collection<E>> var2) {
         this.elementTypeAdapter = var1;
         this.constructor = var2;
      }

      public Collection<E> read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         }

         Collection var2 = (Collection)this.constructor.construct();
         var1.beginArray();

         while (var1.hasNext()) {
            Object var3 = this.elementTypeAdapter.read(var1);
            var2.add(var3);
         }

         var1.endArray();
         return var2;
      }

      public void write(JsonWriter var1, Collection<E> var2) {
         if (var2 == null) {
            var1.nullValue();
         } else {
            var1.beginArray();

            for (Object var4 : var2) {
               this.elementTypeAdapter.write(var1, (E)var4);
            }

            var1.endArray();
         }
      }
   }
}
