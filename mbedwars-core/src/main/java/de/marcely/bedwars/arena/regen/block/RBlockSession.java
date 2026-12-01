package de.marcely.bedwars.arena.regen.block;

import lombok.Generated;
import de.marcely.bedwars.compat.Version;

public final class RBlockSession {
   public final Version version;
   public final int offsetX;
   public final int offsetZ;
   public final byte formatVersion;
   public int lastX;
   public int lastZ;

   public static RBlockSession of(Version var0, int var1, int var2, byte var3) {
      return new RBlockSession(var0, var1, var2, var3);
   }

   public static RBlockSession forCurrentVersion() {
      return new RBlockSession(Version.getInfo().getVersion(), 0, 0, (byte)0);
   }

   @Generated
   private RBlockSession(Version var1, int var2, int var3, byte var4) {
      this.version = var1;
      this.offsetX = var2;
      this.offsetZ = var3;
      this.formatVersion = var4;
   }
}
