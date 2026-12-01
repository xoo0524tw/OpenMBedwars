package de.marcely.bedwars.network.bungee;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.message.MessageHandler;
import de.marcely.bedwars.message.MessageType;

public final class BungeeMessageTransmitter implements Listener {
   private static final byte PROTOCOL_VERSION = 1;
   private final BungeecordManager manager;
   private final MessageHandler messageHandler;
   private boolean isRunning;
   private final Queue<BungeeMessageTransmitter.QueuedMessage> outgoingQueue = new ConcurrentLinkedQueue<>();
   private final Queue<byte[]> incomingQueue = new ConcurrentLinkedQueue<>();

   public BungeeMessageTransmitter(BungeecordManager var1, MessageHandler var2) {
      this.manager = var1;
      this.messageHandler = var2;
   }

   public void run() {
      if (!this.isRunning) {
         this.isRunning = true;
         this.outgoingQueue.clear();
         this.incomingQueue.clear();
      }
   }

   public void stop() {
      this.isRunning = false;
   }

   public void tick() {
      this.flushOutgoing();
      if (this.isRunning) {
         this.processIncoming();
      }
   }

   public void enqueue(Consumer<ByteArrayDataOutput> var1, BooleanSupplier var2, @Nullable Player var3) {
      this.outgoingQueue.add(new BungeeMessageTransmitter.QueuedMessage(var1, var2, var3));
   }

   public void sendMessage(BungeeMessage var1, String var2, long var3) {
      if (this.isRunning) {
         long var5 = var3 > 0L ? System.currentTimeMillis() + var3 * 1000L : -1L;
         this.outgoingQueue.add(new BungeeMessageTransmitter.QueuedMessage(var3x -> {
            ByteArrayDataOutput var4 = ByteStreams.newDataOutput();
            var4.writeByte(1);
            var4.writeUTF(this.manager.getServerName());
            var4.writeByte(var1.getType().getId());
            var1.write(var4);
            byte[] var5x = var4.toByteArray();
            var3x.writeUTF("Forward");
            var3x.writeUTF(var2);
            var3x.writeUTF("mbedwars:srvtosrv");
            var3x.writeShort(var5x.length);
            var3x.write(var5x);
         }, () -> System.currentTimeMillis() <= var5, null));
      }
   }

   public void enqueueIncoming(byte[] var1) {
      if (this.isRunning) {
         this.incomingQueue.add(var1);
      }
   }

   private void flushOutgoing() {
      if (!this.outgoingQueue.isEmpty()) {
         this.outgoingQueue.removeIf(var0 -> !var0.validityCheck.getAsBoolean());
         if (MBedwars.getState().isTaskable()) {
            if (!this.outgoingQueue.isEmpty()) {
               Player var1 = this.manager.pickRandomPlayer(Collections.emptyList());
               if (var1 == null) {
                  return;
               }

               BungeeMessageTransmitter.QueuedMessage var2;
               while ((var2 = this.outgoingQueue.poll()) != null) {
                  if (var2.preferredPlayer != null && this.manager.isPlayerReady(var2.preferredPlayer)) {
                     var1 = var2.preferredPlayer;
                  }

                  try {
                     ByteArrayDataOutput var3 = ByteStreams.newDataOutput();
                     var2.writer.accept(var3);
                     var1.sendPluginMessage(MBedwars.instance, "BungeeCord", var3.toByteArray());
                     var1 = this.manager.pickRandomPlayer(Collections.emptyList());
                     if (var1 == null) {
                        return;
                     }
                  } catch (Exception var4) {
                     var4.printStackTrace();
                  }
               }
            }
         }
      }
   }

   private void processIncoming() {
      if (!this.incomingQueue.isEmpty()) {
         byte[] var1;
         while ((var1 = this.incomingQueue.poll()) != null) {
            try {
               ByteArrayDataInput var2 = ByteStreams.newDataInput(var1);
               byte var3 = var2.readByte();
               if (var3 > 1) {
                  throw new IllegalStateException("Received messsage with unsupported protocol version (" + var3 + ", we are on " + 1 + ")");
               }

               String var4 = var2.readUTF();
               MessageType var5 = MessageType.fromId(var2.readByte());
               if (var5 == null) {
                  return;
               }

               BungeeMessage var6 = var5.newInstance();
               var6.sourceServer = var4;
               var6.read(var2);
               this.messageHandler.handle(var6);
            } catch (Exception var7) {
               var7.printStackTrace();
            }
         }
      }
   }

   public String getDebugStatus() {
      return "Writing: " + this.outgoingQueue.size() + " | Reading: " + this.incomingQueue.size();
   }

   public static final class QueuedMessage {
      public final Consumer<ByteArrayDataOutput> writer;
      public final BooleanSupplier validityCheck;
      public final Player preferredPlayer;

      @Generated
      public QueuedMessage(Consumer<ByteArrayDataOutput> var1, BooleanSupplier var2, Player var3) {
         this.writer = var1;
         this.validityCheck = var2;
         this.preferredPlayer = var3;
      }
   }
}
