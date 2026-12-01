package de.marcely.bedwars.libraries.com.google.gson.internal.sql;

import de.marcely.bedwars.libraries.com.google.gson.Gson;
import de.marcely.bedwars.libraries.com.google.gson.TypeAdapter;
import de.marcely.bedwars.libraries.com.google.gson.TypeAdapterFactory;
import de.marcely.bedwars.libraries.com.google.gson.reflect.TypeToken;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonReader;
import de.marcely.bedwars.libraries.com.google.gson.stream.JsonWriter;
import java.sql.Timestamp;
import java.util.Date;

class SqlTimestampTypeAdapter extends TypeAdapter<Timestamp> {
   static final TypeAdapterFactory FACTORY = new TypeAdapterFactory() {
      public <T> TypeAdapter<T> create(Gson var1, TypeToken<T> var2) {
         if (var2.getRawType() == Timestamp.class) {
            TypeAdapter var3 = var1.getAdapter(Date.class);
            return (TypeAdapter<T>)new SqlTimestampTypeAdapter(var3);
         } else {
            return null;
         }
      }
   };
   private final TypeAdapter<Date> dateTypeAdapter;

   private SqlTimestampTypeAdapter(TypeAdapter<Date> var1) {
      this.dateTypeAdapter = var1;
   }

   public Timestamp read(JsonReader var1) {
      Date var2 = this.dateTypeAdapter.read(var1);
      return var2 != null ? new Timestamp(var2.getTime()) : null;
   }

   public void write(JsonWriter var1, Timestamp var2) {
      this.dateTypeAdapter.write(var1, var2);
   }
}
