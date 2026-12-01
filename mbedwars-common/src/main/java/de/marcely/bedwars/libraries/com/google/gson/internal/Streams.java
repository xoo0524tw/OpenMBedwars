package de.marcely.bedwars.libraries.com.google.gson.internal;

import de.marcely.bedwars.libraries.com.google.gson.JsonElement;
import de.marcely.bedwars.libraries.com.google.gson.JsonIOException;
import de.marcely.bedwars.libraries.com.google.gson.JsonNull;
import de.marcely.bedwars.libraries.com.google.gson.JsonSyntaxException;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.JsonElementTypeAdapter;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonReader;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonWriter;
import de.marcely.bedwars.libraries.com.google.gson.stream.MalformedJsonException;
import java.io.Closeable;
import java.io.EOFException;
import java.io.Flushable;
import java.io.IOException;
import java.io.Writer;
import java.util.Objects;

public final class Streams {
   private Streams() {
      throw new UnsupportedOperationException();
   }

   public static JsonElement parse(JsonReader var0) {
      boolean var1 = true;

      try { if (false) throw (MalformedJsonException)null; if (false) throw (EOFException)null;
         JsonToken var2 = var0.peek();
         var1 = false;
         return JsonElementTypeAdapter.ADAPTER.read(var0);
      } catch (EOFException var3) {
         if (var1) {
            return JsonNull.INSTANCE;
         } else {
            throw new JsonSyntaxException(var3);
         }
      } catch (MalformedJsonException var4) {
         throw new JsonSyntaxException(var4);
      } catch (IOException var5) {
         throw new JsonIOException(var5);
      } catch (NumberFormatException var6) {
         throw new JsonSyntaxException(var6);
      }
   }

   public static void write(JsonElement var0, JsonWriter var1) {
      JsonElementTypeAdapter.ADAPTER.write(var1, var0);
   }

   public static Writer writerForAppendable(Appendable var0) {
      return var0 instanceof Writer ? (Writer)var0 : new Streams.AppendableWriter(var0);
   }

   static final class AppendableWriter extends Writer {
      private final Appendable appendable;
      private final Streams.AppendableWriter.CurrentWrite currentWrite = new Streams.AppendableWriter.CurrentWrite();

      AppendableWriter(Appendable var1) {
         this.appendable = var1;
      }

      @Override
      public void write(char[] var1, int var2, int var3) { try {
         this.currentWrite.setChars(var1);
         this.appendable.append(this.currentWrite, var2, var2 + var3);
       } catch (Throwable _st) { throw Streams._sneakyThrow(_st); } }

      @Override
      public void flush() { try {
         if (this.appendable instanceof Flushable) {
            ((Flushable)this.appendable).flush();
         }
       } catch (Throwable _st) { throw Streams._sneakyThrow(_st); } }

      @Override
      public void close() { try {
         if (this.appendable instanceof Closeable) {
            ((Closeable)this.appendable).close();
         }
       } catch (Throwable _st) { throw Streams._sneakyThrow(_st); } }

      @Override
      public void write(int var1) { try {
         this.appendable.append((char)var1);
       } catch (Throwable _st) { throw Streams._sneakyThrow(_st); } }

      @Override
      public void write(String var1, int var2, int var3) { try {
         Objects.requireNonNull(var1);
         this.appendable.append(var1, var2, var2 + var3);
       } catch (Throwable _st) { throw Streams._sneakyThrow(_st); } }

      @Override
      public Writer append(CharSequence var1) { try {
         this.appendable.append(var1);
         return this;
       } catch (Throwable _st) { throw Streams._sneakyThrow(_st); } }

      @Override
      public Writer append(CharSequence var1, int var2, int var3) { try {
         this.appendable.append(var1, var2, var3);
         return this;
       } catch (Throwable _st) { throw Streams._sneakyThrow(_st); } }

      static class CurrentWrite implements CharSequence {
         private char[] chars;
         private String cachedString;

         private CurrentWrite() {
         }

         void setChars(char[] var1) {
            this.chars = var1;
            this.cachedString = null;
         }

         @Override
         public int length() {
            return this.chars.length;
         }

         @Override
         public char charAt(int var1) {
            return this.chars[var1];
         }

         @Override
         public CharSequence subSequence(int var1, int var2) {
            return new String(this.chars, var1, var2 - var1);
         }

         @Override
         public String toString() {
            if (this.cachedString == null) {
               this.cachedString = new String(this.chars);
            }

            return this.cachedString;
         }
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
