package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.net.SocketFactory;

public class SocketInitiator {
   private final SocketFactory mSocketFactory;
   private final Address mAddress;
   private final int mConnectTimeout;
   private final String[] mServerNames;
   private final DualStackMode mMode;
   private final int mFallbackDelay;

   public SocketInitiator(SocketFactory var1, Address var2, int var3, String[] var4, DualStackMode var5, int var6) {
      this.mSocketFactory = var1;
      this.mAddress = var2;
      this.mConnectTimeout = var3;
      this.mServerNames = var4;
      this.mMode = var5;
      this.mFallbackDelay = var6;
   }

   public Socket establish(InetAddress[] var1) {
      SocketInitiator.SocketFuture var2 = new SocketInitiator.SocketFuture();
      ArrayList var3 = new ArrayList(var1.length);
      int var4 = 0;
      SocketInitiator.Signal var5 = null;

      for (InetAddress var9 : var1) {
         if ((this.mMode != DualStackMode.IPV4_ONLY || var9 instanceof Inet4Address) && (this.mMode != DualStackMode.IPV6_ONLY || var9 instanceof Inet6Address)
            )
          {
            var4 += this.mFallbackDelay;
            SocketInitiator.Signal var10 = new SocketInitiator.Signal(var4);
            InetSocketAddress var11 = new InetSocketAddress(var9, this.mAddress.getPort());
            SocketInitiator.SocketRacer var12 = new SocketInitiator.SocketRacer(
               var2, this.mSocketFactory, var11, this.mServerNames, this.mConnectTimeout, var5, var10
            );
            var3.add(var12);
            var5 = var10;
         }
      }

      return var2.await(var3);
   }

   class Signal {
      private final CountDownLatch mLatch = new CountDownLatch(1);
      private final int mMaxDelay;

      Signal(int var2) {
         this.mMaxDelay = var2;
      }

      boolean isDone() {
         return this.mLatch.getCount() == 0L;
      }

      void await() { try {
         this.mLatch.await(this.mMaxDelay, TimeUnit.MILLISECONDS);
       } catch (Throwable _st) { throw SocketInitiator._sneakyThrow(_st); } }

      void done() {
         this.mLatch.countDown();
      }
   }

   class SocketFuture {
      private CountDownLatch mLatch;
      private List<SocketInitiator.SocketRacer> mRacers;
      private Socket mSocket;
      private Exception mException;

      private SocketFuture() {
      }

      synchronized boolean hasSocket() {
         return this.mSocket != null;
      }

      synchronized void setSocket(SocketInitiator.SocketRacer var1, Socket var2) {
         if (this.mLatch != null && this.mRacers != null) {
            if (this.mSocket == null) {
               this.mSocket = var2;

               for (SocketInitiator.SocketRacer var4 : this.mRacers) {
                  if (var4 != var1) {
                     var4.abort(new InterruptedException());
                     var4.interrupt();
                  }
               }
            } else {
               try {
                  var2.close();
               } catch (IOException var5) {
               }
            }

            this.mLatch.countDown();
         } else {
            throw new IllegalStateException("Cannot set socket before awaiting!");
         }
      }

      synchronized void setException(Exception var1) {
         if (this.mLatch != null && this.mRacers != null) {
            if (this.mException == null) {
               this.mException = var1;
            }

            this.mLatch.countDown();
         } else {
            throw new IllegalStateException("Cannot set exception before awaiting!");
         }
      }

      Socket await(List<SocketInitiator.SocketRacer> var1) { try {
         this.mRacers = var1;
         this.mLatch = new CountDownLatch(this.mRacers.size());

         for (SocketInitiator.SocketRacer var3 : this.mRacers) {
            var3.start();
         }

         this.mLatch.await();
         if (this.mSocket != null) {
            return this.mSocket;
         } else if (this.mException != null) {
            throw this.mException;
         } else {
            throw new WebSocketException(WebSocketError.SOCKET_CONNECT_ERROR, "No viable interface to connect");
         }
       } catch (Throwable _st) { throw SocketInitiator._sneakyThrow(_st); } }
   }

   class SocketRacer extends Thread {
      private final SocketInitiator.SocketFuture mFuture;
      private final SocketFactory mSocketFactory;
      private final SocketAddress mSocketAddress;
      private String[] mServerNames;
      private final int mConnectTimeout;
      private final SocketInitiator.Signal mStartSignal;
      private final SocketInitiator.Signal mDoneSignal;

      SocketRacer(
         SocketInitiator.SocketFuture var2,
         SocketFactory var3,
         SocketAddress var4,
         String[] var5,
         int var6,
         SocketInitiator.Signal var7,
         SocketInitiator.Signal var8
      ) {
         this.mFuture = var2;
         this.mSocketFactory = var3;
         this.mSocketAddress = var4;
         this.mServerNames = var5;
         this.mConnectTimeout = var6;
         this.mStartSignal = var7;
         this.mDoneSignal = var8;
      }

      @Override
      public void run() {
         Socket var1 = null;

         try {
            if (this.mStartSignal != null) {
               this.mStartSignal.await();
            }

            if (this.mFuture.hasSocket()) {
               return;
            }

            var1 = this.mSocketFactory.createSocket();
            SNIHelper.setServerNames(var1, this.mServerNames);
            var1.connect(this.mSocketAddress, this.mConnectTimeout);
            this.complete(var1);
         } catch (Exception var5) {
            this.abort(var5);
            if (var1 != null) {
               try {
                  var1.close();
               } catch (IOException var4) {
               }
            }
         }
      }

      private void complete(Socket var1) {
         synchronized (this.mFuture) {
            if (!this.mDoneSignal.isDone()) {
               this.mFuture.setSocket(this, var1);
               this.mDoneSignal.done();
            }
         }
      }

      void abort(Exception var1) {
         synchronized (this.mFuture) {
            if (!this.mDoneSignal.isDone()) {
               this.mFuture.setException(var1);
               this.mDoneSignal.done();
            }
         }
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
