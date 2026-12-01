package de.marcely.bedwars.api.impl.world;

import de.marcely.bedwars.api.world.WorldStorage;
import de.marcely.bedwars.api.world.block.BlockType;
import de.marcely.bedwars.api.world.block.SpecialBlock;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import java.util.List;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.block.Block;
import org.bukkit.metadata.MetadataStoreBase;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.api.impl.ImplPersistentStorage;
import de.marcely.bedwars.compat.BukkitUtil;

public abstract class ImplSpecialBlock implements SpecialBlock {
   private final ImplWorldStorage worldStorage;
   private final int x;
   private final int z;
   private final short y;
   private final MetadataStoreBase<SpecialBlock> metadataStore;
   private final ImplPersistentStorage persistentStorage;

   public ImplSpecialBlock(ImplWorldStorage var1, int var2, short var3, int var4) {
      this.worldStorage = var1;
      this.x = var2;
      this.y = var3;
      this.z = var4;
      this.metadataStore = new MetadataStoreBase<SpecialBlock>() {
         protected String disambiguateKey(SpecialBlock var1, String var2x) {
            return var2x;
         }

         @Override
         protected String disambiguate(SpecialBlock var1, String var2x) {
            return this.disambiguateKey(var1, var2x);
         }
      };
      this.persistentStorage = new ImplPersistentStorage(() -> this.worldStorage.getPersistenceHandler().saveAsync());
   }

   public abstract void deserializeData(JsonObject var1);

   public abstract void serializeData(JsonObject var1);

   public WorldStorage getWorld() {
      return this.worldStorage;
   }

   public Block asBukkit() {
      return this.worldStorage.asBukkit().getBlockAt(this.x, this.y, this.z);
   }

   public void asBukkitAsync(Consumer<Block> var1) {
      BukkitUtil.getBlockAsync(this.worldStorage.asBukkit(), this.x, this.y, this.z, var1);
   }

   public int getX() {
      return this.x;
   }

   public short getY() {
      return this.y;
   }

   public int getZ() {
      return this.z;
   }

   public boolean exists() {
      ImplSpecialBlock var1 = this.worldStorage.getBlockImpl(this.x, this.y, this.z);
      return var1 == this;
   }

   public boolean remove() {
      return this.worldStorage.removeBlock(this);
   }

   public List<MetadataValue> getMetadata(String var1) {
      return this.metadataStore.getMetadata(this, var1);
   }

   public boolean hasMetadata(String var1) {
      return this.metadataStore.hasMetadata(this, var1);
   }

   public void removeMetadata(String var1, Plugin var2) {
      this.metadataStore.removeMetadata(this, var1, var2);
   }

   public void setMetadata(String var1, MetadataValue var2) {
      this.metadataStore.setMetadata(this, var1, var2);
   }

   public static ImplSpecialBlock createBlock(BlockType var0, ImplWorldStorage var1, int var2, short var3, int var4) {
      switch (var0) {
         case RANKING_SIGN:
            return new ImplRankingSignBlock(var1, var2, var3, var4);
         case RANKING_SKULL:
            return new ImplRankingSkullBlock(var1, var2, var3, var4);
         case JOIN_ARENA_SIGN:
            return new ImplJoinArenaSignBlock(var1, var2, var3, var4);
         case CUSTOM:
            return new ImplCustomBlock(var1, var2, var3, var4);
         default:
            throw new SecurityException("Must add " + var0);
      }
   }

   @Generated
   public ImplPersistentStorage getPersistentStorageImpl() {
      return this.persistentStorage;
   }

   @Override
   public de.marcely.bedwars.tools.PersistentStorage getPersistentStorage() {
      return this.getPersistentStorageImpl();
   }
}
