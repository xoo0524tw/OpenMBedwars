package de.marcely.bedwars.compat;

import de.marcely.bedwars.network.packet.PacketReader.Registry;
import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelPromise;
import io.netty.channel.ChannelHandler.Sharable;
import java.util.NoSuchElementException;
import de.marcely.bedwars.network.packet.NettyInjection;
import de.marcely.bedwars.network.packet.NettyInjector;
import de.marcely.bedwars.network.packet.PacketReader;

@Sharable
public final class BukkitInjector extends ChannelDuplexHandler implements NettyInjector {
   private final NettyInjection Wc;
   private Channel Wd = null;

   public BukkitInjector(NettyInjection var1) {
      this.Wc = var1;
   }

   private boolean isInjected() {
      return this.Wd != null && this.Wd.isActive() && this.Wd.pipeline().names().contains("MBedwars_NI");
   }

   public boolean inject() {
      if (this.isInjected()) {
         return false;
      }

      try {
         this.Wd = (Channel)Version.getEntityHandler().getChannel(this.Wc.getPlayer());

         try {
            this.Wd.pipeline().addBefore("packet_handler", "MBedwars_NI", this);
         } catch (IllegalArgumentException var2) {
            this.Wd.pipeline().remove("MBedwars_NI");
            this.Wd.pipeline().addBefore("packet_handler", "MBedwars_NI", this);
         }
      } catch (NoSuchElementException var3) {
         return false;
      } catch (Exception var4) {
         var4.printStackTrace();
      }

      return true;
   }

   public boolean uninject() {
      if (!this.isInjected()) {
         return false;
      }

      try {
         ChannelPipeline var1 = this.Wd.pipeline();
         ChannelHandlerContext var2 = var1.context("MBedwars_NI");
         if (var2 == null) {
            return false;
         }

         var2.executor().execute(() -> {
            try {
               var1.remove(var2.handler());
            } catch (NoSuchElementException var3) {
            }
         });
         return true;
      } catch (Exception var7) {
         var7.printStackTrace();
         return false;
      } finally {
         this.Wd = null;
      }
   }

   public void channelRead(ChannelHandlerContext var1, Object var2) { try {
      Object var3 = var2;

      try {
         PacketReader var4 = Registry.getInboundReader(var2.getClass());
         if (var4 != null) {
            var3 = var4.read(var2, this.Wc);
         }
      } catch (Exception var8) {
         var8.printStackTrace();
      } finally {
         if (var3 != null) {
            super.channelRead(var1, var2);
         }
      }
    } catch (Throwable _st) { throw BukkitInjector._sneakyThrow(_st); } }

   public void write(ChannelHandlerContext var1, Object var2, ChannelPromise var3) { try {
      Object var4 = var2;

      try {
         PacketReader var5 = Registry.getOutboundReader(var2.getClass());
         if (var5 != null) {
            var4 = var5.read(var2, this.Wc);
         }
      } catch (Exception var9) {
         var9.printStackTrace();
      } finally {
         if (var4 != null) {
            super.write(var1, var2, var3);
         }
      }
    } catch (Throwable _st) { throw BukkitInjector._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
