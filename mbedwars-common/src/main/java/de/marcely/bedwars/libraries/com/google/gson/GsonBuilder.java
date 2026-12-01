package de.marcely.bedwars.libraries.com.google.gson;

import de.marcely.bedwars.annotation.CanIgnoreReturnValue;
import de.marcely.bedwars.annotation.InlineMe;
import de.marcely.bedwars.libraries.com.google.gson.internal.ConstructorConstructor;
import de.marcely.bedwars.libraries.com.google.gson.internal.Excluder;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.ArrayTypeAdapter;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.CollectionTypeAdapterFactory;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.DefaultDateTypeAdapter;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.JsonAdapterAnnotationTypeAdapterFactory;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.MapTypeAdapterFactory;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.NumberTypeAdapter;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.ObjectTypeAdapter;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.ReflectiveTypeAdapterFactory;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.TreeTypeAdapter;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.TypeAdapters;
import de.marcely.bedwars.libraries.com.google.gson.internal.bind.DefaultDateTypeAdapter.DateType;
import de.marcely.bedwars.libraries.com.google.gson.internal.sql.SqlTypesSupport;
import de.marcely.bedwars.libraries.com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicLongArray;

public final class GsonBuilder {
   private static final boolean DEFAULT_JSON_NON_EXECUTABLE = false;
   private static final Strictness DEFAULT_STRICTNESS = null;
   private static final FormattingStyle DEFAULT_FORMATTING_STYLE = FormattingStyle.COMPACT;
   private static final boolean DEFAULT_ESCAPE_HTML = true;
   private static final boolean DEFAULT_SERIALIZE_NULLS = false;
   private static final boolean DEFAULT_COMPLEX_MAP_KEYS = false;
   private static final boolean DEFAULT_SPECIALIZE_FLOAT_VALUES = false;
   private static final boolean DEFAULT_USE_JDK_UNSAFE = true;
   private static final String DEFAULT_DATE_PATTERN = null;
   private static final FieldNamingStrategy DEFAULT_FIELD_NAMING_STRATEGY = FieldNamingPolicy.IDENTITY;
   private static final ToNumberStrategy DEFAULT_OBJECT_TO_NUMBER_STRATEGY = ToNumberPolicy.DOUBLE;
   private static final ToNumberStrategy DEFAULT_NUMBER_TO_NUMBER_STRATEGY = ToNumberPolicy.LAZILY_PARSED_NUMBER;
   static final ConstructorConstructor DEFAULT_CONSTRUCTOR_CONSTRUCTOR = new ConstructorConstructor(Collections.emptyMap(), true, Collections.emptyList());
   static final JsonAdapterAnnotationTypeAdapterFactory DEFAULT_JSON_ADAPTER_ANNOTATION_TYPE_ADAPTER_FACTORY = new JsonAdapterAnnotationTypeAdapterFactory(
      DEFAULT_CONSTRUCTOR_CONSTRUCTOR
   );
   static final GsonBuilder DEFAULT = new GsonBuilder();
   static final List<TypeAdapterFactory> DEFAULT_TYPE_ADAPTER_FACTORIES = DEFAULT.createFactories(
      DEFAULT_CONSTRUCTOR_CONSTRUCTOR, DEFAULT_JSON_ADAPTER_ANNOTATION_TYPE_ADAPTER_FACTORY
   );
   Excluder excluder = Excluder.DEFAULT;
   LongSerializationPolicy longSerializationPolicy = LongSerializationPolicy.DEFAULT;
   FieldNamingStrategy fieldNamingPolicy = DEFAULT_FIELD_NAMING_STRATEGY;
   final Map<Type, InstanceCreator<?>> instanceCreators = new HashMap<>();
   final List<TypeAdapterFactory> factories = new ArrayList<>();
   final List<TypeAdapterFactory> hierarchyFactories = new ArrayList<>();
   boolean serializeNulls = false;
   String datePattern = DEFAULT_DATE_PATTERN;
   int dateStyle = 2;
   int timeStyle = 2;
   boolean complexMapKeySerialization = false;
   boolean serializeSpecialFloatingPointValues = false;
   boolean escapeHtmlChars = true;
   FormattingStyle formattingStyle = DEFAULT_FORMATTING_STYLE;
   boolean generateNonExecutableJson = false;
   Strictness strictness = DEFAULT_STRICTNESS;
   boolean useJdkUnsafe = true;
   ToNumberStrategy objectToNumberStrategy = DEFAULT_OBJECT_TO_NUMBER_STRATEGY;
   ToNumberStrategy numberToNumberStrategy = DEFAULT_NUMBER_TO_NUMBER_STRATEGY;
   final ArrayDeque<ReflectionAccessFilter> reflectionFilters = new ArrayDeque<>();

   public GsonBuilder() {
   }

   GsonBuilder(Gson var1) {
      this.excluder = var1.excluder;
      this.fieldNamingPolicy = var1.fieldNamingStrategy;
      this.instanceCreators.putAll(var1.instanceCreators);
      this.serializeNulls = var1.serializeNulls;
      this.complexMapKeySerialization = var1.complexMapKeySerialization;
      this.generateNonExecutableJson = var1.generateNonExecutableJson;
      this.escapeHtmlChars = var1.htmlSafe;
      this.formattingStyle = var1.formattingStyle;
      this.strictness = var1.strictness;
      this.serializeSpecialFloatingPointValues = var1.serializeSpecialFloatingPointValues;
      this.longSerializationPolicy = var1.longSerializationPolicy;
      this.datePattern = var1.datePattern;
      this.dateStyle = var1.dateStyle;
      this.timeStyle = var1.timeStyle;
      this.factories.addAll(var1.builderFactories);
      this.hierarchyFactories.addAll(var1.builderHierarchyFactories);
      this.useJdkUnsafe = var1.useJdkUnsafe;
      this.objectToNumberStrategy = var1.objectToNumberStrategy;
      this.numberToNumberStrategy = var1.numberToNumberStrategy;
      this.reflectionFilters.addAll(var1.reflectionFilters);
   }

   @CanIgnoreReturnValue
   public GsonBuilder setVersion(double var1) {
      if (!Double.isNaN(var1) && !(var1 < 0.0)) {
         this.excluder = this.excluder.withVersion(var1);
         return this;
      } else {
         throw new IllegalArgumentException("Invalid version: " + var1);
      }
   }

   @CanIgnoreReturnValue
   public GsonBuilder excludeFieldsWithModifiers(int... var1) {
      Objects.requireNonNull(var1);
      this.excluder = this.excluder.withModifiers(var1);
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder generateNonExecutableJson() {
      this.generateNonExecutableJson = true;
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder excludeFieldsWithoutExposeAnnotation() {
      this.excluder = this.excluder.excludeFieldsWithoutExposeAnnotation();
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder serializeNulls() {
      this.serializeNulls = true;
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder enableComplexMapKeySerialization() {
      this.complexMapKeySerialization = true;
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder disableInnerClassSerialization() {
      this.excluder = this.excluder.disableInnerClassSerialization();
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder setLongSerializationPolicy(LongSerializationPolicy var1) {
      this.longSerializationPolicy = Objects.requireNonNull(var1);
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder setFieldNamingPolicy(FieldNamingPolicy var1) {
      return this.setFieldNamingStrategy(var1);
   }

   @CanIgnoreReturnValue
   public GsonBuilder setFieldNamingStrategy(FieldNamingStrategy var1) {
      this.fieldNamingPolicy = Objects.requireNonNull(var1);
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder setObjectToNumberStrategy(ToNumberStrategy var1) {
      this.objectToNumberStrategy = Objects.requireNonNull(var1);
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder setNumberToNumberStrategy(ToNumberStrategy var1) {
      this.numberToNumberStrategy = Objects.requireNonNull(var1);
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder setExclusionStrategies(ExclusionStrategy... var1) {
      Objects.requireNonNull(var1);

      for (ExclusionStrategy var5 : var1) {
         this.excluder = this.excluder.withExclusionStrategy(var5, true, true);
      }

      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder addSerializationExclusionStrategy(ExclusionStrategy var1) {
      Objects.requireNonNull(var1);
      this.excluder = this.excluder.withExclusionStrategy(var1, true, false);
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder addDeserializationExclusionStrategy(ExclusionStrategy var1) {
      Objects.requireNonNull(var1);
      this.excluder = this.excluder.withExclusionStrategy(var1, false, true);
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder setPrettyPrinting() {
      return this.setFormattingStyle(FormattingStyle.PRETTY);
   }

   @CanIgnoreReturnValue
   public GsonBuilder setFormattingStyle(FormattingStyle var1) {
      this.formattingStyle = Objects.requireNonNull(var1);
      return this;
   }

   @Deprecated
   @InlineMe(M = "this.setStrictness(Strictness.LENIENT)", N = "de.marcely.bedwars.libraries.com.google.gson.Strictness")
   @CanIgnoreReturnValue
   public GsonBuilder setLenient() {
      return this.setStrictness(Strictness.LENIENT);
   }

   @CanIgnoreReturnValue
   public GsonBuilder setStrictness(Strictness var1) {
      this.strictness = Objects.requireNonNull(var1);
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder disableHtmlEscaping() {
      this.escapeHtmlChars = false;
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder setDateFormat(String var1) {
      if (var1 != null) {
         try {
            new SimpleDateFormat(var1);
         } catch (IllegalArgumentException var3) {
            throw new IllegalArgumentException("The date pattern '" + var1 + "' is not valid", var3);
         }
      }

      this.datePattern = var1;
      return this;
   }

   @Deprecated
   @CanIgnoreReturnValue
   public GsonBuilder setDateFormat(int var1) {
      this.dateStyle = checkDateFormatStyle(var1);
      this.datePattern = null;
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder setDateFormat(int var1, int var2) {
      this.dateStyle = checkDateFormatStyle(var1);
      this.timeStyle = checkDateFormatStyle(var2);
      this.datePattern = null;
      return this;
   }

   private static int checkDateFormatStyle(int var0) {
      if (var0 >= 0 && var0 <= 3) {
         return var0;
      } else {
         throw new IllegalArgumentException("Invalid style: " + var0);
      }
   }

   @CanIgnoreReturnValue
   public GsonBuilder registerTypeAdapter(Type var1, Object var2) {
      Objects.requireNonNull(var1);
      Objects.requireNonNull(var2);
      if (!(var2 instanceof JsonSerializer) && !(var2 instanceof JsonDeserializer) && !(var2 instanceof InstanceCreator) && !(var2 instanceof TypeAdapter)) {
         throw new IllegalArgumentException("Class " + var2.getClass().getName() + " does not implement any supported type adapter class or interface");
      }

      if (hasNonOverridableAdapter(var1)) {
         throw new IllegalArgumentException("Cannot override built-in adapter for " + var1);
      }

      if (var2 instanceof InstanceCreator) {
         this.instanceCreators.put(var1, (InstanceCreator<?>)var2);
      }

      if (var2 instanceof JsonSerializer || var2 instanceof JsonDeserializer) {
         TypeToken var3 = TypeToken.get(var1);
         this.factories.add(TreeTypeAdapter.newFactoryWithMatchRawType(var3, var2));
      }

      if (var2 instanceof TypeAdapter) {
         TypeAdapterFactory var4 = TypeAdapters.newFactory(TypeToken.get(var1), (TypeAdapter)var2);
         this.factories.add(var4);
      }

      return this;
   }

   private static boolean hasNonOverridableAdapter(Type var0) {
      return var0 == Object.class;
   }

   @CanIgnoreReturnValue
   public GsonBuilder registerTypeAdapterFactory(TypeAdapterFactory var1) {
      Objects.requireNonNull(var1);
      this.factories.add(var1);
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder registerTypeHierarchyAdapter(Class<?> var1, Object var2) {
      Objects.requireNonNull(var1);
      Objects.requireNonNull(var2);
      if (!(var2 instanceof JsonSerializer) && !(var2 instanceof JsonDeserializer) && !(var2 instanceof TypeAdapter)) {
         throw new IllegalArgumentException("Class " + var2.getClass().getName() + " does not implement any supported type adapter class or interface");
      }

      if (var2 instanceof JsonDeserializer || var2 instanceof JsonSerializer) {
         this.hierarchyFactories.add(TreeTypeAdapter.newTypeHierarchyFactory(var1, var2));
      }

      if (var2 instanceof TypeAdapter) {
         TypeAdapterFactory var3 = TypeAdapters.newTypeHierarchyFactory(var1, (TypeAdapter)var2);
         this.factories.add(var3);
      }

      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder serializeSpecialFloatingPointValues() {
      this.serializeSpecialFloatingPointValues = true;
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder disableJdkUnsafe() {
      this.useJdkUnsafe = false;
      return this;
   }

   @CanIgnoreReturnValue
   public GsonBuilder addReflectionAccessFilter(ReflectionAccessFilter var1) {
      Objects.requireNonNull(var1);
      this.reflectionFilters.addFirst(var1);
      return this;
   }

   public Gson create() {
      return new Gson(this);
   }

   List<TypeAdapterFactory> createFactories(ConstructorConstructor var1, JsonAdapterAnnotationTypeAdapterFactory var2) {
      ArrayList var3 = new ArrayList();
      var3.add(TypeAdapters.JSON_ELEMENT_FACTORY);
      var3.add(ObjectTypeAdapter.getFactory(this.objectToNumberStrategy));
      var3.add(this.excluder);
      this.addUserDefinedAdapters(var3);
      this.addDateTypeAdapters(var3);
      var3.add(TypeAdapters.STRING_FACTORY);
      var3.add(TypeAdapters.INTEGER_FACTORY);
      var3.add(TypeAdapters.BOOLEAN_FACTORY);
      var3.add(TypeAdapters.BYTE_FACTORY);
      var3.add(TypeAdapters.SHORT_FACTORY);
      TypeAdapter var4 = this.longSerializationPolicy.typeAdapter();
      var3.add(TypeAdapters.newFactory(long.class, Long.class, var4));
      var3.add(TypeAdapters.newFactory(double.class, Double.class, this.doubleAdapter()));
      var3.add(TypeAdapters.newFactory(float.class, Float.class, this.floatAdapter()));
      var3.add(NumberTypeAdapter.getFactory(this.numberToNumberStrategy));
      var3.add(TypeAdapters.ATOMIC_INTEGER_FACTORY);
      var3.add(TypeAdapters.ATOMIC_BOOLEAN_FACTORY);
      var3.add(TypeAdapters.newFactory(AtomicLong.class, TypeAdapters.atomicLongAdapter(var4)));
      var3.add(TypeAdapters.newFactory(AtomicLongArray.class, TypeAdapters.atomicLongArrayAdapter(var4)));
      var3.add(TypeAdapters.ATOMIC_INTEGER_ARRAY_FACTORY);
      var3.add(TypeAdapters.CHARACTER_FACTORY);
      var3.add(TypeAdapters.STRING_BUILDER_FACTORY);
      var3.add(TypeAdapters.STRING_BUFFER_FACTORY);
      var3.add(TypeAdapters.BIG_DECIMAL_FACTORY);
      var3.add(TypeAdapters.BIG_INTEGER_FACTORY);
      var3.add(TypeAdapters.LAZILY_PARSED_NUMBER_FACTORY);
      var3.add(TypeAdapters.URL_FACTORY);
      var3.add(TypeAdapters.URI_FACTORY);
      var3.add(TypeAdapters.UUID_FACTORY);
      var3.add(TypeAdapters.CURRENCY_FACTORY);
      var3.add(TypeAdapters.LOCALE_FACTORY);
      var3.add(TypeAdapters.INET_ADDRESS_FACTORY);
      var3.add(TypeAdapters.BIT_SET_FACTORY);
      var3.add(DefaultDateTypeAdapter.DEFAULT_STYLE_FACTORY);
      var3.add(TypeAdapters.CALENDAR_FACTORY);
      TypeAdapterFactory var5 = TypeAdapters.javaTimeTypeAdapterFactory();
      if (var5 != null) {
         var3.add(var5);
      }

      var3.addAll(SqlTypesSupport.SQL_TYPE_FACTORIES);
      var3.add(ArrayTypeAdapter.FACTORY);
      var3.add(TypeAdapters.CLASS_FACTORY);
      var3.add(new CollectionTypeAdapterFactory(var1));
      var3.add(new MapTypeAdapterFactory(var1, this.complexMapKeySerialization));
      var3.add(var2);
      var3.add(TypeAdapters.ENUM_FACTORY);
      var3.add(new ReflectiveTypeAdapterFactory(var1, this.fieldNamingPolicy, this.excluder, var2, newImmutableList(this.reflectionFilters)));
      var3.trimToSize();
      return Collections.unmodifiableList(var3);
   }

   static <E> List<E> newImmutableList(Collection<E> var0) {
      if (var0.isEmpty()) {
         return Collections.emptyList();
      } else {
         return var0.size() == 1
            ? Collections.singletonList((E)(var0 instanceof List ? ((List)var0).get(0) : var0.iterator().next()))
            : Collections.unmodifiableList(Arrays.asList((E[])var0.toArray()));
      }
   }

   private TypeAdapter<Number> doubleAdapter() {
      return this.serializeSpecialFloatingPointValues ? TypeAdapters.DOUBLE : TypeAdapters.DOUBLE_STRICT;
   }

   private TypeAdapter<Number> floatAdapter() {
      return this.serializeSpecialFloatingPointValues ? TypeAdapters.FLOAT : TypeAdapters.FLOAT_STRICT;
   }

   private void addUserDefinedAdapters(List<TypeAdapterFactory> var1) {
      if (!this.factories.isEmpty()) {
         ArrayList var2 = new ArrayList<>(this.factories);
         Collections.reverse(var2);
         var1.addAll(var2);
      }

      if (!this.hierarchyFactories.isEmpty()) {
         ArrayList var3 = new ArrayList<>(this.hierarchyFactories);
         Collections.reverse(var3);
         var1.addAll(var3);
      }
   }

   private void addDateTypeAdapters(List<TypeAdapterFactory> var1) {
      boolean var3 = SqlTypesSupport.SUPPORTS_SQL_TYPES;
      TypeAdapterFactory var4 = null;
      TypeAdapterFactory var5 = null;
      TypeAdapterFactory var2;
      if (this.datePattern != null && !this.datePattern.trim().isEmpty()) {
         var2 = DateType.DATE.createAdapterFactory(this.datePattern);
         if (var3) {
            var4 = SqlTypesSupport.TIMESTAMP_DATE_TYPE.createAdapterFactory(this.datePattern);
            var5 = SqlTypesSupport.DATE_DATE_TYPE.createAdapterFactory(this.datePattern);
         }
      } else {
         if (this.dateStyle == 2 && this.timeStyle == 2) {
            return;
         }

         var2 = DateType.DATE.createAdapterFactory(this.dateStyle, this.timeStyle);
         if (var3) {
            var4 = SqlTypesSupport.TIMESTAMP_DATE_TYPE.createAdapterFactory(this.dateStyle, this.timeStyle);
            var5 = SqlTypesSupport.DATE_DATE_TYPE.createAdapterFactory(this.dateStyle, this.timeStyle);
         }
      }

      var1.add(var2);
      if (var3) {
         var1.add(var4);
         var1.add(var5);
      }
   }
}
