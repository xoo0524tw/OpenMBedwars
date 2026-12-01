package de.marcely.bedwars.libraries.com.google.gson.internal.bind;

import de.marcely.bedwars.libraries.com.google.gson.Gson;
import de.marcely.bedwars.libraries.com.google.gson.JsonDeserializationContext;
import de.marcely.bedwars.libraries.com.google.gson.JsonDeserializer;
import de.marcely.bedwars.libraries.com.google.gson.JsonElement;
import de.marcely.bedwars.libraries.com.google.gson.JsonSerializationContext;
import de.marcely.bedwars.libraries.com.google.gson.JsonSerializer;
import de.marcely.bedwars.libraries.com.google.gson.TypeAdapter;
import de.marcely.bedwars.libraries.com.google.gson.TypeAdapterFactory;
import de.marcely.bedwars.libraries.com.google.gson.internal.Streams;
import de.marcely.bedwars.libraries.com.google.gson.reflect.TypeToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonReader;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonWriter;
import java.lang.reflect.Type;
import java.util.Objects;

public final class TreeTypeAdapter<T> extends SerializationDelegatingTypeAdapter<T> {
   private final JsonSerializer<T> serializer;
   private final JsonDeserializer<T> deserializer;
   final Gson gson;
   private final TypeToken<T> typeToken;
   private final TypeAdapterFactory skipPastForGetDelegateAdapter;
   private final TreeTypeAdapter<T>.GsonContextImpl context = new TreeTypeAdapter.GsonContextImpl();
   private final boolean nullSafe;
   private volatile TypeAdapter<T> delegate;

   public TreeTypeAdapter(JsonSerializer<T> var1, JsonDeserializer<T> var2, Gson var3, TypeToken<T> var4, TypeAdapterFactory var5, boolean var6) {
      this.serializer = var1;
      this.deserializer = var2;
      this.gson = var3;
      this.typeToken = var4;
      this.skipPastForGetDelegateAdapter = var5;
      this.nullSafe = var6;
   }

   public TreeTypeAdapter(JsonSerializer<T> var1, JsonDeserializer<T> var2, Gson var3, TypeToken<T> var4, TypeAdapterFactory var5) {
      this(var1, var2, var3, var4, var5, true);
   }

   @Override
   public T read(JsonReader var1) {
      if (this.deserializer == null) {
         return this.delegate().read(var1);
      }

      JsonElement var2 = Streams.parse(var1);
      return (T)(this.nullSafe && var2.isJsonNull() ? null : this.deserializer.deserialize(var2, this.typeToken.getType(), this.context));
   }

   @Override
   public void write(JsonWriter var1, T var2) {
      if (this.serializer == null) {
         this.delegate().write(var1, (T)var2);
      } else if (this.nullSafe && var2 == null) {
         var1.nullValue();
      } else {
         JsonElement var3 = this.serializer.serialize(var2, this.typeToken.getType(), this.context);
         Streams.write(var3, var1);
      }
   }

   private TypeAdapter<T> delegate() {
      TypeAdapter var1 = this.delegate;
      if (var1 == null) {
         var1 = this.delegate = this.gson.getDelegateAdapter(this.skipPastForGetDelegateAdapter, this.typeToken);
      }

      return var1;
   }

   @Override
   public TypeAdapter<T> getSerializationDelegate() {
      return this.serializer != null ? this : this.delegate();
   }

   public static TypeAdapterFactory newFactory(TypeToken<?> var0, Object var1) {
      return new TreeTypeAdapter.SingleTypeFactory(var1, var0, false, null);
   }

   public static TypeAdapterFactory newFactoryWithMatchRawType(TypeToken<?> var0, Object var1) {
      boolean var2 = var0.getType() == var0.getRawType();
      return new TreeTypeAdapter.SingleTypeFactory(var1, var0, var2, null);
   }

   public static TypeAdapterFactory newTypeHierarchyFactory(Class<?> var0, Object var1) {
      return new TreeTypeAdapter.SingleTypeFactory(var1, null, false, var0);
   }

   final class GsonContextImpl implements JsonDeserializationContext, JsonSerializationContext {
      private GsonContextImpl() {
      }

      public JsonElement serialize(Object var1) {
         return TreeTypeAdapter.this.gson.toJsonTree(var1);
      }

      public JsonElement serialize(Object var1, Type var2) {
         return TreeTypeAdapter.this.gson.toJsonTree(var1, var2);
      }

      public <R> R deserialize(JsonElement var1, Type var2) {
         return (R)TreeTypeAdapter.this.gson.fromJson(var1, var2);
      }
   }

   static final class SingleTypeFactory implements TypeAdapterFactory {
      private final TypeToken<?> exactType;
      private final boolean matchRawType;
      private final Class<?> hierarchyType;
      private final JsonSerializer<?> serializer;
      private final JsonDeserializer<?> deserializer;

      SingleTypeFactory(Object var1, TypeToken<?> var2, boolean var3, Class<?> var4) {
         this.serializer = var1 instanceof JsonSerializer ? (JsonSerializer)var1 : null;
         this.deserializer = var1 instanceof JsonDeserializer ? (JsonDeserializer)var1 : null;
         if (this.serializer == null && this.deserializer == null) {
            Objects.requireNonNull(var1);
            throw new IllegalArgumentException("Type adapter " + var1.getClass().getName() + " must implement JsonSerializer or JsonDeserializer");
         }

         this.exactType = var2;
         this.matchRawType = var3;
         this.hierarchyType = var4;
      }

      public <T> TypeAdapter<T> create(Gson var1, TypeToken<T> var2) {
         boolean var3 = this.exactType != null
            ? this.exactType.equals(var2) || this.matchRawType && this.exactType.getType() == var2.getRawType()
            : this.hierarchyType.isAssignableFrom(var2.getRawType());
         return var3 ? new TreeTypeAdapter<>((JsonSerializer<T>)this.serializer, (JsonDeserializer<T>)this.deserializer, var1, var2, this) : null;
      }
   }
}
