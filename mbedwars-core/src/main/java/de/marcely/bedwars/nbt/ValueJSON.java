package de.marcely.bedwars.nbt;

import de.marcely.bedwars.libraries.com.google.gson.JsonArray;
import de.marcely.bedwars.libraries.com.google.gson.JsonElement;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.libraries.com.google.gson.JsonPrimitive;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Map.Entry;
import de.marcely.bedwars.nbt.value.ByteValue;
import de.marcely.bedwars.nbt.value.CollectionValue;
import de.marcely.bedwars.nbt.value.DoubleValue;
import de.marcely.bedwars.nbt.value.IntValue;
import de.marcely.bedwars.nbt.value.LongValue;
import de.marcely.bedwars.nbt.value.ShortValue;
import de.marcely.bedwars.nbt.value.StringValue;

@Deprecated
public final class ValueJSON {
   public static JsonElement toJson(ValueBase var0) {
      switch (var0.getType()) {
         case BYTE:
            return new JsonPrimitive(var0.asByte());
         case SHORT:
            return new JsonPrimitive(var0.asShort());
         case INTEGER:
            return new JsonPrimitive(var0.asInt());
         case LONG:
            return new JsonPrimitive(var0.asLong());
         case FLOAT:
            return new JsonPrimitive(var0.asFloat());
         case DOUBLE:
            return new JsonPrimitive(var0.asDouble());
         case STRING:
            return new JsonPrimitive(var0.asString());
         case BOOLEAN:
            return new JsonPrimitive(var0.asBoolean());
         case COLLECTION:
            JsonArray var11 = new JsonArray();

            for (ValueBase var21 : var0.asList()) {
               var11.add(toJson(var21));
            }

            return var11;
         case ARRAY_BYTE:
            JsonArray var10 = new JsonArray();

            for (byte var27 : var0.asByteArray()) {
               var10.add(var27);
            }

            return var10;
         case ARRAY_INTEGER:
            JsonArray var9 = new JsonArray();

            for (int var26 : var0.asIntArray()) {
               var9.add(var26);
            }

            return var9;
         case COMPOUND:
            JsonObject var8 = new JsonObject();

            for (Entry var18 : var0.asEntries()) {
               var8.add((String)var18.getKey(), toJson((ValueBase)var18.getValue()));
            }

            return var8;
         case ARRAY_LONG:
            JsonArray var7 = new JsonArray();

            for (long var25 : var0.asLongArray()) {
               var7.add(var25);
            }

            return var7;
         case ARRAY_SHORT:
            JsonArray var1 = new JsonArray();

            for (short var5 : var0.asShortArray()) {
               var1.add(var5);
            }

            return var1;
         default:
            throw new IllegalStateException("Missing implementation");
      }
   }

   @Nullable
   public static ValueBase fromJson(JsonElement var0) {
      if (var0.isJsonNull()) {
         throw new NullPointerException("element is JsonNull");
      }

      if (var0.isJsonPrimitive()) {
         JsonPrimitive var4 = (JsonPrimitive)var0;
         if (var4.isBoolean()) {
            return new BooleanValue(var4.getAsBoolean());
         } else if (var4.isString()) {
            return new StringValue(var4.getAsString());
         } else {
            Number var2 = var4.getAsNumber();
            if (var2.doubleValue() % 1.0 != 0.0) {
               return new DoubleValue(var2.doubleValue());
            } else if (Math.abs(var2.longValue()) <= 127L) {
               return new ByteValue(var2.byteValue());
            } else if (Math.abs(var2.longValue()) <= 32767L) {
               return new ShortValue(var2.shortValue());
            } else {
               return (ValueBase)(Math.abs(var2.longValue()) <= 2147483647L ? new IntValue(var2.intValue()) : new LongValue(var2.longValue()));
            }
         }
      } else if (var0.isJsonArray()) {
         CollectionValue var3 = new CollectionValue();
         var0.getAsJsonArray().forEach(var1x -> var3.add(fromJson(var1x)));
         return var3;
      } else {
         CompoundValue var1 = new CompoundValue();
         var0.getAsJsonObject().entrySet().forEach(var1x -> var1.put((String)var1x.getKey(), fromJson((JsonElement)var1x.getValue())));
         return var1;
      }
   }
}
