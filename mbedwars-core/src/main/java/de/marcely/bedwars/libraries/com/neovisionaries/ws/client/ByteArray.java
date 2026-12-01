package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.nio.Buffer;
import java.nio.ByteBuffer;

class ByteArray {
   private static final int ADDITIONAL_BUFFER_SIZE = 1024;
   private ByteBuffer mBuffer;
   private int mLength;

   public ByteArray(int var1) {
      this.mBuffer = ByteBuffer.allocate(var1);
      this.mLength = 0;
   }

   public ByteArray(byte[] var1) {
      this.mBuffer = ByteBuffer.wrap(var1);
      this.mLength = var1.length;
   }

   public int length() {
      return this.mLength;
   }

   public byte get(int var1) {
      if (var1 >= 0 && this.mLength > var1) {
         return this.mBuffer.get(var1);
      } else {
         throw new IndexOutOfBoundsException(String.format("Bad index: index=%d, length=%d", var1, this.mLength));
      }
   }

   private void expandBuffer(int var1) {
      ByteBuffer var2 = ByteBuffer.allocate(var1);
      int var3 = this.mBuffer.position();
      ((Buffer)this.mBuffer).position(0);
      var2.put(this.mBuffer);
      ((Buffer)var2).position(var3);
      this.mBuffer = var2;
   }

   public void put(int var1) {
      if (this.mBuffer.capacity() < this.mLength + 1) {
         this.expandBuffer(this.mLength + 1024);
      }

      this.mBuffer.put((byte)var1);
      this.mLength++;
   }

   public void put(byte[] var1) {
      if (this.mBuffer.capacity() < this.mLength + var1.length) {
         this.expandBuffer(this.mLength + var1.length + 1024);
      }

      this.mBuffer.put(var1);
      this.mLength += var1.length;
   }

   public void put(byte[] var1, int var2, int var3) {
      if (this.mBuffer.capacity() < this.mLength + var3) {
         this.expandBuffer(this.mLength + var3 + 1024);
      }

      this.mBuffer.put(var1, var2, var3);
      this.mLength += var3;
   }

   public void put(ByteArray var1, int var2, int var3) {
      this.put(var1.mBuffer.array(), var2, var3);
   }

   public byte[] toBytes() {
      return this.toBytes(0);
   }

   public byte[] toBytes(int var1) {
      return this.toBytes(var1, this.length());
   }

   public byte[] toBytes(int var1, int var2) {
      int var3 = var2 - var1;
      if (var3 >= 0 && var1 >= 0 && this.mLength >= var2) {
         byte[] var4 = new byte[var3];
         if (var3 != 0) {
            System.arraycopy(this.mBuffer.array(), var1, var4, 0, var3);
         }

         return var4;
      } else {
         throw new IllegalArgumentException(String.format("Bad range: beginIndex=%d, endIndex=%d, length=%d", var1, var2, this.mLength));
      }
   }

   public void clear() {
      ((Buffer)this.mBuffer).clear();
      ((Buffer)this.mBuffer).position(0);
      this.mLength = 0;
   }

   public void shrink(int var1) {
      if (this.mBuffer.capacity() > var1) {
         int var2 = this.mLength;
         int var3 = this.mLength - var1;
         byte[] var4 = this.toBytes(var3, var2);
         this.mBuffer = ByteBuffer.wrap(var4);
         ((Buffer)this.mBuffer).position(var4.length);
         this.mLength = var4.length;
      }
   }

   public boolean getBit(int var1) {
      int var2 = var1 / 8;
      int var3 = var1 % 8;
      byte var4 = this.get(var2);
      return (var4 & 1 << var3) != 0;
   }

   public int getBits(int var1, int var2) {
      byte var3 = 0;
      byte var4 = 1;

      for (int var5 = 0; var5 < var2; var4 *= 2) {
         if (this.getBit(var1 + var5)) {
            var3 += var4;
         }

         var5++;
      }

      return var3;
   }

   public int getHuffmanBits(int var1, int var2) {
      byte var3 = 0;
      byte var4 = 1;

      for (int var5 = var2 - 1; 0 <= var5; var4 *= 2) {
         if (this.getBit(var1 + var5)) {
            var3 += var4;
         }

         var5--;
      }

      return var3;
   }

   public boolean readBit(int[] var1) {
      boolean var2 = this.getBit(var1[0]);
      var1[0]++;
      return var2;
   }

   public int readBits(int[] var1, int var2) {
      int var3 = this.getBits(var1[0], var2);
      var1[0] += var2;
      return var3;
   }

   public void setBit(int var1, boolean var2) {
      int var3 = var1 / 8;
      int var4 = var1 % 8;
      int var5 = this.get(var3);
      if (var2) {
         var5 |= 1 << var4;
      } else {
         var5 &= ~(1 << var4);
      }

      this.mBuffer.put(var3, (byte)var5);
   }

   public void clearBit(int var1) {
      this.setBit(var1, false);
   }
}
