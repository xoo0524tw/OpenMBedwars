package de.marcely.bedwars.core.module;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;

public enum Module {
   DRIVER_MYSQL(3, false, "de.marcely.bedwars.libraries.com.mysql.cj.jdbc.Driver"),
   DRIVER_MARIADB(7, false, "de.marcely.bedwars.libraries.org.mariadb.jdbc.Driver"),
   DRIVER_MICROSOFT_SQL(8, false, "de.marcely.bedwars.libraries.com.microsoft.sqlserver.jdbc.SQLServerDriver"),
   DRIVER_MONGODB_V5(
      9,
      false,
      "de.marcely.bedwars.libraries.com.mongodb.client.MongoClient",
      "de.marcely.bedwars.storage.mongodb.MongoDBStorage",
      "de.marcely.bedwars.storage.mongodb.AbstractMongoDBHandler",
      "de.marcely.bedwars.storage.mongodb.MongoDBHandlerAchievements",
      "de.marcely.bedwars.storage.mongodb.MongoDBHandlerGeneric",
      "de.marcely.bedwars.storage.mongodb.MongoDBHandlerGeneric$1",
      "de.marcely.bedwars.storage.mongodb.MongoDBHandlerGeneric$2",
      "de.marcely.bedwars.storage.mongodb.MongoDBHandlerProperties",
      "de.marcely.bedwars.storage.mongodb.MongoDBHandlerStats"
   );

   private final short id;
   private final boolean autoLoad;
   private final String mainClassName;
   private final String[] classNames;
   private boolean loaded = false;
   private Class<?> loadedClass;

   Module(int var3, boolean var4, String var5, String... var6) {
      this.id = (short)var3;
      this.autoLoad = var4;
      this.mainClassName = var5;
      this.classNames = var6;
   }

   @Nullable
   public static Module getById(short var0) {
      for (Module var4 : values()) {
         if (var4.id == var0) {
            return var4;
         }
      }

      return null;
   }

   @Generated
   public short getId() {
      return this.id;
   }

   @Generated
   public boolean isAutoLoad() {
      return this.autoLoad;
   }

   @Generated
   public String getMainClassName() {
      return this.mainClassName;
   }

   @Generated
   public String[] getClassNames() {
      return this.classNames;
   }

   @Generated
   public boolean isLoaded() {
      return this.loaded;
   }

   @Generated
   public void setLoaded(boolean var1) {
      this.loaded = var1;
   }

   @Generated
   public Class<?> getLoadedClass() {
      return this.loadedClass;
   }

   @Generated
   public void setLoadedClass(Class<?> var1) {
      this.loadedClass = var1;
   }
}
