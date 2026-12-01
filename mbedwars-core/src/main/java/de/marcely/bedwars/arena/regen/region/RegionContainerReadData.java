package de.marcely.bedwars.arena.regen.region;

import java.util.List;
import lombok.Generated;
import de.marcely.bedwars.arena.regen.block.RBlockFetchedMemory;
import de.marcely.bedwars.arena.regen.block.RBlockFetcher;
import de.marcely.bedwars.arena.regen.block.REntity;

public final class RegionContainerReadData implements AutoCloseable {
   private final RegionContainerReadResult result;
   private final String minecraftVersion;
   private final byte formatVersion;
   private final List<REntity> entities;
   private final Runnable closeAction;
   private RBlockFetcher fetcher;
   private RBlockFetchedMemory fetchedMemory;

   @Override
   public void close() {
      if (this.closeAction != null) {
         this.closeAction.run();
      }
   }

   public void initFetchedMemory() {
      this.fetchedMemory = new RBlockFetchedMemory(this.fetcher);
   }

   public static RegionContainerReadData ofSuccess(String var0, byte var1, List<REntity> var2, RBlockFetcher var3, Runnable var4) {
      RegionContainerReadData var5 = new RegionContainerReadData(RegionContainerReadResult.SUCCESS, var0, var1, var2, var4);
      var5.fetcher = var3;
      return var5;
   }

   public static RegionContainerReadData ofUnsupportedVersion(String var0) {
      return new RegionContainerReadData(RegionContainerReadResult.ERROR_MINECRAFT_VERSION_UNSUPPORTED, var0, (byte)0, null, null);
   }

   public static RegionContainerReadData ofError(RegionContainerReadResult var0) {
      return new RegionContainerReadData(var0, null, (byte)0, null, null);
   }

   @Generated
   public RegionContainerReadData(RegionContainerReadResult var1, String var2, byte var3, List<REntity> var4, Runnable var5) {
      this.result = var1;
      this.minecraftVersion = var2;
      this.formatVersion = var3;
      this.entities = var4;
      this.closeAction = var5;
   }

   @Generated
   public RegionContainerReadResult getResult() {
      return this.result;
   }

   @Generated
   public String getMinecraftVersion() {
      return this.minecraftVersion;
   }

   @Generated
   public byte getFormatVersion() {
      return this.formatVersion;
   }

   @Generated
   public List<REntity> getEntities() {
      return this.entities;
   }

   @Generated
   public Runnable getCloseAction() {
      return this.closeAction;
   }

   @Generated
   public RBlockFetcher getFetcher() {
      return this.fetcher;
   }

   @Generated
   public RBlockFetchedMemory getFetchedMemory() {
      return this.fetchedMemory;
   }

   @Generated
   public void setFetcher(RBlockFetcher var1) {
      this.fetcher = var1;
   }
}
