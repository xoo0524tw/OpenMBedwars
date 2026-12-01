package de.marcely.bedwars.libraries.com.google.gson.internal.bind;

import de.marcely.bedwars.libraries.com.google.gson.Gson;
import de.marcely.bedwars.libraries.com.google.gson.JsonElement;
import de.marcely.bedwars.libraries.com.google.gson.JsonIOException;
import de.marcely.bedwars.libraries.com.google.gson.JsonSyntaxException;
import de.marcely.bedwars.libraries.com.google.gson.TypeAdapter;
import de.marcely.bedwars.libraries.com.google.gson.TypeAdapterFactory;
import de.marcely.bedwars.libraries.com.google.gson.internal.LazilyParsedNumber;
import de.marcely.bedwars.libraries.com.google.gson.internal.NumberLimits;
import de.marcely.bedwars.libraries.com.google.gson.internal.TroubleshootingGuide;
import de.marcely.bedwars.libraries.com.google.gson.reflect.TypeToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonReader;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonWriter;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Calendar;
import java.util.Currency;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.StringTokenizer;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicLongArray;

public final class TypeAdapters {
   public static final TypeAdapter<Class> CLASS = (new TypeAdapter<Class>() {
         public void write(JsonWriter var1, Class var2) {
            throw new UnsupportedOperationException(
               "Attempted to serialize java.lang.Class: "
                  + var2.getName()
                  + ". Forgot to register a type adapter?\nSee "
                  + TroubleshootingGuide.createUrl("java-lang-class-unsupported")
            );
         }

         public Class read(JsonReader var1) {
            throw new UnsupportedOperationException(
               "Attempted to deserialize a java.lang.Class. Forgot to register a type adapter?\nSee "
                  + TroubleshootingGuide.createUrl("java-lang-class-unsupported")
            );
         }
      })
      .nullSafe();
   public static final TypeAdapterFactory CLASS_FACTORY = newFactory(Class.class, CLASS);
   public static final TypeAdapter<BitSet> BIT_SET = (new TypeAdapter<BitSet>() {
      public BitSet read(JsonReader var1) {
         BitSet var2 = new BitSet();
         var1.beginArray();
         int var3 = 0;

         for (JsonToken var4 = var1.peek(); var4 != JsonToken.END_ARRAY; var4 = var1.peek()) {
            boolean var5;
            switch (var4) {
               case NUMBER:
               case STRING:
                  int var6 = var1.nextInt();
                  if (var6 == 0) {
                     var5 = false;
                  } else {
                     if (var6 != 1) {
                        throw new JsonSyntaxException("Invalid bitset value " + var6 + ", expected 0 or 1; at path " + var1.getPreviousPath());
                     }

                     var5 = true;
                  }
                  break;
               case BOOLEAN:
                  var5 = var1.nextBoolean();
                  break;
               default:
                  throw new JsonSyntaxException("Invalid bitset value type: " + var4 + "; at path " + var1.getPath());
            }

            if (var5) {
               var2.set(var3);
            }

            var3++;
         }

         var1.endArray();
         return var2;
      }

      public void write(JsonWriter var1, BitSet var2) {
         var1.beginArray();
         int var3 = 0;

         for (int var4 = var2.length(); var3 < var4; var3++) {
            int var5 = var2.get(var3) ? 1 : 0;
            var1.value(var5);
         }

         var1.endArray();
      }
   }).nullSafe();
   public static final TypeAdapterFactory BIT_SET_FACTORY = newFactory(BitSet.class, BIT_SET);
   public static final TypeAdapter<Boolean> BOOLEAN = new TypeAdapter<Boolean>() {
      public Boolean read(JsonReader var1) {
         JsonToken var2 = var1.peek();
         if (var2 == JsonToken.NULL) {
            var1.nextNull();
            return null;
         } else {
            return var2 == JsonToken.STRING ? Boolean.parseBoolean(var1.nextString()) : var1.nextBoolean();
         }
      }

      public void write(JsonWriter var1, Boolean var2) {
         var1.value(var2);
      }
   };
   public static final TypeAdapter<Boolean> BOOLEAN_AS_STRING = new TypeAdapter<Boolean>() {
      public Boolean read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         } else {
            return Boolean.valueOf(var1.nextString());
         }
      }

      public void write(JsonWriter var1, Boolean var2) {
         var1.value(var2 == null ? "null" : var2.toString());
      }
   };
   public static final TypeAdapterFactory BOOLEAN_FACTORY = newFactory(boolean.class, Boolean.class, BOOLEAN);
   public static final TypeAdapter<Number> BYTE = new TypeAdapter<Number>() {
      public Number read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         }

         int var2;
         try {
            var2 = var1.nextInt();
         } catch (NumberFormatException var4) {
            throw new JsonSyntaxException(var4);
         }

         if (var2 <= 255 && var2 >= -128) {
            return (byte)var2;
         } else {
            throw new JsonSyntaxException("Lossy conversion from " + var2 + " to byte; at path " + var1.getPreviousPath());
         }
      }

      public void write(JsonWriter var1, Number var2) {
         if (var2 == null) {
            var1.nullValue();
         } else {
            var1.value(var2.byteValue());
         }
      }
   };
   public static final TypeAdapterFactory BYTE_FACTORY = newFactory(byte.class, Byte.class, BYTE);
   public static final TypeAdapter<Number> SHORT = new TypeAdapter<Number>() {
      public Number read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         }

         int var2;
         try {
            var2 = var1.nextInt();
         } catch (NumberFormatException var4) {
            throw new JsonSyntaxException(var4);
         }

         if (var2 <= 65535 && var2 >= -32768) {
            return (short)var2;
         } else {
            throw new JsonSyntaxException("Lossy conversion from " + var2 + " to short; at path " + var1.getPreviousPath());
         }
      }

      public void write(JsonWriter var1, Number var2) {
         if (var2 == null) {
            var1.nullValue();
         } else {
            var1.value(var2.shortValue());
         }
      }
   };
   public static final TypeAdapterFactory SHORT_FACTORY = newFactory(short.class, Short.class, SHORT);
   public static final TypeAdapter<Number> INTEGER = new TypeAdapter<Number>() {
      public Number read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         }

         try {
            return var1.nextInt();
         } catch (NumberFormatException var3) {
            throw new JsonSyntaxException(var3);
         }
      }

      public void write(JsonWriter var1, Number var2) {
         if (var2 == null) {
            var1.nullValue();
         } else {
            var1.value(var2.intValue());
         }
      }
   };
   public static final TypeAdapterFactory INTEGER_FACTORY = newFactory(int.class, Integer.class, INTEGER);
   public static final TypeAdapter<AtomicInteger> ATOMIC_INTEGER = (new TypeAdapter<AtomicInteger>() {
      public AtomicInteger read(JsonReader var1) {
         try {
            return new AtomicInteger(var1.nextInt());
         } catch (NumberFormatException var3) {
            throw new JsonSyntaxException(var3);
         }
      }

      public void write(JsonWriter var1, AtomicInteger var2) {
         var1.value(var2.get());
      }
   }).nullSafe();
   public static final TypeAdapterFactory ATOMIC_INTEGER_FACTORY = newFactory(AtomicInteger.class, ATOMIC_INTEGER);
   public static final TypeAdapter<AtomicBoolean> ATOMIC_BOOLEAN = (new TypeAdapter<AtomicBoolean>() {
      public AtomicBoolean read(JsonReader var1) {
         return new AtomicBoolean(var1.nextBoolean());
      }

      public void write(JsonWriter var1, AtomicBoolean var2) {
         var1.value(var2.get());
      }
   }).nullSafe();
   public static final TypeAdapterFactory ATOMIC_BOOLEAN_FACTORY = newFactory(AtomicBoolean.class, ATOMIC_BOOLEAN);
   public static final TypeAdapter<AtomicIntegerArray> ATOMIC_INTEGER_ARRAY = (new TypeAdapter<AtomicIntegerArray>() {
      public AtomicIntegerArray read(JsonReader var1) {
         ArrayList var2 = new ArrayList();
         var1.beginArray();

         while (var1.hasNext()) {
            try {
               int var3 = var1.nextInt();
               var2.add(var3);
            } catch (NumberFormatException var6) {
               throw new JsonSyntaxException(var6);
            }
         }

         var1.endArray();
         int var7 = var2.size();
         AtomicIntegerArray var4 = new AtomicIntegerArray(var7);

         for (int var5 = 0; var5 < var7; var5++) {
            var4.set(var5, (Integer)var2.get(var5));
         }

         return var4;
      }

      public void write(JsonWriter var1, AtomicIntegerArray var2) {
         var1.beginArray();
         int var3 = 0;

         for (int var4 = var2.length(); var3 < var4; var3++) {
            var1.value(var2.get(var3));
         }

         var1.endArray();
      }
   }).nullSafe();
   public static final TypeAdapterFactory ATOMIC_INTEGER_ARRAY_FACTORY = newFactory(AtomicIntegerArray.class, ATOMIC_INTEGER_ARRAY);
   public static final TypeAdapter<Number> LONG = new TypeAdapter<Number>() {
      public Number read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         }

         try {
            return var1.nextLong();
         } catch (NumberFormatException var3) {
            throw new JsonSyntaxException(var3);
         }
      }

      public void write(JsonWriter var1, Number var2) {
         if (var2 == null) {
            var1.nullValue();
         } else {
            var1.value(var2.longValue());
         }
      }
   };
   public static final TypeAdapter<Number> LONG_AS_STRING = new TypeAdapter<Number>() {
      public Number read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         } else {
            return var1.nextLong();
         }
      }

      public void write(JsonWriter var1, Number var2) {
         if (var2 == null) {
            var1.nullValue();
         } else {
            var1.value(var2.toString());
         }
      }
   };
   public static final TypeAdapter<Number> FLOAT = new TypeAdapters.FloatAdapter(false);
   public static final TypeAdapter<Number> FLOAT_STRICT = new TypeAdapters.FloatAdapter(true);
   public static final TypeAdapter<Number> DOUBLE = new TypeAdapters.DoubleAdapter(false);
   public static final TypeAdapter<Number> DOUBLE_STRICT = new TypeAdapters.DoubleAdapter(true);
   public static final TypeAdapter<Character> CHARACTER = new TypeAdapter<Character>() {
      public Character read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         } else {
            String var2 = var1.nextString();
            if (var2.length() != 1) {
               throw new JsonSyntaxException("Expecting character, got: " + var2 + "; at " + var1.getPreviousPath());
            } else {
               return var2.charAt(0);
            }
         }
      }

      public void write(JsonWriter var1, Character var2) {
         var1.value(var2 == null ? null : String.valueOf(var2));
      }
   };
   public static final TypeAdapterFactory CHARACTER_FACTORY = newFactory(char.class, Character.class, CHARACTER);
   public static final TypeAdapter<String> STRING = new TypeAdapter<String>() {
      public String read(JsonReader var1) {
         JsonToken var2 = var1.peek();
         if (var2 == JsonToken.NULL) {
            var1.nextNull();
            return null;
         } else {
            return var2 == JsonToken.BOOLEAN ? Boolean.toString(var1.nextBoolean()) : var1.nextString();
         }
      }

      public void write(JsonWriter var1, String var2) {
         var1.value(var2);
      }
   };
   public static final TypeAdapter<BigDecimal> BIG_DECIMAL = new TypeAdapter<BigDecimal>() {
      public BigDecimal read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         }

         String var2 = var1.nextString();

         try {
            return NumberLimits.parseBigDecimal(var2);
         } catch (NumberFormatException var4) {
            throw new JsonSyntaxException("Failed parsing '" + var2 + "' as BigDecimal; at path " + var1.getPreviousPath(), var4);
         }
      }

      public void write(JsonWriter var1, BigDecimal var2) {
         var1.value(var2);
      }
   };
   public static final TypeAdapterFactory BIG_DECIMAL_FACTORY = newFactory(BigDecimal.class, BIG_DECIMAL);
   public static final TypeAdapter<BigInteger> BIG_INTEGER = new TypeAdapter<BigInteger>() {
      public BigInteger read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         }

         String var2 = var1.nextString();

         try {
            return NumberLimits.parseBigInteger(var2);
         } catch (NumberFormatException var4) {
            throw new JsonSyntaxException("Failed parsing '" + var2 + "' as BigInteger; at path " + var1.getPreviousPath(), var4);
         }
      }

      public void write(JsonWriter var1, BigInteger var2) {
         var1.value(var2);
      }
   };
   public static final TypeAdapterFactory BIG_INTEGER_FACTORY = newFactory(BigInteger.class, BIG_INTEGER);
   public static final TypeAdapter<LazilyParsedNumber> LAZILY_PARSED_NUMBER = new TypeAdapter<LazilyParsedNumber>() {
      public LazilyParsedNumber read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         } else {
            return new LazilyParsedNumber(var1.nextString());
         }
      }

      public void write(JsonWriter var1, LazilyParsedNumber var2) {
         var1.value(var2);
      }
   };
   public static final TypeAdapterFactory LAZILY_PARSED_NUMBER_FACTORY = newFactory(LazilyParsedNumber.class, LAZILY_PARSED_NUMBER);
   public static final TypeAdapterFactory STRING_FACTORY = newFactory(String.class, STRING);
   public static final TypeAdapter<StringBuilder> STRING_BUILDER = new TypeAdapter<StringBuilder>() {
      public StringBuilder read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         } else {
            return new StringBuilder(var1.nextString());
         }
      }

      public void write(JsonWriter var1, StringBuilder var2) {
         var1.value(var2 == null ? null : var2.toString());
      }
   };
   public static final TypeAdapterFactory STRING_BUILDER_FACTORY = newFactory(StringBuilder.class, STRING_BUILDER);
   public static final TypeAdapter<StringBuffer> STRING_BUFFER = new TypeAdapter<StringBuffer>() {
      public StringBuffer read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         } else {
            return new StringBuffer(var1.nextString());
         }
      }

      public void write(JsonWriter var1, StringBuffer var2) {
         var1.value(var2 == null ? null : var2.toString());
      }
   };
   public static final TypeAdapterFactory STRING_BUFFER_FACTORY = newFactory(StringBuffer.class, STRING_BUFFER);
   public static final TypeAdapter<URL> URL = new TypeAdapter<URL>() {
      public URL read(JsonReader var1) { try {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         } else {
            String var2 = var1.nextString();
            return var2.equals("null") ? null : new URL(var2);
         }
       } catch (Throwable _st) { throw TypeAdapters._sneakyThrow(_st); } }

      public void write(JsonWriter var1, URL var2) {
         var1.value(var2 == null ? null : var2.toExternalForm());
      }
   };
   public static final TypeAdapterFactory URL_FACTORY = newFactory(URL.class, URL);
   public static final TypeAdapter<URI> URI = new TypeAdapter<URI>() {
      public URI read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         }

         try {
            String var2 = var1.nextString();
            return var2.equals("null") ? null : new URI(var2);
         } catch (URISyntaxException var3) {
            throw new JsonIOException(var3);
         }
      }

      public void write(JsonWriter var1, URI var2) {
         var1.value(var2 == null ? null : var2.toASCIIString());
      }
   };
   public static final TypeAdapterFactory URI_FACTORY = newFactory(URI.class, URI);
   public static final TypeAdapter<InetAddress> INET_ADDRESS = new TypeAdapter<InetAddress>() {
      public InetAddress read(JsonReader var1) { try {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         } else {
            return InetAddress.getByName(var1.nextString());
         }
       } catch (Throwable _st) { throw TypeAdapters._sneakyThrow(_st); } }

      public void write(JsonWriter var1, InetAddress var2) {
         var1.value(var2 == null ? null : var2.getHostAddress());
      }
   };
   public static final TypeAdapterFactory INET_ADDRESS_FACTORY = newTypeHierarchyFactory(InetAddress.class, INET_ADDRESS);
   public static final TypeAdapter<UUID> UUID = new TypeAdapter<UUID>() {
      public UUID read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         }

         String var2 = var1.nextString();

         try {
            return java.util.UUID.fromString(var2);
         } catch (IllegalArgumentException var4) {
            throw new JsonSyntaxException("Failed parsing '" + var2 + "' as UUID; at path " + var1.getPreviousPath(), var4);
         }
      }

      public void write(JsonWriter var1, UUID var2) {
         var1.value(var2 == null ? null : var2.toString());
      }
   };
   public static final TypeAdapterFactory UUID_FACTORY = newFactory(UUID.class, UUID);
   public static final TypeAdapter<Currency> CURRENCY = (new TypeAdapter<Currency>() {
      public Currency read(JsonReader var1) {
         String var2 = var1.nextString();

         try {
            return Currency.getInstance(var2);
         } catch (IllegalArgumentException var4) {
            throw new JsonSyntaxException("Failed parsing '" + var2 + "' as Currency; at path " + var1.getPreviousPath(), var4);
         }
      }

      public void write(JsonWriter var1, Currency var2) {
         var1.value(var2.getCurrencyCode());
      }
   }).nullSafe();
   public static final TypeAdapterFactory CURRENCY_FACTORY = newFactory(Currency.class, CURRENCY);
   public static final TypeAdapter<Calendar> CALENDAR = new TypeAdapters.IntegerFieldsTypeAdapter<Calendar>(
      "year", "month", "dayOfMonth", "hourOfDay", "minute", "second"
   ) {
      Calendar create(long[] var1) {
         return new GregorianCalendar(
            TypeAdapters.toIntExact(var1[0]),
            TypeAdapters.toIntExact(var1[1]),
            TypeAdapters.toIntExact(var1[2]),
            TypeAdapters.toIntExact(var1[3]),
            TypeAdapters.toIntExact(var1[4]),
            TypeAdapters.toIntExact(var1[5])
         );
      }

      long[] integerValues(Calendar var1) {
         return new long[]{var1.get(1), var1.get(2), var1.get(5), var1.get(11), var1.get(12), var1.get(13)};
      }
   };
   public static final TypeAdapterFactory CALENDAR_FACTORY = newFactoryForMultipleTypes(Calendar.class, GregorianCalendar.class, CALENDAR);
   public static final TypeAdapter<Locale> LOCALE = new TypeAdapter<Locale>() {
      public Locale read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         }

         String var2 = var1.nextString();
         StringTokenizer var3 = new StringTokenizer(var2, "_");
         String var4 = null;
         String var5 = null;
         String var6 = null;
         if (var3.hasMoreElements()) {
            var4 = var3.nextToken();
         }

         if (var3.hasMoreElements()) {
            var5 = var3.nextToken();
         }

         if (var3.hasMoreElements()) {
            var6 = var3.nextToken();
         }

         if (var5 == null && var6 == null) {
            return new Locale(var4);
         } else {
            return var6 == null ? new Locale(var4, var5) : new Locale(var4, var5, var6);
         }
      }

      public void write(JsonWriter var1, Locale var2) {
         var1.value(var2 == null ? null : var2.toString());
      }
   };
   public static final TypeAdapterFactory LOCALE_FACTORY = newFactory(Locale.class, LOCALE);
   public static final TypeAdapter<JsonElement> JSON_ELEMENT = JsonElementTypeAdapter.ADAPTER;
   public static final TypeAdapterFactory JSON_ELEMENT_FACTORY = newTypeHierarchyFactory(JsonElement.class, JSON_ELEMENT);
   public static final TypeAdapterFactory ENUM_FACTORY = EnumTypeAdapter.FACTORY;

   private TypeAdapters() {
      throw new UnsupportedOperationException();
   }

   public static TypeAdapter<AtomicLong> atomicLongAdapter(final TypeAdapter<Number> var0) {
      return (new TypeAdapter<AtomicLong>() {
         public AtomicLong read(JsonReader var1) {
            Number var2 = (Number)var0.read(var1);
            return new AtomicLong(var2.longValue());
         }

         public void write(JsonWriter var1, AtomicLong var2) {
            var0.write(var1, var2.get());
         }
      }).nullSafe();
   }

   public static TypeAdapter<AtomicLongArray> atomicLongArrayAdapter(final TypeAdapter<Number> var0) {
      return (new TypeAdapter<AtomicLongArray>() {
         public AtomicLongArray read(JsonReader var1) {
            ArrayList var2 = new ArrayList();
            var1.beginArray();

            while (var1.hasNext()) {
               long var3 = ((Number)var0.read(var1)).longValue();
               var2.add(var3);
            }

            var1.endArray();
            int var6 = var2.size();
            AtomicLongArray var4 = new AtomicLongArray(var6);

            for (int var5 = 0; var5 < var6; var5++) {
               var4.set(var5, (Long)var2.get(var5));
            }

            return var4;
         }

         public void write(JsonWriter var1, AtomicLongArray var2) {
            var1.beginArray();
            int var3 = 0;

            for (int var4 = var2.length(); var3 < var4; var3++) {
               var0.write(var1, var2.get(var3));
            }

            var1.endArray();
         }
      }).nullSafe();
   }

   private static void checkValidFloatingPoint(double var0) {
      if (Double.isNaN(var0) || Double.isInfinite(var0)) {
         throw new IllegalArgumentException(
            var0
               + " is not a valid double value as per JSON specification. To override this behavior, use GsonBuilder.serializeSpecialFloatingPointValues() method."
         );
      }
   }

   private static int toIntExact(long var0) {
      int var2 = (int)var0;
      if (var2 != var0) {
         throw new IllegalArgumentException("Too big for an int: " + var0);
      } else {
         return var2;
      }
   }

   public static TypeAdapterFactory javaTimeTypeAdapterFactory() {
      try {
         Class var0 = Class.forName("de.marcely.bedwars.libraries.com.google.gson.internal.bind.JavaTimeTypeAdapters");
         TypeAdapters.FactorySupplier var1 = (TypeAdapters.FactorySupplier)var0.getDeclaredConstructor().newInstance();
         return var1.get();
      } catch (ReflectiveOperationException | LinkageError var2) {
         return null;
      }
   }

   public static <TT> TypeAdapterFactory newFactory(final TypeToken<TT> var0, final TypeAdapter<TT> var1) {
      return new TypeAdapterFactory() {
         public <T> TypeAdapter<T> create(Gson var1x, TypeToken<T> var2) {
            return var2.equals(var0) ? (TypeAdapter<T>)var1 : null;
         }
      };
   }

   public static <TT> TypeAdapterFactory newFactory(final Class<TT> var0, final TypeAdapter<TT> var1) {
      return new TypeAdapterFactory() {
         public <T> TypeAdapter<T> create(Gson var1x, TypeToken<T> var2) {
            return var2.getRawType() == var0 ? (TypeAdapter<T>)var1 : null;
         }

         @Override
         public String toString() {
            return "Factory[type=" + var0.getName() + ",adapter=" + var1 + "]";
         }
      };
   }

   public static <TT> TypeAdapterFactory newFactory(final Class<TT> var0, final Class<TT> var1, final TypeAdapter<? super TT> var2) {
      return new TypeAdapterFactory() {
         public <T> TypeAdapter<T> create(Gson var1x, TypeToken<T> var2x) {
            Class var3 = var2x.getRawType();
            return var3 != var0 && var3 != var1 ? null : (TypeAdapter<T>)var2;
         }

         @Override
         public String toString() {
            return "Factory[type=" + var1.getName() + "+" + var0.getName() + ",adapter=" + var2 + "]";
         }
      };
   }

   public static <TT> TypeAdapterFactory newFactoryForMultipleTypes(final Class<TT> var0, final Class<? extends TT> var1, final TypeAdapter<? super TT> var2) {
      return new TypeAdapterFactory() {
         public <T> TypeAdapter<T> create(Gson var1x, TypeToken<T> var2x) {
            Class var3 = var2x.getRawType();
            return var3 != var0 && var3 != var1 ? null : (TypeAdapter<T>)var2;
         }

         @Override
         public String toString() {
            return "Factory[type=" + var0.getName() + "+" + var1.getName() + ",adapter=" + var2 + "]";
         }
      };
   }

   public static <T1> TypeAdapterFactory newTypeHierarchyFactory(final Class<T1> var0, final TypeAdapter<T1> var1) {
      return new TypeAdapterFactory() {
         public <T2> TypeAdapter<T2> create(Gson var1x, TypeToken<T2> var2) {
            final Class var3 = var2.getRawType();
            return (TypeAdapter<T2>)(!var0.isAssignableFrom(var3)
               ? null
               : new TypeAdapter<T1>() {
                  @Override
                  public void write(JsonWriter var1x, T1 var2x) {
                     var1.write(var1x, var2x);
                  }

                  @Override
                  public T1 read(JsonReader var1x) {
                     Object var2x = var1.read(var1x);
                     if (var2x != null && !var3.isInstance(var2x)) {
                        throw new JsonSyntaxException(
                           "Expected a " + var3.getName() + " but was " + var2x.getClass().getName() + "; at path " + var1x.getPreviousPath()
                        );
                     } else {
                        return (T1)var2x;
                     }
                  }
               });
         }

         @Override
         public String toString() {
            return "Factory[typeHierarchy=" + var0.getName() + ",adapter=" + var1 + "]";
         }
      };
   }

   static class DoubleAdapter extends TypeAdapter<Number> {
      private final boolean strict;

      DoubleAdapter(boolean var1) {
         this.strict = var1;
      }

      public Double read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         } else {
            return var1.nextDouble();
         }
      }

      public void write(JsonWriter var1, Number var2) {
         if (var2 == null) {
            var1.nullValue();
         } else {
            double var3 = var2.doubleValue();
            if (this.strict) {
               TypeAdapters.checkValidFloatingPoint(var3);
            }

            var1.value(var3);
         }
      }
   }

   interface FactorySupplier {
      TypeAdapterFactory get();
   }

   static class FloatAdapter extends TypeAdapter<Number> {
      private final boolean strict;

      FloatAdapter(boolean var1) {
         this.strict = var1;
      }

      public Float read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         } else {
            return (float)var1.nextDouble();
         }
      }

      public void write(JsonWriter var1, Number var2) {
         if (var2 == null) {
            var1.nullValue();
         } else {
            float var3 = var2.floatValue();
            if (this.strict) {
               TypeAdapters.checkValidFloatingPoint(var3);
            }

            Number var4 = var2 instanceof Float ? var2 : var3;
            var1.value(var4);
         }
      }
   }

   abstract static class IntegerFieldsTypeAdapter<T> extends TypeAdapter<T> {
      private final List<String> fields;

      IntegerFieldsTypeAdapter(String... var1) {
         this.fields = Arrays.asList(var1);
      }

      abstract T create(long[] var1);

      abstract long[] integerValues(T var1);

      @Override
      public T read(JsonReader var1) {
         if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
         }

         var1.beginObject();
         long[] var2 = new long[this.fields.size()];

         while (var1.peek() != JsonToken.END_OBJECT) {
            String var3 = var1.nextName();
            int var4 = this.fields.indexOf(var3);
            if (var4 >= 0) {
               var2[var4] = var1.nextLong();
            } else {
               var1.skipValue();
            }
         }

         var1.endObject();
         return this.create(var2);
      }

      @Override
      public void write(JsonWriter var1, T var2) {
         if (var2 == null) {
            var1.nullValue();
         } else {
            var1.beginObject();
            long[] var3 = this.integerValues((T)var2);

            for (int var4 = 0; var4 < this.fields.size(); var4++) {
               var1.name(this.fields.get(var4));
               var1.value(var3[var4]);
            }

            var1.endObject();
         }
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
