package de.marcely.bedwars.network.web.packet.setup;

import de.marcely.bedwars.arena.spawner.TemplateType;
import de.marcely.bedwars.storage.StorageInfo;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebSetupFinish extends WebPacket {
   public String ipDisplay;
   public String dateFormat;
   public String performancePreset;
   public String language;
   public boolean languagePerUser;
   public TemplateType templateType;
   public StorageInfo storageInfo;
   public boolean metricsEnabled;

   @Override
   public WebPacketType getType() {
      return WebPacketType.SETUP_FINISH;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) {
      throw new UnsupportedOperationException();
   }

   @Override
   protected void readData(ExpandedDataInputStream var1) { try {
      this.ipDisplay = var1.readString();
      this.dateFormat = var1.readString();
      this.performancePreset = var1.readString();
      this.language = var1.readString();
      this.languagePerUser = var1.readBoolean();
      this.templateType = TemplateType.valueOf(var1.readString());
      this.metricsEnabled = var1.readBoolean();
      (this.storageInfo = new StorageInfo()).readFrom(var1);
    } catch (Throwable _st) { throw WebSetupFinish._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
