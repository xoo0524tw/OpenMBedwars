package de.marcely.bedwars.libraries.com.google.gson;

import de.marcely.bedwars.libraries.com.google.gson.internal.Streams;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.JsonTreeReader;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.JsonTreeWriter;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonReader;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.Writer;

public abstract class TypeAdapter<T> {
   public abstract void write(JsonWriter var1, T var2);

   public final void toJson(Writer var1, T var2) {
      JsonWriter var3 = new JsonWriter(var1);
      this.write(var3, (T)var2);
   }

   public final String toJson(T var1) {
      StringBuilder var2 = new StringBuilder();

      try {
         this.toJson(Streams.writerForAppendable(var2), (T)var1);
         if (false) {
            throw new IOException();
         }
      } catch (IOException var4) {
         throw new JsonIOException(var4);
      }

      return var2.toString();
   }

   public final JsonElement toJsonTree(T var1) {
      try {
         JsonTreeWriter var2 = new JsonTreeWriter();
         this.write(var2, (T)var1);
         if (false) {
            throw new IOException();
         }
         return var2.get();
      } catch (IOException var3) {
         throw new JsonIOException(var3);
      }
   }

   public abstract T read(JsonReader var1);

   public final T fromJson(Reader var1) {
      JsonReader var2 = new JsonReader(var1);
      return this.read(var2);
   }

   public final T fromJson(String var1) {
      return this.fromJson(new StringReader(var1));
   }

   public final T fromJsonTree(JsonElement var1) {
      try {
         JsonTreeReader var2 = new JsonTreeReader(var1);
         if (false) {
            throw new IOException();
         }
         return this.read(var2);
      } catch (IOException var3) {
         throw new JsonIOException(var3);
      }
   }

   public final TypeAdapter<T> nullSafe() {
      return !(this instanceof TypeAdapter.NullSafeTypeAdapter) ? new TypeAdapter.NullSafeTypeAdapter() : this;
   }

   final class NullSafeTypeAdapter extends TypeAdapter<T> {
      private NullSafeTypeAdapter() {
      }

      @Override
      public void write(JsonWriter var1, T var2) {
         if (var2 == null) {
            var1.nullValue();
         } else {
            TypeAdapter.this.write(var1, (T)var2);
         }
      }

      @Override
      public T read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         } else {
            return TypeAdapter.this.read(var1);
         }
      }

      @Override
      public String toString() {
         return "NullSafeTypeAdapter[" + TypeAdapter.this + "]";
      }
   }
}
