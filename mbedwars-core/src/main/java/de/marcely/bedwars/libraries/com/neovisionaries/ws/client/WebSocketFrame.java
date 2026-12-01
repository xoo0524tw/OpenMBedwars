package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class WebSocketFrame {
   private boolean mFin;
   private boolean mRsv1;
   private boolean mRsv2;
   private boolean mRsv3;
   private int mOpcode;
   private boolean mMask;
   private byte[] mPayload;

   public boolean getFin() {
      return this.mFin;
   }

   public WebSocketFrame setFin(boolean var1) {
      this.mFin = var1;
      return this;
   }

   public boolean getRsv1() {
      return this.mRsv1;
   }

   public WebSocketFrame setRsv1(boolean var1) {
      this.mRsv1 = var1;
      return this;
   }

   public boolean getRsv2() {
      return this.mRsv2;
   }

   public WebSocketFrame setRsv2(boolean var1) {
      this.mRsv2 = var1;
      return this;
   }

   public boolean getRsv3() {
      return this.mRsv3;
   }

   public WebSocketFrame setRsv3(boolean var1) {
      this.mRsv3 = var1;
      return this;
   }

   public int getOpcode() {
      return this.mOpcode;
   }

   public WebSocketFrame setOpcode(int var1) {
      this.mOpcode = var1;
      return this;
   }

   public boolean isContinuationFrame() {
      return this.mOpcode == 0;
   }

   public boolean isTextFrame() {
      return this.mOpcode == 1;
   }

   public boolean isBinaryFrame() {
      return this.mOpcode == 2;
   }

   public boolean isCloseFrame() {
      return this.mOpcode == 8;
   }

   public boolean isPingFrame() {
      return this.mOpcode == 9;
   }

   public boolean isPongFrame() {
      return this.mOpcode == 10;
   }

   public boolean isDataFrame() {
      return 1 <= this.mOpcode && this.mOpcode <= 7;
   }

   public boolean isControlFrame() {
      return 8 <= this.mOpcode && this.mOpcode <= 15;
   }

   boolean getMask() {
      return this.mMask;
   }

   WebSocketFrame setMask(boolean var1) {
      this.mMask = var1;
      return this;
   }

   public boolean hasPayload() {
      return this.mPayload != null;
   }

   public int getPayloadLength() {
      return this.mPayload == null ? 0 : this.mPayload.length;
   }

   public byte[] getPayload() {
      return this.mPayload;
   }

   public String getPayloadText() {
      return this.mPayload == null ? null : Misc.toStringUTF8(this.mPayload);
   }

   public WebSocketFrame setPayload(byte[] var1) {
      if (var1 != null && var1.length == 0) {
         var1 = null;
      }

      this.mPayload = var1;
      return this;
   }

   public WebSocketFrame setPayload(String var1) {
      return var1 != null && var1.length() != 0 ? this.setPayload(Misc.getBytesUTF8(var1)) : this.setPayload((byte[])null);
   }

   public WebSocketFrame setCloseFramePayload(int var1, String var2) {
      byte[] var3 = new byte[]{(byte)(var1 >> 8 & 0xFF), (byte)(var1 & 0xFF)};
      if (var2 != null && var2.length() != 0) {
         byte[] var4 = Misc.getBytesUTF8(var2);
         byte[] var5 = new byte[2 + var4.length];
         System.arraycopy(var3, 0, var5, 0, 2);
         System.arraycopy(var4, 0, var5, 2, var4.length);
         return this.setPayload(var5);
      } else {
         return this.setPayload(var3);
      }
   }

   public int getCloseCode() {
      return this.mPayload != null && this.mPayload.length >= 2 ? (this.mPayload[0] & 0xFF) << 8 | this.mPayload[1] & 0xFF : 1005;
   }

   public String getCloseReason() {
      return this.mPayload != null && this.mPayload.length >= 3 ? Misc.toStringUTF8(this.mPayload, 2, this.mPayload.length - 2) : null;
   }

   @Override
   public String toString() {
      StringBuilder var1 = new StringBuilder()
         .append("WebSocketFrame(FIN=")
         .append(this.mFin ? "1" : "0")
         .append(",RSV1=")
         .append(this.mRsv1 ? "1" : "0")
         .append(",RSV2=")
         .append(this.mRsv2 ? "1" : "0")
         .append(",RSV3=")
         .append(this.mRsv3 ? "1" : "0")
         .append(",Opcode=")
         .append(Misc.toOpcodeName(this.mOpcode))
         .append(",Length=")
         .append(this.getPayloadLength());
      switch (this.mOpcode) {
         case 1:
            this.appendPayloadText(var1);
            break;
         case 2:
            this.appendPayloadBinary(var1);
            break;
         case 8:
            this.appendPayloadClose(var1);
      }

      return var1.append(")").toString();
   }

   private boolean appendPayloadCommon(StringBuilder var1) {
      var1.append(",Payload=");
      if (this.mPayload == null) {
         var1.append("null");
         return true;
      } else if (this.mRsv1) {
         var1.append("compressed");
         return true;
      } else {
         return false;
      }
   }

   private void appendPayloadText(StringBuilder var1) {
      if (!this.appendPayloadCommon(var1)) {
         var1.append("\"");
         var1.append(this.getPayloadText());
         var1.append("\"");
      }
   }

   private void appendPayloadClose(StringBuilder var1) {
      var1.append(",CloseCode=").append(this.getCloseCode()).append(",Reason=");
      String var2 = this.getCloseReason();
      if (var2 == null) {
         var1.append("null");
      } else {
         var1.append("\"").append(var2).append("\"");
      }
   }

   private void appendPayloadBinary(StringBuilder var1) {
      if (!this.appendPayloadCommon(var1)) {
         for (int var2 = 0; var2 < this.mPayload.length; var2++) {
            var1.append(String.format("%02X ", 255 & this.mPayload[var2]));
         }

         if (this.mPayload.length != 0) {
            var1.setLength(var1.length() - 1);
         }
      }
   }

   public static WebSocketFrame createContinuationFrame() {
      return new WebSocketFrame().setOpcode(0);
   }

   public static WebSocketFrame createContinuationFrame(byte[] var0) {
      return createContinuationFrame().setPayload(var0);
   }

   public static WebSocketFrame createContinuationFrame(String var0) {
      return createContinuationFrame().setPayload(var0);
   }

   public static WebSocketFrame createTextFrame(String var0) {
      return new WebSocketFrame().setFin(true).setOpcode(1).setPayload(var0);
   }

   public static WebSocketFrame createBinaryFrame(byte[] var0) {
      return new WebSocketFrame().setFin(true).setOpcode(2).setPayload(var0);
   }

   public static WebSocketFrame createCloseFrame() {
      return new WebSocketFrame().setFin(true).setOpcode(8);
   }

   public static WebSocketFrame createCloseFrame(int var0) {
      return createCloseFrame().setCloseFramePayload(var0, null);
   }

   public static WebSocketFrame createCloseFrame(int var0, String var1) {
      return createCloseFrame().setCloseFramePayload(var0, var1);
   }

   public static WebSocketFrame createPingFrame() {
      return new WebSocketFrame().setFin(true).setOpcode(9);
   }

   public static WebSocketFrame createPingFrame(byte[] var0) {
      return createPingFrame().setPayload(var0);
   }

   public static WebSocketFrame createPingFrame(String var0) {
      return createPingFrame().setPayload(var0);
   }

   public static WebSocketFrame createPongFrame() {
      return new WebSocketFrame().setFin(true).setOpcode(10);
   }

   public static WebSocketFrame createPongFrame(byte[] var0) {
      return createPongFrame().setPayload(var0);
   }

   public static WebSocketFrame createPongFrame(String var0) {
      return createPongFrame().setPayload(var0);
   }

   static byte[] mask(byte[] var0, byte[] var1) {
      if (var0 != null && var0.length >= 4 && var1 != null) {
         for (int var2 = 0; var2 < var1.length; var2++) {
            var1[var2] ^= var0[var2 % 4];
         }

         return var1;
      } else {
         return var1;
      }
   }

   static WebSocketFrame compressFrame(WebSocketFrame var0, PerMessageCompressionExtension var1) {
      if (var1 == null) {
         return var0;
      }

      if (!var0.isTextFrame() && !var0.isBinaryFrame()) {
         return var0;
      }

      if (!var0.getFin()) {
         return var0;
      }

      if (var0.getRsv1()) {
         return var0;
      }

      byte[] var2 = var0.getPayload();
      if (var2 != null && var2.length != 0) {
         byte[] var3 = compress(var2, var1);
         if (var2.length <= var3.length) {
            return var0;
         }

         var0.setPayload(var3);
         var0.setRsv1(true);
         return var0;
      } else {
         return var0;
      }
   }

   private static byte[] compress(byte[] var0, PerMessageCompressionExtension var1) {
      try { if (false) throw (WebSocketException)null;
         return var1.compress(var0);
      } catch (WebSocketException var3) {
         return var0;
      }
   }

   static List<WebSocketFrame> splitIfNecessary(WebSocketFrame var0, int var1, PerMessageCompressionExtension var2) {
      if (var1 == 0) {
         return null;
      }

      if (var0.getPayloadLength() <= var1) {
         return null;
      }

      if (!var0.isBinaryFrame() && !var0.isTextFrame()) {
         if (!var0.isContinuationFrame()) {
            return null;
         }
      } else {
         var0 = compressFrame(var0, var2);
         if (var0.getPayloadLength() <= var1) {
            return null;
         }
      }

      return split(var0, var1);
   }

   private static List<WebSocketFrame> split(WebSocketFrame var0, int var1) {
      byte[] var2 = var0.getPayload();
      boolean var3 = var0.getFin();
      ArrayList var4 = new ArrayList();
      byte[] var5 = Arrays.copyOf(var2, var1);
      var0.setFin(false).setPayload(var5);
      var4.add(var0);

      for (int var6 = var1; var6 < var2.length; var6 += var1) {
         int var7 = Math.min(var6 + var1, var2.length);
         var5 = Arrays.copyOfRange(var2, var6, var7);
         WebSocketFrame var8 = createContinuationFrame(var5);
         var4.add(var8);
      }

      if (var3) {
         ((WebSocketFrame)var4.get(var4.size() - 1)).setFin(true);
      }

      return var4;
   }
}
