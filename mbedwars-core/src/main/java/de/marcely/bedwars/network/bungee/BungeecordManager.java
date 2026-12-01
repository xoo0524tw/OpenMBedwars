package de.marcely.bedwars.network.bungee;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.player.ImplRemotePlayer;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.BaseMessageHandler;

public final class BungeecordManager implements PluginMessageListener {
   public static final String SUBCHANNEL = "mbedwars:srvtosrv";
   private static final int SERVER_NAME_REQUEST_COOLDOWN_MS = 1800000;
   private final BaseMessageHandler messageHandler;
   private final BungeeMessageTransmitter transmitter;
   private String serverName;
   private long lastServerNameRequestTime = -1L;

   public BungeecordManager() {
      this.transmitter = new BungeeMessageTransmitter(this, this.messageHandler = new BaseMessageHandler(this));
   }

   public void register() {
      Bukkit.getMessenger().registerOutgoingPluginChannel(MBedwars.instance, "BungeeCord");
      Bukkit.getMessenger().registerIncomingPluginChannel(MBedwars.instance, "BungeeCord", this);
   }

   public void unregister() {
      Bukkit.getMessenger().unregisterOutgoingPluginChannel(MBedwars.instance);
      Bukkit.getMessenger().unregisterIncomingPluginChannel(MBedwars.instance);
      this.transmitter.stop();
   }

   public void onPluginMessageReceived(String var1, Player var2, byte[] var3) {
      if (var1.equals("BungeeCord")) {
         ByteArrayDataInput var4 = ByteStreams.newDataInput(var3);
         String var5 = var4.readUTF();
         switch (var5) {
            case "GetServer":
               this.setServerName(var4.readUTF());
               break;
            case "mbedwars:srvtosrv":
               byte[] var8 = new byte[var4.readShort()];
               var4.readFully(var8);
               this.transmitter.enqueueIncoming(var8);
         }
      }
   }

   private void setServerName(String var1) {
      if (this.serverName == null) {
         this.serverName = var1;
         Service.storageConnector.getGenericHandler().releaseServerLocks(var1);
         this.transmitter.run();
         Console.info("Detected that you are running a proxy network (Server channel: " + var1 + "). Enhanced support is now active");
      }
   }

   public void requestServerName() {
      if (this.serverName == null) {
         long var1 = System.currentTimeMillis();
         if (var1 - this.lastServerNameRequestTime >= 1800000L) {
            long var3 = System.currentTimeMillis() + 1800000L;
            this.transmitter.enqueue(var0 -> var0.writeUTF("GetServer"), () -> this.serverName == null && System.currentTimeMillis() < var3, null);
            this.lastServerNameRequestTime = var1;
         }
      }
   }

   public void sendToServer(Player var1, String var2) {
      this.sendToServer(new ImplRemotePlayer(var1), var2);
   }

   public void sendToServer(ImplRemotePlayer var1, String var2) {
      if (var1.isOnline() && var1.isLocal()) {
         long var3 = 1000L - (System.currentTimeMillis() - var1.getLoginTime().toEpochMilli());
         if (var3 > 0L) {
            Bukkit.getScheduler().runTaskLaterAsynchronously(MBedwars.instance, () -> this.sendToServer(var1, var2), (long)Math.ceil(var3 / 50.0));
         } else {
            this.transmitter.enqueue(var2x -> {
               var2x.writeUTF("ConnectOther");
               var2x.writeUTF(var1.getName());
               var2x.writeUTF(var2);
            }, () -> var1.isOnline(), var1.asBukkit());
         }
      }
   }

   public boolean isPlayerReady(Player var1) {
      if (!var1.isOnline()) {
         return false;
      }

      Set var2 = var1.getListeningPluginChannels();
      return !var2.contains("BungeeCord") ? false : Service.weakMetadataStore.contains(var1, Key.NETTY_INJECTION);
   }

   @Nullable
   public Player pickRandomPlayer(Collection<Player> var1) {
      Collection var2 = Bukkit.getOnlinePlayers();
      Player[] var3 = new Player[Math.min(15, var2.size())];
      if (var3.length == 0) {
         return null;
      }

      Iterator var4 = var2.iterator();
      int var5 = 0;

      while (var5 < var3.length && var4.hasNext()) {
         Player var6 = (Player)var4.next();
         if (this.isPlayerReady(var6) && !var1.contains(var6)) {
            var3[var5++] = var6;
         }
      }

      if (var5 == 0) {
         return var1.isEmpty() ? null : this.pickRandomPlayer(Collections.emptyList());
      } else {
         return var3[ThreadLocalRandom.current().nextInt(var5)];
      }
   }

   @Generated
   public BaseMessageHandler getMessageHandler() {
      return this.messageHandler;
   }

   @Generated
   public BungeeMessageTransmitter getTransmitter() {
      return this.transmitter;
   }

   @Generated
   public String getServerName() {
      return this.serverName;
   }
}
