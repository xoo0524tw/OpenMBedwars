package de.marcely.bedwars.libraries.com.google.gson;

import de.marcely.bedwars.annotation.CanIgnoreReturnValue;
import de.marcely.bedwars.libraries.com.google.gson.internal.Streams;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;

public abstract class JsonElement {
   @Deprecated
   public JsonElement() {
   }

   public abstract JsonElement deepCopy();

   public boolean isJsonArray() {
      return this instanceof JsonArray;
   }

   public boolean isJsonObject() {
      return this instanceof JsonObject;
   }

   public boolean isJsonPrimitive() {
      return this instanceof JsonPrimitive;
   }

   public boolean isJsonNull() {
      return this instanceof JsonNull;
   }

   public JsonObject getAsJsonObject() {
      if (this.isJsonObject()) {
         return (JsonObject)this;
      } else {
         throw new IllegalStateException("Not a JSON Object: " + this);
      }
   }

   public JsonArray getAsJsonArray() {
      if (this.isJsonArray()) {
         return (JsonArray)this;
      } else {
         throw new IllegalStateException("Not a JSON Array: " + this);
      }
   }

   public JsonPrimitive getAsJsonPrimitive() {
      if (this.isJsonPrimitive()) {
         return (JsonPrimitive)this;
      } else {
         throw new IllegalStateException("Not a JSON Primitive: " + this);
      }
   }

   @CanIgnoreReturnValue
   public JsonNull getAsJsonNull() {
      if (this.isJsonNull()) {
         return (JsonNull)this;
      } else {
         throw new IllegalStateException("Not a JSON Null: " + this);
      }
   }

   public boolean getAsBoolean() {
      throw new UnsupportedOperationException(this.getClass().getSimpleName());
   }

   public Number getAsNumber() {
      throw new UnsupportedOperationException(this.getClass().getSimpleName());
   }

   public String getAsString() {
      throw new UnsupportedOperationException(this.getClass().getSimpleName());
   }

   public double getAsDouble() {
      throw new UnsupportedOperationException(this.getClass().getSimpleName());
   }

   public float getAsFloat() {
      throw new UnsupportedOperationException(this.getClass().getSimpleName());
   }

   public long getAsLong() {
      throw new UnsupportedOperationException(this.getClass().getSimpleName());
   }

   public int getAsInt() {
      throw new UnsupportedOperationException(this.getClass().getSimpleName());
   }

   public byte getAsByte() {
      throw new UnsupportedOperationException(this.getClass().getSimpleName());
   }

   @Deprecated
   public char getAsCharacter() {
      throw new UnsupportedOperationException(this.getClass().getSimpleName());
   }

   public BigDecimal getAsBigDecimal() {
      throw new UnsupportedOperationException(this.getClass().getSimpleName());
   }

   public BigInteger getAsBigInteger() {
      throw new UnsupportedOperationException(this.getClass().getSimpleName());
   }

   public short getAsShort() {
      throw new UnsupportedOperationException(this.getClass().getSimpleName());
   }

   @Override
   public String toString() {
      try {
         StringBuilder var1 = new StringBuilder();
         JsonWriter var2 = new JsonWriter(Streams.writerForAppendable(var1));
         var2.setStrictness(Strictness.LENIENT);
         Streams.write(this, var2);
         if (false) {
            throw new IOException();
         }
         return var1.toString();
      } catch (IOException var3) {
         throw new AssertionError(var3);
      }
   }
}
