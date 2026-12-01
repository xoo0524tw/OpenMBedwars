package de.marcely.bedwars.network.web.packet.setup;

import de.marcely.bedwars.api.MigrationProcess.Origin;
import de.marcely.bedwars.arena.spawner.TemplateType;
import de.marcely.bedwars.storage.StorageType;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebSetupInit extends WebPacket {
   public int sessionId;
   public byte protocolVersion;
   public StorageType[] storageTypes;
   public TemplateType[] templateTypes;
   public WebSetupInit.LanguageEntry[] languages;
   public Origin[] migrationOrigins;
   public String[] collectedDataDescriptions;

   @Override
   public WebPacketType getType() {
      return WebPacketType.SETUP_INIT;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) { try {
      var1.writeInt(this.sessionId);
      var1.writeByte(this.protocolVersion);
      var1.writeByte(this.storageTypes.length);
      var1.writeByte(this.templateTypes.length);
      var1.writeShort(this.languages.length);
      var1.writeByte(this.migrationOrigins.length);

      for (StorageType var5 : this.storageTypes) {
         var1.writeString(var5.name());
      }

      for (TemplateType var18 : this.templateTypes) {
         var1.writeString(var18.name());
      }

      for (WebSetupInit.LanguageEntry var19 : this.languages) {
         var1.writeString(var19.name);
         var1.writeString(var19.language);
         var1.writeString(var19.country);
         var1.writeDouble(var19.completeness);
      }

      for (Origin var20 : this.migrationOrigins) {
         var1.writeString(var20.name());
      }

      var1.writeByte(this.collectedDataDescriptions.length);

      for (String var21 : this.collectedDataDescriptions) {
         var1.writeString(var21);
      }
    } catch (Throwable _st) { throw WebSetupInit._sneakyThrow(_st); } }

   @Override
   protected void readData(ExpandedDataInputStream var1) {
      throw new UnsupportedOperationException();
   }

   public static final class LanguageEntry {
      public String name;
      public String language;
      public String country;
      public double completeness;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
