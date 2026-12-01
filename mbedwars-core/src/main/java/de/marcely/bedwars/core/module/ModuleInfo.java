package de.marcely.bedwars.core.module;

import de.marcely.bedwars.util.io.ExpandedDataInputStream;

public final class ModuleInfo {
   public short id;
   public String name;
   public int version;
   public long checksum;

   public void readFrom(ExpandedDataInputStream var1) { try {
      this.id = var1.readShort();
      this.name = var1.readString();
      this.version = var1.readUnsignedShort();
      this.checksum = var1.readLong();
    } catch (Throwable _st) { throw ModuleInfo._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
