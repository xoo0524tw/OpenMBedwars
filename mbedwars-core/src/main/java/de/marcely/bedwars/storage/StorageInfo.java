package de.marcely.bedwars.storage;

import lombok.Generated;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;

public final class StorageInfo {
   private StorageType type = StorageType.LOCAL;
   private String host = "localhost";
   private int port = 3306;
   private String database = "mbedwars";
   private String username = "root";
   private String password = "";
   private String parameters = "?useUnicode=yes&characterEncoding=UTF-8&allowMultiQueries=true&serverTimezone=UTC";
   private String authDatabase = "admin";
   private boolean useSSL = false;
   private boolean authenticate = false;
   private boolean mssqlEncrypt = true;
   private boolean Za = false;

   public void saveToConfig() {
      ConfigValue.storage_type = this.type;
      if (this.type == StorageType.MONGODB) {
         ConfigValue.mongodb_host = this.host;
         ConfigValue.mongodb_port = this.port;
         ConfigValue.mongodb_database = this.database;
         ConfigValue.mongodb_user = this.username;
         ConfigValue.mongodb_password = this.password;
         ConfigValue.mongodb_use_ssl = this.useSSL;
         ConfigValue.mongodb_authenticate = this.authenticate;
         ConfigValue.mongodb_authdb = this.authDatabase;
      } else if (this.type.getJdbcSubprotocol() != null) {
         ConfigValue.sql_host = this.host;
         ConfigValue.sql_port = this.port;
         ConfigValue.sql_database = this.database;
         ConfigValue.sql_user = this.username;
         ConfigValue.sql_password = this.password;
         if (this.type == StorageType.MICROSOFT_SQL) {
            ConfigValue.sql_mssql_encrypt = this.mssqlEncrypt;
            ConfigValue.sql_mssql_integrated_security = this.Za;
         } else {
            ConfigValue.sql_parameters = this.parameters;
         }
      }
   }

   public static StorageInfo fromConfig() {
      return fromConfig(ConfigValue.storage_type);
   }

   public static StorageInfo fromConfig(StorageType var0) {
      StorageInfo var1 = new StorageInfo();
      var1.type = var0;
      if (var0 == StorageType.MONGODB) {
         var1.host = ConfigValue.mongodb_host;
         var1.port = ConfigValue.mongodb_port;
         var1.database = ConfigValue.mongodb_database;
         var1.username = ConfigValue.mongodb_user;
         var1.password = ConfigValue.mongodb_password;
         var1.useSSL = ConfigValue.mongodb_use_ssl;
         var1.authenticate = ConfigValue.mongodb_authenticate;
         var1.mssqlEncrypt = true;
         var1.Za = false;
         var1.authDatabase = ConfigValue.mongodb_authdb;
      } else if (var0.getJdbcSubprotocol() != null) {
         var1.host = ConfigValue.sql_host;
         var1.port = ConfigValue.sql_port;
         var1.database = ConfigValue.sql_database;
         var1.username = ConfigValue.sql_user;
         var1.password = ConfigValue.sql_password;
         if (var0 == StorageType.MICROSOFT_SQL) {
            var1.mssqlEncrypt = ConfigValue.sql_mssql_encrypt;
            var1.Za = ConfigValue.sql_mssql_integrated_security;
         } else {
            var1.parameters = ConfigValue.sql_parameters;
         }

         var1.useSSL = false;
         var1.authenticate = true;
      }

      return var1;
   }

   public void readFrom(ExpandedDataInputStream var1) {
      try {
         this.setType(StorageType.valueOf(var1.readString()));
         if (this.getType() != StorageType.LOCAL) {
            this.setHost(var1.readString());
            this.setPort(var1.readUnsignedShort());
            this.setDatabase(var1.readString());
            this.setUsername(var1.readString());
            this.setPassword(var1.readString());
            this.setUseSSL(var1.readBoolean());
            this.setAuthenticate(var1.readBoolean());
            this.setMssqlEncrypt(var1.readBoolean());
            this.setMssqlIntegratedSecurity(var1.readBoolean());
            this.setAuthDatabase(var1.readString());
         }
      } catch (Throwable var2) {
         throw sneakyThrow(var2);
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneakyThrow(Throwable var0) throws E {
      throw (E)var0;
   }

   @Generated
   public StorageType getType() {
      return this.type;
   }

   @Generated
   public String getHost() {
      return this.host;
   }

   @Generated
   public int getPort() {
      return this.port;
   }

   @Generated
   public String getDatabase() {
      return this.database;
   }

   @Generated
   public String getUsername() {
      return this.username;
   }

   @Generated
   public String getPassword() {
      return this.password;
   }

   @Generated
   public String getParameters() {
      return this.parameters;
   }

   @Generated
   public String getAuthDatabase() {
      return this.authDatabase;
   }

   @Generated
   public boolean isUseSSL() {
      return this.useSSL;
   }

   @Generated
   public boolean isAuthenticate() {
      return this.authenticate;
   }

   @Generated
   public boolean isMssqlEncrypt() {
      return this.mssqlEncrypt;
   }

   @Generated
   public boolean isMssqlIntegratedSecurity() {
      return this.Za;
   }

   @Generated
   public void setType(StorageType var1) {
      this.type = var1;
   }

   @Generated
   public void setHost(String var1) {
      this.host = var1;
   }

   @Generated
   public void setPort(int var1) {
      this.port = var1;
   }

   @Generated
   public void setDatabase(String var1) {
      this.database = var1;
   }

   @Generated
   public void setUsername(String var1) {
      this.username = var1;
   }

   @Generated
   public void setPassword(String var1) {
      this.password = var1;
   }

   @Generated
   public void setParameters(String var1) {
      this.parameters = var1;
   }

   @Generated
   public void setAuthDatabase(String var1) {
      this.authDatabase = var1;
   }

   @Generated
   public void setUseSSL(boolean var1) {
      this.useSSL = var1;
   }

   @Generated
   public void setAuthenticate(boolean var1) {
      this.authenticate = var1;
   }

   @Generated
   public void setMssqlEncrypt(boolean var1) {
      this.mssqlEncrypt = var1;
   }

   @Generated
   public void setMssqlIntegratedSecurity(boolean var1) {
      this.Za = var1;
   }

   @Generated
   @Override
   public String toString() {
      return "StorageInfo(type="
         + this.getType()
         + ", host="
         + this.getHost()
         + ", port="
         + this.getPort()
         + ", database="
         + this.getDatabase()
         + ", username="
         + this.getUsername()
         + ", password="
         + this.getPassword()
         + ", parameters="
         + this.getParameters()
         + ", authDatabase="
         + this.getAuthDatabase()
         + ", useSSL="
         + this.isUseSSL()
         + ", authenticate="
         + this.isAuthenticate()
         + ", encrypt="
         + this.isMssqlEncrypt()
         + ", integratedSecurity="
         + this.isMssqlIntegratedSecurity()
         + ")";
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      }

      if (!(var1 instanceof StorageInfo)) {
         return false;
      }

      StorageInfo var2 = (StorageInfo)var1;
      if (this.getPort() != var2.getPort()) {
         return false;
      }

      if (this.isUseSSL() != var2.isUseSSL()) {
         return false;
      }

      if (this.isAuthenticate() != var2.isAuthenticate()) {
         return false;
      }

      if (this.isMssqlEncrypt() != var2.isMssqlEncrypt()) {
         return false;
      }

      if (this.isMssqlIntegratedSecurity() != var2.isMssqlIntegratedSecurity()) {
         return false;
      }

      StorageType var3 = this.getType();
      StorageType var4 = var2.getType();
      if (var3 == null ? var4 == null : var3.equals(var4)) {
         String var5 = this.getHost();
         String var6 = var2.getHost();
         if (var5 == null ? var6 == null : var5.equals(var6)) {
            String var7 = this.getDatabase();
            String var8 = var2.getDatabase();
            if (var7 == null ? var8 == null : var7.equals(var8)) {
               String var9 = this.getUsername();
               String var10 = var2.getUsername();
               if (var9 == null ? var10 == null : var9.equals(var10)) {
                  String var11 = this.getPassword();
                  String var12 = var2.getPassword();
                  if (var11 == null ? var12 == null : var11.equals(var12)) {
                     String var13 = this.getParameters();
                     String var14 = var2.getParameters();
                     if (var13 == null ? var14 == null : var13.equals(var14)) {
                        String var15 = this.getAuthDatabase();
                        String var16 = var2.getAuthDatabase();
                        return var15 == null ? var16 == null : var15.equals(var16);
                     } else {
                        return false;
                     }
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getPort();
      var2 = var2 * 59 + (this.isUseSSL() ? 79 : 97);
      var2 = var2 * 59 + (this.isAuthenticate() ? 79 : 97);
      var2 = var2 * 59 + (this.isMssqlEncrypt() ? 79 : 97);
      var2 = var2 * 59 + (this.isMssqlIntegratedSecurity() ? 79 : 97);
      StorageType var3 = this.getType();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      String var4 = this.getHost();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      String var5 = this.getDatabase();
      var2 = var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      String var6 = this.getUsername();
      var2 = var2 * 59 + (var6 == null ? 43 : var6.hashCode());
      String var7 = this.getPassword();
      var2 = var2 * 59 + (var7 == null ? 43 : var7.hashCode());
      String var8 = this.getParameters();
      var2 = var2 * 59 + (var8 == null ? 43 : var8.hashCode());
      String var9 = this.getAuthDatabase();
      return var2 * 59 + (var9 == null ? 43 : var9.hashCode());
   }
}
