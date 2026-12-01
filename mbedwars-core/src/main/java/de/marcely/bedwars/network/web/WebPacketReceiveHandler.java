package de.marcely.bedwars.network.web;

import de.marcely.bedwars.network.web.packet.WebAvailableUpdateAnnouncementPacket;
import de.marcely.bedwars.network.web.packet.WebMessagePacket;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;
import de.marcely.bedwars.network.web.packet.library.WebDownloadLibraryReplyPacket;
import de.marcely.bedwars.network.web.packet.library.WebGetAvailableLibrariesReplyPacket;
import de.marcely.bedwars.network.web.packet.login.WebLoginReplyPacket;
import de.marcely.bedwars.network.web.packet.login.WebLoginState;
import de.marcely.bedwars.network.web.packet.login.WebLoginUserInfoReplyPacket;
import de.marcely.bedwars.network.web.packet.setup.WebSetupDownloadURLReplyPacket;
import de.marcely.bedwars.network.web.packet.setup.WebSetupFinish;
import de.marcely.bedwars.network.web.packet.setup.WebSetupInitReply;
import de.marcely.bedwars.network.web.packet.setup.WebSetupMigrate;
import de.marcely.bedwars.network.web.packet.setup.WebSetupTestStorage;

public abstract class WebPacketReceiveHandler {
   public void handleLoginReply(WebLoginReplyPacket var1) {
   }

   public void handleLoginUserInfoReply(WebLoginUserInfoReplyPacket var1) {
   }

   public void handleGetAvailableLibrariesReply(WebGetAvailableLibrariesReplyPacket var1) {
   }

   public void handleDownloadLibraryReply(WebDownloadLibraryReplyPacket var1) {
   }

   public void handleAvailableUpdateAnnouncement(WebAvailableUpdateAnnouncementPacket var1) {
   }

   public void handleMessage(WebMessagePacket var1) {
   }

   public void handleSetupInitReply(WebSetupInitReply var1) {
   }

   public void handleSetupMigrate(WebSetupMigrate var1) {
   }

   public void handleSetupTestStorage(WebSetupTestStorage var1) {
   }

   public void handleSetupFinish(WebSetupFinish var1) {
   }

   public void handleSetupDownloadUrlReply(WebSetupDownloadURLReplyPacket var1) {
   }

   public void dispatch(WebPacket var1, WebLoginState var2) {
      WebPacketType var3 = var1.getType();
      switch (var2) {
         case LOGIN_1:
            if (var3 == WebPacketType.LOGIN_REPLY) {
               this.handleLoginReply((WebLoginReplyPacket)var1);
            }
            break;
         case LOGIN_2:
            if (var3 == WebPacketType.LOGIN_USER_INFO_REPLY) {
               this.handleLoginUserInfoReply((WebLoginUserInfoReplyPacket)var1);
            }
            break;
         case CONNECTED:
            switch (var3) {
               case GET_AVAILABLE_LIBRARIES_REPLY:
                  this.handleGetAvailableLibrariesReply((WebGetAvailableLibrariesReplyPacket)var1);
                  break;
               case DOWNLOAD_LIBRARY_REPLY:
                  this.handleDownloadLibraryReply((WebDownloadLibraryReplyPacket)var1);
                  break;
               case AVAILABLE_UPDATE_ANNOUNCEMENT:
                  this.handleAvailableUpdateAnnouncement((WebAvailableUpdateAnnouncementPacket)var1);
                  break;
               case MESSAGE:
                  this.handleMessage((WebMessagePacket)var1);
                  break;
               case SETUP_INIT_REPLY:
                  this.handleSetupInitReply((WebSetupInitReply)var1);
                  break;
               case SETUP_MIGRATE:
                  this.handleSetupMigrate((WebSetupMigrate)var1);
                  break;
               case SETUP_TEST_STORAGE:
                  this.handleSetupTestStorage((WebSetupTestStorage)var1);
                  break;
               case SETUP_FINISH:
                  this.handleSetupFinish((WebSetupFinish)var1);
                  break;
               case SETUP_DOWNLOAD_URL_REPLY:
                  this.handleSetupDownloadUrlReply((WebSetupDownloadURLReplyPacket)var1);
            }
      }
   }
}
