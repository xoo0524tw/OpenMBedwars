package de.marcely.bedwars.network.web.packet.login;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginDescriptionFile;
import de.marcely.bedwars.storage.StorageType;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebLoginUserInfoPacket extends WebPacket {
   public boolean metricsEnabled;
   public String bukkitVersion;
   public String mcVersionName;
   public WebLoginUserInfoPacket.PluginEntry[] plugins;
   public int onlinePlayersCount;
   public int playingPlayersCount;
   public int maxPlayersCount;
   public int majorVersion;
   public int patchVersion;
   public int revision;
   public int arenasCount;
   public boolean remoteStorage;
   public StorageType storageType;
   public String ipDisplay;
   public String languageFile;
   @Nullable
   public byte[] macAddress;

   @Override
   public WebPacketType getType() {
      return WebPacketType.LOGIN_USER_INFO;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) { try {
      var1.writeBoolean(this.metricsEnabled);
      if (this.metricsEnabled) {
         var1.writeString(this.bukkitVersion);
         var1.writeString(this.mcVersionName);
         int var2 = Math.min(65534, this.plugins.length);
         var1.writeShort(var2);

         for (int var3 = 0; var3 < var2; var3++) {
            this.plugins[var3].write(var1);
         }

         var1.writeBoolean(this.macAddress != null);
         if (this.macAddress != null) {
            var1.writeByteArray(this.macAddress);
         }

         var1.writeShort(this.onlinePlayersCount);
         var1.writeShort(this.playingPlayersCount);
         var1.writeShort(Math.max(1, this.maxPlayersCount));
         var1.writeShort(this.majorVersion);
         var1.writeShort(this.patchVersion);
         var1.writeShort(this.revision);
         var1.writeShort(this.arenasCount);
         var1.writeBoolean(this.remoteStorage);
         if (this.remoteStorage) {
            var1.writeString(this.storageType.name());
         }

         var1.writeString(this.ipDisplay);
         var1.writeString(this.languageFile);
      }
    } catch (Throwable _st) { throw WebLoginUserInfoPacket._sneakyThrow(_st); } }

   @Override
   protected void readData(ExpandedDataInputStream var1) {
      throw new UnsupportedOperationException();
   }

   public static final class PluginEntry {
      public String name;
      public String[] authors;
      public String mainClass;
      public String dz;

      public void write(ExpandedDataOutputStream var1) { try {
         var1.writeString(this.name);
         var1.writeString(this.mainClass);
         var1.writeString(this.dz);
         int var2 = Math.min(255, this.authors.length);
         var1.writeByte(var2);

         for (int var3 = 0; var3 < var2; var3++) {
            var1.writeString(this.authors[var3]);
         }
       } catch (Throwable _st) { throw WebLoginUserInfoPacket._sneakyThrow(_st); } }

      public static WebLoginUserInfoPacket.PluginEntry fromPlugin(Plugin var0) {
         WebLoginUserInfoPacket.PluginEntry var1 = new WebLoginUserInfoPacket.PluginEntry();
         PluginDescriptionFile var2 = var0.getDescription();
         var1.name = var0.getName();
         if (var2.getAuthors() != null) {
            var1.authors = var2.getAuthors().toArray(new String[0]);
         } else {
            var1.authors = new String[0];
         }

         if (var2.getMain() != null) {
            var1.mainClass = var2.getMain();
         } else {
            var1.mainClass = "";
         }

         if (var2.getVersion() != null) {
            var1.dz = var2.getVersion();
         } else {
            var1.dz = "";
         }

         return var1;
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
