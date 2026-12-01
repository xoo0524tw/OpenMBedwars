package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

class SocketFactorySettings {
   private SocketFactory mSocketFactory;
   private SSLSocketFactory mSSLSocketFactory;
   private SSLContext mSSLContext;

   public SocketFactorySettings() {
   }

   public SocketFactorySettings(SocketFactorySettings var1) {
      this.mSocketFactory = var1.mSocketFactory;
      this.mSSLSocketFactory = var1.mSSLSocketFactory;
      this.mSSLContext = var1.mSSLContext;
   }

   public SocketFactory getSocketFactory() {
      return this.mSocketFactory;
   }

   public void setSocketFactory(SocketFactory var1) {
      this.mSocketFactory = var1;
   }

   public SSLSocketFactory getSSLSocketFactory() {
      return this.mSSLSocketFactory;
   }

   public void setSSLSocketFactory(SSLSocketFactory var1) {
      this.mSSLSocketFactory = var1;
   }

   public SSLContext getSSLContext() {
      return this.mSSLContext;
   }

   public void setSSLContext(SSLContext var1) {
      this.mSSLContext = var1;
   }

   public SocketFactory selectSocketFactory(boolean var1) {
      if (var1) {
         if (this.mSSLContext != null) {
            return this.mSSLContext.getSocketFactory();
         } else {
            return this.mSSLSocketFactory != null ? this.mSSLSocketFactory : SSLSocketFactory.getDefault();
         }
      } else {
         return this.mSocketFactory != null ? this.mSocketFactory : SocketFactory.getDefault();
      }
   }
}
