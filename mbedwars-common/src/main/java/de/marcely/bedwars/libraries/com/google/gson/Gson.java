package de.marcely.bedwars.libraries.com.google.gson;

import de.marcely.bedwars.libraries.com.google.gson.internal.ConstructorConstructor;
import de.marcely.bedwars.libraries.com.google.gson.internal.Excluder;
import de.marcely.bedwars.libraries.com.google.gson.internal.Primitives;
import de.marcely.bedwars.libraries.com.google.gson.internal.Streams;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.JsonAdapterAnnotationTypeAdapterFactory;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.JsonTreeReader;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.JsonTreeWriter;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.SerializationDelegatingTypeAdapter;
import de.marcely.bedwars.libraries.com.google.gson.reflect.TypeToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonReader;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonWriter;
import de.marcely.bedwars.libraries.com.google.gson.stream.MalformedJsonException;
import java.io.EOFException;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class Gson {
   private static final String JSON_NON_EXECUTABLE_PREFIX = ")]}'\n";
   private final ThreadLocal<Map<TypeToken<?>, TypeAdapter<?>>> threadLocalAdapterResults = new ThreadLocal<>();
   private final ConcurrentMap<TypeToken<?>, TypeAdapter<?>> typeTokenCache = new ConcurrentHashMap<>();
   private final ConstructorConstructor constructorConstructor;
   private final JsonAdapterAnnotationTypeAdapterFactory jsonAdapterFactory;
   final List<TypeAdapterFactory> factories;
   final Excluder excluder;
   final FieldNamingStrategy fieldNamingStrategy;
   final Map<Type, InstanceCreator<?>> instanceCreators;
   final boolean serializeNulls;
   final boolean complexMapKeySerialization;
   final boolean generateNonExecutableJson;
   final boolean htmlSafe;
   final FormattingStyle formattingStyle;
   final Strictness strictness;
   final boolean serializeSpecialFloatingPointValues;
   final boolean useJdkUnsafe;
   final String datePattern;
   final int dateStyle;
   final int timeStyle;
   final LongSerializationPolicy longSerializationPolicy;
   final List<TypeAdapterFactory> builderFactories;
   final List<TypeAdapterFactory> builderHierarchyFactories;
   final ToNumberStrategy objectToNumberStrategy;
   final ToNumberStrategy numberToNumberStrategy;
   final List<ReflectionAccessFilter> reflectionFilters;

   public Gson() {
      this(GsonBuilder.DEFAULT);
   }

   Gson(GsonBuilder var1) {
      this.excluder = var1.excluder;
      this.fieldNamingStrategy = var1.fieldNamingPolicy;
      this.instanceCreators = new HashMap<>(var1.instanceCreators);
      this.serializeNulls = var1.serializeNulls;
      this.complexMapKeySerialization = var1.complexMapKeySerialization;
      this.generateNonExecutableJson = var1.generateNonExecutableJson;
      this.htmlSafe = var1.escapeHtmlChars;
      this.formattingStyle = var1.formattingStyle;
      this.strictness = var1.strictness;
      this.serializeSpecialFloatingPointValues = var1.serializeSpecialFloatingPointValues;
      this.useJdkUnsafe = var1.useJdkUnsafe;
      this.longSerializationPolicy = var1.longSerializationPolicy;
      this.datePattern = var1.datePattern;
      this.dateStyle = var1.dateStyle;
      this.timeStyle = var1.timeStyle;
      this.builderFactories = GsonBuilder.newImmutableList(var1.factories);
      this.builderHierarchyFactories = GsonBuilder.newImmutableList(var1.hierarchyFactories);
      this.objectToNumberStrategy = var1.objectToNumberStrategy;
      this.numberToNumberStrategy = var1.numberToNumberStrategy;
      this.reflectionFilters = GsonBuilder.newImmutableList(var1.reflectionFilters);
      if (var1 == GsonBuilder.DEFAULT) {
         this.constructorConstructor = GsonBuilder.DEFAULT_CONSTRUCTOR_CONSTRUCTOR;
         this.jsonAdapterFactory = GsonBuilder.DEFAULT_JSON_ADAPTER_ANNOTATION_TYPE_ADAPTER_FACTORY;
         this.factories = GsonBuilder.DEFAULT_TYPE_ADAPTER_FACTORIES;
      } else {
         this.constructorConstructor = new ConstructorConstructor(this.instanceCreators, this.useJdkUnsafe, this.reflectionFilters);
         this.jsonAdapterFactory = new JsonAdapterAnnotationTypeAdapterFactory(this.constructorConstructor);
         this.factories = var1.createFactories(this.constructorConstructor, this.jsonAdapterFactory);
      }
   }

   public GsonBuilder newBuilder() {
      return new GsonBuilder(this);
   }

   @Deprecated
   public Excluder excluder() {
      return this.excluder;
   }

   public FieldNamingStrategy fieldNamingStrategy() {
      return this.fieldNamingStrategy;
   }

   public boolean serializeNulls() {
      return this.serializeNulls;
   }

   public boolean htmlSafe() {
      return this.htmlSafe;
   }

   public <T> TypeAdapter<T> getAdapter(TypeToken<T> var1) {
      Objects.requireNonNull(var1, "type must not be null");
      TypeAdapter var2 = this.typeTokenCache.get(var1);
      if (var2 != null) {
         return var2;
      }

      Map var3 = this.threadLocalAdapterResults.get();
      boolean var4 = false;
      if (var3 == null) {
         var3 = new HashMap();
         this.threadLocalAdapterResults.set(var3);
         var4 = true;
      } else {
         TypeAdapter var5 = (TypeAdapter)var3.get(var1);
         if (var5 != null) {
            return var5;
         }
      }

      TypeAdapter var12 = null;

      try {
         Gson.FutureTypeAdapter var6 = new Gson.FutureTypeAdapter();
         var3.put(var1, var6);

         for (TypeAdapterFactory var8 : this.factories) {
            var12 = var8.create(this, var1);
            if (var12 != null) {
               var6.setDelegate(var12);
               var3.put(var1, var12);
               break;
            }
         }
      } finally {
         if (var4) {
            this.threadLocalAdapterResults.remove();
         }
      }

      if (var12 == null) {
         throw new IllegalArgumentException("GSON (2.14.0) cannot handle " + var1);
      }

      if (var4) {
         this.typeTokenCache.putAll(var3);
      }

      return var12;
   }

   public <T> TypeAdapter<T> getAdapter(Class<T> var1) {
      return this.getAdapter(TypeToken.get(var1));
   }

   public <T> TypeAdapter<T> getDelegateAdapter(TypeAdapterFactory var1, TypeToken<T> var2) {
      Objects.requireNonNull(var1, "skipPast must not be null");
      Objects.requireNonNull(var2, "type must not be null");
      if (this.jsonAdapterFactory.isClassJsonAdapterFactory(var2, (TypeAdapterFactory)var1)) {
         var1 = this.jsonAdapterFactory;
      }

      boolean var3 = false;

      for (TypeAdapterFactory var5 : this.factories) {
         if (!var3) {
            if (var5 == var1) {
               var3 = true;
            }
         } else {
            TypeAdapter var6 = var5.create(this, var2);
            if (var6 != null) {
               return var6;
            }
         }
      }

      if (var3) {
         throw new IllegalArgumentException("GSON cannot serialize or deserialize " + var2);
      } else {
         return this.getAdapter(var2);
      }
   }

   public JsonElement toJsonTree(Object var1) {
      return (JsonElement)(var1 == null ? JsonNull.INSTANCE : this.toJsonTree(var1, var1.getClass()));
   }

   public JsonElement toJsonTree(Object var1, Type var2) {
      JsonTreeWriter var3 = new JsonTreeWriter();
      this.toJson(var1, var2, var3);
      return var3.get();
   }

   public String toJson(Object var1) {
      return var1 == null ? this.toJson(JsonNull.INSTANCE) : this.toJson(var1, var1.getClass());
   }

   public String toJson(Object var1, Type var2) {
      StringBuilder var3 = new StringBuilder();
      this.toJson(var1, var2, var3);
      return var3.toString();
   }

   public void toJson(Object var1, Appendable var2) {
      if (var1 != null) {
         this.toJson(var1, var1.getClass(), var2);
      } else {
         this.toJson(JsonNull.INSTANCE, var2);
      }
   }

   public void toJson(Object var1, Type var2, Appendable var3) {
      try {
         JsonWriter var4 = this.newJsonWriter(Streams.writerForAppendable(var3));
         this.toJson(var1, var2, var4);
         if (false) {
            throw new IOException();
         }
      } catch (IOException var5) {
         throw new JsonIOException(var5);
      }
   }

   public void toJson(Object var1, Type var2, JsonWriter var3) {
      TypeAdapter var4 = this.getAdapter(TypeToken.get(var2));
      Strictness var5 = var3.getStrictness();
      if (this.strictness != null) {
         var3.setStrictness(this.strictness);
      } else if (var3.getStrictness() == Strictness.LEGACY_STRICT) {
         var3.setStrictness(Strictness.LENIENT);
      }

      boolean var6 = var3.isHtmlSafe();
      boolean var7 = var3.getSerializeNulls();
      var3.setHtmlSafe(this.htmlSafe);
      var3.setSerializeNulls(this.serializeNulls);

      try {
         var4.write(var3, var1);
         if (false) {
            throw new IOException();
         }
      } catch (IOException var13) {
         throw new JsonIOException(var13);
      } catch (AssertionError var14) {
         throw new AssertionError("AssertionError (GSON 2.14.0): " + var14.getMessage(), var14);
      } finally {
         var3.setStrictness(var5);
         var3.setHtmlSafe(var6);
         var3.setSerializeNulls(var7);
      }
   }

   public String toJson(JsonElement var1) {
      StringBuilder var2 = new StringBuilder();
      this.toJson(var1, var2);
      return var2.toString();
   }

   public void toJson(JsonElement var1, Appendable var2) {
      try {
         JsonWriter var3 = this.newJsonWriter(Streams.writerForAppendable(var2));
         this.toJson(var1, var3);
         if (false) {
            throw new IOException();
         }
      } catch (IOException var4) {
         throw new JsonIOException(var4);
      }
   }

   public void toJson(JsonElement var1, JsonWriter var2) {
      Strictness var3 = var2.getStrictness();
      boolean var4 = var2.isHtmlSafe();
      boolean var5 = var2.getSerializeNulls();
      var2.setHtmlSafe(this.htmlSafe);
      var2.setSerializeNulls(this.serializeNulls);
      if (this.strictness != null) {
         var2.setStrictness(this.strictness);
      } else if (var2.getStrictness() == Strictness.LEGACY_STRICT) {
         var2.setStrictness(Strictness.LENIENT);
      }

      try {
         Streams.write(var1, var2);
         if (false) {
            throw new IOException();
         }
      } catch (IOException var11) {
         throw new JsonIOException(var11);
      } catch (AssertionError var12) {
         throw new AssertionError("AssertionError (GSON 2.14.0): " + var12.getMessage(), var12);
      } finally {
         var2.setStrictness(var3);
         var2.setHtmlSafe(var4);
         var2.setSerializeNulls(var5);
      }
   }

   public JsonWriter newJsonWriter(Writer var1) {
      if (this.generateNonExecutableJson) {
         try {
            var1.write(")]}'\n");
         } catch (Throwable var3) {
            throw sneakyThrow(var3);
         }
      }

      JsonWriter var2 = new JsonWriter(var1);
      var2.setFormattingStyle(this.formattingStyle);
      var2.setHtmlSafe(this.htmlSafe);
      var2.setStrictness(this.strictness == null ? Strictness.LEGACY_STRICT : this.strictness);
      var2.setSerializeNulls(this.serializeNulls);
      return var2;
   }

   public JsonReader newJsonReader(Reader var1) {
      JsonReader var2 = new JsonReader(var1);
      var2.setStrictness(this.strictness == null ? Strictness.LEGACY_STRICT : this.strictness);
      return var2;
   }

   public <T> T fromJson(String var1, Class<T> var2) {
      return this.fromJson(var1, TypeToken.get(var2));
   }

   public <T> T fromJson(String var1, Type var2) {
      return (T)this.fromJson(var1, TypeToken.get(var2));
   }

   public <T> T fromJson(String var1, TypeToken<T> var2) {
      if (var1 == null) {
         return null;
      }

      StringReader var3 = new StringReader(var1);
      return this.fromJson(var3, var2);
   }

   public <T> T fromJson(Reader var1, Class<T> var2) {
      return this.fromJson(var1, TypeToken.get(var2));
   }

   public <T> T fromJson(Reader var1, Type var2) {
      return (T)this.fromJson(var1, TypeToken.get(var2));
   }

   public <T> T fromJson(Reader var1, TypeToken<T> var2) {
      JsonReader var3 = this.newJsonReader(var1);
      Object var4 = this.fromJson(var3, var2);
      assertFullConsumption(var4, var3);
      return (T)var4;
   }

   public <T> T fromJson(JsonReader var1, Type var2) {
      return (T)this.fromJson(var1, TypeToken.get(var2));
   }

   public <T> T fromJson(JsonReader var1, TypeToken<T> var2) {
      boolean var3 = true;
      Strictness var4 = var1.getStrictness();
      if (this.strictness != null) {
         var1.setStrictness(this.strictness);
      } else if (var1.getStrictness() == Strictness.LEGACY_STRICT) {
         var1.setStrictness(Strictness.LENIENT);
      }

      try {
         JsonToken var5 = var1.peek();
         var3 = false;
         TypeAdapter var6 = this.getAdapter(var2);
         Object var7 = var6.read(var1);
         Class var8 = Primitives.wrap(var2.getRawType());
         if (var7 != null && !var8.isInstance(var7)) {
            throw new ClassCastException(
               "Type adapter '"
                  + var6
                  + "' returned wrong type; requested "
                  + var2.getRawType()
                  + " but got instance of "
                  + var7.getClass()
                  + "\nVerify that the adapter was registered for the correct type."
            );
         } else {
            if (false) {
               throw new EOFException();
            }
            if (false) {
               throw new IOException();
            }
            return (T)var7;
         }
      } catch (EOFException var16) {
         if (var3) {
            return null;
         } else {
            throw new JsonSyntaxException(var16);
         }
      } catch (IllegalStateException var17) {
         throw new JsonSyntaxException(var17);
      } catch (IOException var18) {
         throw new JsonSyntaxException(var18);
      } catch (AssertionError var19) {
         throw new AssertionError("AssertionError (GSON 2.14.0): " + var19.getMessage(), var19);
      } finally {
         var1.setStrictness(var4);
      }
   }

   public <T> T fromJson(JsonElement var1, Class<T> var2) {
      return this.fromJson(var1, TypeToken.get(var2));
   }

   public <T> T fromJson(JsonElement var1, Type var2) {
      return (T)this.fromJson(var1, TypeToken.get(var2));
   }

   public <T> T fromJson(JsonElement var1, TypeToken<T> var2) {
      return var1 == null ? null : this.fromJson(new JsonTreeReader(var1), var2);
   }

   private static void assertFullConsumption(Object var0, JsonReader var1) {
      try {
         if (var0 != null && var1.peek() != JsonToken.END_DOCUMENT) {
            throw new JsonSyntaxException("JSON document was not fully consumed.");
         }
         if (false) {
            throw new MalformedJsonException("");
         }
         if (false) {
            throw new IOException();
         }
      } catch (MalformedJsonException var3) {
         throw new JsonSyntaxException(var3);
      } catch (IOException var4) {
         throw new JsonIOException(var4);
      }
   }

   @Override
   public String toString() {
      return "{serializeNulls:" + this.serializeNulls + ",factories:" + this.factories + ",instanceCreators:" + this.constructorConstructor + "}";
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneakyThrow(Throwable e) throws E {
      throw (E)e;
   }

   static class FutureTypeAdapter<T> extends SerializationDelegatingTypeAdapter<T> {
      private TypeAdapter<T> delegate = null;

      public void setDelegate(TypeAdapter<T> var1) {
         if (this.delegate != null) {
            throw new AssertionError("Delegate is already set");
         }

         this.delegate = var1;
      }

      private TypeAdapter<T> delegate() {
         TypeAdapter var1 = this.delegate;
         if (var1 == null) {
            throw new IllegalStateException("Adapter for type with cyclic dependency has been used before dependency has been resolved");
         } else {
            return var1;
         }
      }

      @Override
      public TypeAdapter<T> getSerializationDelegate() {
         return this.delegate();
      }

      @Override
      public T read(JsonReader var1) {
         return this.delegate().read(var1);
      }

      @Override
      public void write(JsonWriter var1, T var2) {
         this.delegate().write(var1, (T)var2);
      }
   }
}
