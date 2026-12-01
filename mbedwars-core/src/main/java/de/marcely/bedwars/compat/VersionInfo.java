package de.marcely.bedwars.compat;

import lombok.Generated;
import de.marcely.bedwars.nms.NMSEntityHandler;
import de.marcely.bedwars.nms.PaperHandler;
import de.marcely.bedwars.nms.VersionHandler;
import de.marcely.bedwars.nms.paper.HardForkPaperHandler;

public final class VersionInfo {
   private final Version version;
   private final int patchVersion;
   private final boolean paper;
   private final VersionHandler handler;
   private final NMSEntityHandler entityHandler;
   private final PaperHandler paperHandler;

   public int getMajorVersion() {
      return this.version.getVersion();
   }

   public int getRevision() {
      return this.version.getRevision();
   }

   public boolean isAtLeast(Version var1) {
      return this.version.ordinal() >= var1.ordinal();
   }

   public boolean isNewerThan(Version var1) {
      return this.version.ordinal() > var1.ordinal();
   }

   public boolean isOlderThan(Version var1) {
      return this.version.ordinal() < var1.ordinal();
   }

   public boolean isAtMost(Version var1) {
      return this.version.ordinal() <= var1.ordinal();
   }

   public VersionInfo initializeHandlers() {
      if (this.handler != null) {
         return this;
      }

      VersionHandler var1;
      NMSEntityHandler var2;
      try {
         var1 = (VersionHandler)this.version.getHandlerClass().getConstructor(int.class).newInstance(this.patchVersion);
         var2 = (NMSEntityHandler)this.version.getEntityHandlerClass().getConstructor().newInstance();
      } catch (Throwable var4) {
         throw sneakyThrow(var4);
      }

      Object var3 = null;
      if (this.paper) {
         var3 = this.isAtLeast(Version.R3_21) ? new HardForkPaperHandler() : new SoftForkPaperHandler(this.getMajorVersion(), this.patchVersion);
      }

      return new VersionInfo(this.version, this.patchVersion, this.paper, var1, var2, (PaperHandler)var3);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneakyThrow(Throwable var0) throws E {
      throw (E)var0;
   }

   public static VersionInfo create(Version var0, int var1, boolean var2) {
      return new VersionInfo(var0, var1, var2, null, null, null);
   }

   @Generated
   private VersionInfo(Version var1, int var2, boolean var3, VersionHandler var4, NMSEntityHandler var5, PaperHandler var6) {
      this.version = var1;
      this.patchVersion = var2;
      this.paper = var3;
      this.handler = var4;
      this.entityHandler = var5;
      this.paperHandler = var6;
   }

   @Generated
   public Version getVersion() {
      return this.version;
   }

   @Generated
   public int getPatchVersion() {
      return this.patchVersion;
   }

   @Generated
   public boolean isPaper() {
      return this.paper;
   }

   @Generated
   public VersionHandler getHandler() {
      return this.handler;
   }

   @Generated
   public NMSEntityHandler getEntityHandler() {
      return this.entityHandler;
   }

   @Generated
   public PaperHandler getPaperHandler() {
      return this.paperHandler;
   }
}
