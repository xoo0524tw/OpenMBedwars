package de.marcely.bedwars.libraries.com.google.gson;

import de.marcely.bedwars.libraries.com.google.gson.internal.bind.TypeAdapters;

public enum LongSerializationPolicy {
   DEFAULT {
      @Override
      public JsonElement serialize(Long var1) {
         return (JsonElement)(var1 == null ? JsonNull.INSTANCE : new JsonPrimitive(var1));
      }

      @Override
      TypeAdapter<Number> typeAdapter() {
         return TypeAdapters.LONG;
      }
   },
   STRING {
      @Override
      public JsonElement serialize(Long var1) {
         return (JsonElement)(var1 == null ? JsonNull.INSTANCE : new JsonPrimitive(var1.toString()));
      }

      @Override
      TypeAdapter<Number> typeAdapter() {
         return TypeAdapters.LONG_AS_STRING;
      }
   };

   LongSerializationPolicy() {
   }

   public abstract JsonElement serialize(Long var1);

   abstract TypeAdapter<Number> typeAdapter();
}
