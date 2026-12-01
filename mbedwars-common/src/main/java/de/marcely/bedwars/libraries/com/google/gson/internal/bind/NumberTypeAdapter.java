package de.marcely.bedwars.libraries.com.google.gson.internal.bind;

import de.marcely.bedwars.libraries.com.google.gson.Gson;
import de.marcely.bedwars.libraries.com.google.gson.JsonSyntaxException;
import de.marcely.bedwars.libraries.com.google.gson.ToNumberPolicy;
import de.marcely.bedwars.libraries.com.google.gson.ToNumberStrategy;
import de.marcely.bedwars.libraries.com.google.gson.TypeAdapter;
import de.marcely.bedwars.libraries.com.google.gson.TypeAdapterFactory;
import de.marcely.bedwars.libraries.com.google.gson.reflect.TypeToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonReader;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonWriter;

public final class NumberTypeAdapter extends TypeAdapter<Number> {
   private static final TypeAdapterFactory LAZILY_PARSED_NUMBER_FACTORY = newFactory(ToNumberPolicy.LAZILY_PARSED_NUMBER);
   private final ToNumberStrategy toNumberStrategy;

   private NumberTypeAdapter(ToNumberStrategy var1) {
      this.toNumberStrategy = var1;
   }

   private static TypeAdapterFactory newFactory(ToNumberStrategy var0) {
      final NumberTypeAdapter var1 = new NumberTypeAdapter(var0);
      return new TypeAdapterFactory() {
         public <T> TypeAdapter<T> create(Gson var1x, TypeToken<T> var2) {
            return var2.getRawType() == Number.class ? (TypeAdapter<T>)var1 : null;
         }
      };
   }

   public static TypeAdapterFactory getFactory(ToNumberStrategy var0) {
      return var0 == ToNumberPolicy.LAZILY_PARSED_NUMBER ? LAZILY_PARSED_NUMBER_FACTORY : newFactory(var0);
   }

   public Number read(JsonReader var1) { try {
      JsonToken var2 = var1.peek();
      switch (var2) {
         case NULL:
            var1.nextNull();
            return null;
         case NUMBER:
         case STRING:
            return this.toNumberStrategy.readNumber(var1);
         default:
            throw new JsonSyntaxException("Expecting number, got: " + var2 + "; at path " + var1.getPath());
      }
    } catch (Throwable _st) { throw NumberTypeAdapter._sneakyThrow(_st); } }

   public void write(JsonWriter var1, Number var2) {
      var1.value(var2);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
