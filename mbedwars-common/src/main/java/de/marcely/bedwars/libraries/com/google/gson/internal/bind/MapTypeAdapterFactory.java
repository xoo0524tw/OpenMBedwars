package de.marcely.bedwars.libraries.com.google.gson.internal.bind;

import de.marcely.bedwars.libraries.com.google.gson.Gson;
import de.marcely.bedwars.libraries.com.google.gson.JsonElement;
import de.marcely.bedwars.libraries.com.google.gson.JsonPrimitive;
import de.marcely.bedwars.libraries.com.google.gson.JsonSyntaxException;
import de.marcely.bedwars.libraries.com.google.gson.TypeAdapter;
import de.marcely.bedwars.libraries.com.google.gson.TypeAdapterFactory;
import de.marcely.bedwars.libraries.com.google.gson.internal.ConstructorConstructor;
import de.marcely.bedwars.libraries.com.google.gson.internal.GsonTypes;
import de.marcely.bedwars.libraries.com.google.gson.internal.JsonReaderInternalAccess;
import de.marcely.bedwars.libraries.com.google.gson.internal.ObjectConstructor;
import de.marcely.bedwars.libraries.com.google.gson.internal.Streams;
import de.marcely.bedwars.libraries.com.google.gson.reflect.TypeToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonReader;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonWriter;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Map;
import java.util.Map.Entry;

public final class MapTypeAdapterFactory implements TypeAdapterFactory {
   private final ConstructorConstructor constructorConstructor;
   final boolean complexMapKeySerialization;

   public MapTypeAdapterFactory(ConstructorConstructor var1, boolean var2) {
      this.constructorConstructor = var1;
      this.complexMapKeySerialization = var2;
   }

   public <T> TypeAdapter<T> create(Gson var1, TypeToken<T> var2) {
      Type var3 = var2.getType();
      Class var4 = var2.getRawType();
      if (!Map.class.isAssignableFrom(var4)) {
         return null;
      }

      Type[] var5 = GsonTypes.getMapKeyAndValueTypes(var3, var4);
      Type var6 = var5[0];
      Type var7 = var5[1];
      TypeAdapter var8 = this.getKeyAdapter(var1, var6);
      TypeAdapterRuntimeTypeWrapper var9 = new TypeAdapterRuntimeTypeWrapper(var1, var8, var6);
      TypeAdapter var10 = var1.getAdapter(TypeToken.get(var7));
      TypeAdapterRuntimeTypeWrapper var11 = new TypeAdapterRuntimeTypeWrapper(var1, var10, var7);
      boolean var12 = false;
      ObjectConstructor var13 = this.constructorConstructor.get(var2, var12);
      return new MapTypeAdapterFactory.Adapter(var9, var11, var13);
   }

   private TypeAdapter<?> getKeyAdapter(Gson var1, Type var2) {
      return var2 != boolean.class && var2 != Boolean.class ? var1.getAdapter(TypeToken.get(var2)) : TypeAdapters.BOOLEAN_AS_STRING;
   }

   final class Adapter<K, V> extends TypeAdapter<Map<K, V>> {
      private final TypeAdapter<K> keyTypeAdapter;
      private final TypeAdapter<V> valueTypeAdapter;
      private final ObjectConstructor<? extends Map<K, V>> constructor;

      Adapter(TypeAdapter<K> var2, TypeAdapter<V> var3, ObjectConstructor<? extends Map<K, V>> var4) {
         this.keyTypeAdapter = var2;
         this.valueTypeAdapter = var3;
         this.constructor = var4;
      }

      public Map<K, V> read(JsonReader var1) {
         JsonToken var2 = var1.peek();
         if (var2 == JsonToken.NULL) {
            var1.nextNull();
            return null;
         }

         Map var3 = (Map)this.constructor.construct();
         if (var2 == JsonToken.BEGIN_ARRAY) {
            var1.beginArray();

            while (var1.hasNext()) {
               var1.beginArray();
               Object var4 = this.keyTypeAdapter.read(var1);
               Object var5 = this.valueTypeAdapter.read(var1);
               if (var3.containsKey(var4)) {
                  throw new JsonSyntaxException("duplicate key: " + var4);
               }

               var3.put(var4, var5);
               var1.endArray();
            }

            var1.endArray();
         } else {
            var1.beginObject();

            while (var1.hasNext()) {
               JsonReaderInternalAccess.INSTANCE.promoteNameToValue(var1);
               Object var6 = this.keyTypeAdapter.read(var1);
               Object var7 = this.valueTypeAdapter.read(var1);
               if (var3.containsKey(var6)) {
                  throw new JsonSyntaxException("duplicate key: " + var6);
               }

               var3.put(var6, var7);
            }

            var1.endObject();
         }

         return var3;
      }

      public void write(JsonWriter var1, Map<K, V> var2) {
         if (var2 == null) {
            var1.nullValue();
         } else if (!MapTypeAdapterFactory.this.complexMapKeySerialization) {
            var1.beginObject();

            for (Entry var10 : var2.entrySet()) {
               var1.name(String.valueOf(var10.getKey()));
               this.valueTypeAdapter.write(var1, (V)var10.getValue());
            }

            var1.endObject();
         } else {
            boolean var3 = false;
            ArrayList var4 = new ArrayList(var2.size());
            ArrayList var5 = new ArrayList(var2.size());

            for (Entry var7 : var2.entrySet()) {
               JsonElement var8 = this.keyTypeAdapter.toJsonTree((K)var7.getKey());
               var4.add(var8);
               var5.add(var7.getValue());
               var3 |= var8.isJsonArray() || var8.isJsonObject();
            }

            if (var3) {
               var1.beginArray();
               int var11 = 0;

               for (int var13 = var4.size(); var11 < var13; var11++) {
                  var1.beginArray();
                  Streams.write((JsonElement)var4.get(var11), var1);
                  this.valueTypeAdapter.write(var1, (V)var5.get(var11));
                  var1.endArray();
               }

               var1.endArray();
            } else {
               var1.beginObject();
               int var12 = 0;

               for (int var14 = var4.size(); var12 < var14; var12++) {
                  JsonElement var15 = (JsonElement)var4.get(var12);
                  var1.name(this.keyToString(var15));
                  this.valueTypeAdapter.write(var1, (V)var5.get(var12));
               }

               var1.endObject();
            }
         }
      }

      private String keyToString(JsonElement var1) {
         if (var1.isJsonPrimitive()) {
            JsonPrimitive var2 = var1.getAsJsonPrimitive();
            if (var2.isNumber()) {
               return String.valueOf(var2.getAsNumber());
            } else if (var2.isBoolean()) {
               return Boolean.toString(var2.getAsBoolean());
            } else if (var2.isString()) {
               return var2.getAsString();
            } else {
               throw new AssertionError();
            }
         } else if (var1.isJsonNull()) {
            return "null";
         } else {
            throw new AssertionError();
         }
      }
   }
}
