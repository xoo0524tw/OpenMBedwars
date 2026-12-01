package de.marcely.bedwars.util.io;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;

public abstract class SerializeableObject {
   private volatile Object value;

   public SerializeableObject(@Nullable Object var1) {
      this.set(var1);
   }

   public void set(@Nullable Object var1) {
      Validate.isTrue(var1 == null || this.isSupported(var1), "Object not supported");
      this.value = var1;
   }

   @Nullable
   public Object get() {
      return this.value;
   }

   public boolean isPresent() {
      return this.value != null;
   }

   public abstract boolean isSupported(Object var1);

   public abstract byte[] serialize();

   public abstract void deserialize(byte[] var1);

   public static final class RawBytesObject extends SerializeableObject {
      private byte[] rawBytes;

      public RawBytesObject(@Nullable Object var1) {
         super(var1);
      }

      @Override
      public boolean isSupported(Object var1) {
         return false;
      }

      @Override
      public byte[] serialize() {
         return this.rawBytes == null ? new byte[0] : this.rawBytes;
      }

      @Override
      public void deserialize(byte[] var1) {
         this.rawBytes = var1;
      }
   }
}
