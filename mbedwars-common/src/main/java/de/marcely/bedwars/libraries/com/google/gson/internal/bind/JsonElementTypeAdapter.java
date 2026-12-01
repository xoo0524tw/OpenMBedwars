package de.marcely.bedwars.libraries.com.google.gson.internal.bind;

import de.marcely.bedwars.libraries.com.google.gson.JsonArray;
import de.marcely.bedwars.libraries.com.google.gson.JsonElement;
import de.marcely.bedwars.libraries.com.google.gson.JsonNull;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.libraries.com.google.gson.JsonPrimitive;
import de.marcely.bedwars.libraries.com.google.gson.TypeAdapter;
import de.marcely.bedwars.libraries.com.google.gson.internal.LazilyParsedNumber;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonReader;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonWriter;
import java.util.ArrayDeque;
import java.util.Map.Entry;

public class JsonElementTypeAdapter extends TypeAdapter<JsonElement> {
   public static final JsonElementTypeAdapter ADAPTER = new JsonElementTypeAdapter();

   private JsonElementTypeAdapter() {
   }

   private JsonElement tryBeginNesting(JsonReader var1, JsonToken var2) {
      switch (var2) {
         case BEGIN_ARRAY:
            var1.beginArray();
            return new JsonArray();
         case BEGIN_OBJECT:
            var1.beginObject();
            return new JsonObject();
         default:
            return null;
      }
   }

   private JsonElement readTerminal(JsonReader var1, JsonToken var2) {
      switch (var2) {
         case STRING:
            return new JsonPrimitive(var1.nextString());
         case NUMBER:
            String var3 = var1.nextString();
            return new JsonPrimitive(new LazilyParsedNumber(var3));
         case BOOLEAN:
            return new JsonPrimitive(var1.nextBoolean());
         case NULL:
            var1.nextNull();
            return JsonNull.INSTANCE;
         default:
            throw new IllegalStateException("Unexpected token: " + var2);
      }
   }

   public JsonElement read(JsonReader var1) {
      if (var1 instanceof JsonTreeReader) {
         return ((JsonTreeReader)var1).nextJsonElement();
      }

      JsonToken var3 = var1.peek();
      JsonElement var2 = this.tryBeginNesting(var1, var3);
      if (var2 == null) {
         return this.readTerminal(var1, var3);
      }

      ArrayDeque var4 = new ArrayDeque();

      while (true) {
         while (!var1.hasNext()) {
            if (var2 instanceof JsonArray) {
               var1.endArray();
            } else {
               var1.endObject();
            }

            if (var4.isEmpty()) {
               return var2;
            }

            var2 = (JsonElement)var4.removeLast();
         }

         String var5 = null;
         if (var2 instanceof JsonObject) {
            var5 = var1.nextName();
         }

         var3 = var1.peek();
         JsonElement var6 = this.tryBeginNesting(var1, var3);
         boolean var7 = var6 != null;
         if (var6 == null) {
            var6 = this.readTerminal(var1, var3);
         }

         if (var2 instanceof JsonArray) {
            ((JsonArray)var2).add(var6);
         } else {
            ((JsonObject)var2).add(var5, var6);
         }

         if (var7) {
            var4.addLast(var2);
            var2 = var6;
         }
      }
   }

   public void write(JsonWriter var1, JsonElement var2) {
      if (var2 == null || var2.isJsonNull()) {
         var1.nullValue();
      } else if (var2.isJsonPrimitive()) {
         JsonPrimitive var3 = var2.getAsJsonPrimitive();
         if (var3.isNumber()) {
            var1.value(var3.getAsNumber());
         } else if (var3.isBoolean()) {
            var1.value(var3.getAsBoolean());
         } else {
            var1.value(var3.getAsString());
         }
      } else if (var2.isJsonArray()) {
         var1.beginArray();

         for (JsonElement var4 : var2.getAsJsonArray()) {
            this.write(var1, var4);
         }

         var1.endArray();
      } else {
         if (!var2.isJsonObject()) {
            throw new IllegalArgumentException("Couldn't write " + var2.getClass());
         }

         var1.beginObject();

         for (Entry var7 : var2.getAsJsonObject().entrySet()) {
            var1.name((String)var7.getKey());
            this.write(var1, (JsonElement)var7.getValue());
         }

         var1.endObject();
      }
   }
}
