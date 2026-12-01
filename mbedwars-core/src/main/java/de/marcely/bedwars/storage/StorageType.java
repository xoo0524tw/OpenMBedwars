package de.marcely.bedwars.storage;

import de.marcely.bedwars.api.MigrationProcess.Origin;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Helper;
import de.marcely.bedwars.core.module.Module;

public enum StorageType {
   LOCAL,
   MYSQL,
   MARIADB,
   MICROSOFT_SQL,
   MONGODB;

   @Nullable
   public Module getDriverModule() {
      switch (this) {
         case MYSQL:
            return Module.DRIVER_MYSQL;
         case MARIADB:
            return Module.DRIVER_MARIADB;
         case MICROSOFT_SQL:
            return Module.DRIVER_MICROSOFT_SQL;
         case MONGODB:
            return Module.DRIVER_MONGODB_V5;
         default:
            return null;
      }
   }

   public String getDisplayName() {
      switch (this) {
         case MYSQL:
            return "MySQL";
         case MARIADB:
            return "MariaDB";
         case MICROSOFT_SQL:
            return "Microsoft-SQL";
         case MONGODB:
            return "MongoDB";
         default:
            return this.name().toLowerCase();
      }
   }

   @Nullable
   public String getJdbcSubprotocol() {
      switch (this) {
         case MYSQL:
            return "mysql";
         case MARIADB:
            return "mariadb";
         case MICROSOFT_SQL:
            return "sqlserver";
         default:
            return null;
      }
   }

   @Nullable
   public String getDriverClassName() {
      if (this.getJdbcSubprotocol() == null) {
         return null;
      } else if (this.getDriverModule() != null) {
         return this.getDriverModule().getMainClassName();
      } else {
         throw new IllegalStateException("Missing implementation for " + this);
      }
   }

   public Origin toMigrationOrigin() {
      switch (this) {
         case LOCAL:
            return Origin.LOCAL;
         case MONGODB:
            return Origin.MONGO_DB;
         default:
            return Origin.SQL;
      }
   }

   @Nullable
   public static StorageType parse(String var0) {
      var0 = var0.replaceAll("[_-]*\\s*", "");

      for (StorageType var4 : values()) {
         if (Helper.get().remove(var4.name(), '_').equalsIgnoreCase(var0) || var4.getDisplayName().equalsIgnoreCase(var0) || var0.equalsIgnoreCase(var4.getJdbcSubprotocol())) {
            return var4;
         }
      }

      return null;
   }

   @Nullable
   public static StorageType fromMigrationOrigin(Origin var0) {
      switch (var0) {
         case LOCAL:
            return LOCAL;
         case SQL:
            return MYSQL;
         case MONGO_DB:
            return MONGODB;
         default:
            return null;
      }
   }
}
