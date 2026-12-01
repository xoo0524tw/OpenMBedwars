package de.marcely.bedwars.network.web.packet;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.function.Supplier;
import lombok.Generated;
import de.marcely.bedwars.network.web.packet.library.WebDownloadLibraryPacket;
import de.marcely.bedwars.network.web.packet.library.WebDownloadLibraryReplyPacket;
import de.marcely.bedwars.network.web.packet.library.WebGetAvailableLibrariesPacket;
import de.marcely.bedwars.network.web.packet.library.WebGetAvailableLibrariesReplyPacket;
import de.marcely.bedwars.network.web.packet.login.WebLoginPacket;
import de.marcely.bedwars.network.web.packet.login.WebLoginPlatformPacket;
import de.marcely.bedwars.network.web.packet.login.WebLoginReplyPacket;
import de.marcely.bedwars.network.web.packet.login.WebLoginUserInfoPacket;
import de.marcely.bedwars.network.web.packet.login.WebLoginUserInfoReplyPacket;
import de.marcely.bedwars.network.web.packet.setup.WebSetupDownloadURLPacket;
import de.marcely.bedwars.network.web.packet.setup.WebSetupDownloadURLReplyPacket;
import de.marcely.bedwars.network.web.packet.setup.WebSetupFinish;
import de.marcely.bedwars.network.web.packet.setup.WebSetupFinishReply;
import de.marcely.bedwars.network.web.packet.setup.WebSetupInit;
import de.marcely.bedwars.network.web.packet.setup.WebSetupInitReply;
import de.marcely.bedwars.network.web.packet.setup.WebSetupMigrate;
import de.marcely.bedwars.network.web.packet.setup.WebSetupMigrateUpdate;
import de.marcely.bedwars.network.web.packet.setup.WebSetupTestStorage;
import de.marcely.bedwars.network.web.packet.setup.WebSetupTestStorageReply;

public enum WebPacketType {
   LOGIN(0, WebLoginPacket::new),
   LOGIN_REPLY(1, WebLoginReplyPacket::new),
   LOGIN_USER_INFO(2, WebLoginUserInfoPacket::new),
   LOGIN_USER_INFO_REPLY(3, WebLoginUserInfoReplyPacket::new),
   LOGIN_PLATFORM(4, WebLoginPlatformPacket::new),
   GET_AVAILABLE_LIBRARIES(16, WebGetAvailableLibrariesPacket::new),
   GET_AVAILABLE_LIBRARIES_REPLY(17, WebGetAvailableLibrariesReplyPacket::new),
   DOWNLOAD_LIBRARY(32, WebDownloadLibraryPacket::new),
   DOWNLOAD_LIBRARY_REPLY(33, WebDownloadLibraryReplyPacket::new),
   AVAILABLE_UPDATE_ANNOUNCEMENT(48, WebAvailableUpdateAnnouncementPacket::new),
   MESSAGE(49, WebMessagePacket::new),
   SETUP_INIT(64, WebSetupInit::new),
   SETUP_INIT_REPLY(65, WebSetupInitReply::new),
   SETUP_TEST_STORAGE(66, WebSetupTestStorage::new),
   SETUP_TEST_STORAGE_REPLY(67, WebSetupTestStorageReply::new),
   SETUP_FINISH(68, WebSetupFinish::new),
   SETUP_FINISH_REPLY(69, WebSetupFinishReply::new),
   SETUP_MIGRATE(70, WebSetupMigrate::new),
   SETUP_MIGRATE_UPDATE(71, WebSetupMigrateUpdate::new),
   SETUP_DOWNLOAD_URL(73, WebSetupDownloadURLPacket::new),
   SETUP_DOWNLOAD_URL_REPLY(74, WebSetupDownloadURLReplyPacket::new);

   private final byte id;
   private final Supplier<WebPacket> constructor;

   WebPacketType(int var3, Supplier<WebPacket> var4) {
      this.id = (byte)var3;
      this.constructor = var4;
   }

   public WebPacket createPacket() {
      return this.constructor.get();
   }

   @Nullable
   public static WebPacketType fromId(byte var0) {
      for (WebPacketType var4 : values()) {
         if (var4.getId() == var0) {
            return var4;
         }
      }

      return null;
   }

   @Generated
   public byte getId() {
      return this.id;
   }
}
