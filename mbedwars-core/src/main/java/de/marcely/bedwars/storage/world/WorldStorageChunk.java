package de.marcely.bedwars.storage.world;

import com.google.common.collect.Sets;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import de.marcely.bedwars.api.impl.world.ImplSpecialBlock;
import de.marcely.bedwars.hologram.packet.PacketHologram;

public final class WorldStorageChunk {
   private final Map<Long, ImplSpecialBlock> blocks = new ConcurrentHashMap<>();
   private final Set<PacketHologram> holograms = Sets.newConcurrentHashSet();

   public int getBlocksAmount() {
      return this.blocks.size();
   }

   public int getHologramsAmount() {
      return this.holograms.size();
   }

   public Collection<ImplSpecialBlock> getBlocks() {
      return this.blocks.values();
   }

   public Collection<PacketHologram> getHolograms() {
      return this.holograms;
   }

   public boolean addBlock(ImplSpecialBlock var1) {
      return this.blocks.putIfAbsent(packCoords(var1.getX(), var1.getY(), var1.getZ()), var1) == null;
   }

   @Nullable
   public ImplSpecialBlock getBlock(int var1, int var2, int var3) {
      return this.blocks.get(packCoords(var1, var2, var3));
   }

   public boolean removeBlock(ImplSpecialBlock var1) {
      AtomicBoolean var2 = new AtomicBoolean(false);
      this.blocks.computeIfPresent(packCoords(var1.getX(), var1.getY(), var1.getZ()), (var2x, var3) -> {
         if (var3 == var1) {
            var2.set(true);
            return null;
         } else {
            return (ImplSpecialBlock)var3;
         }
      });
      return var2.get();
   }

   public boolean addHologram(PacketHologram var1) {
      return this.holograms.add(var1);
   }

   public boolean removeHologram(PacketHologram var1) {
      return this.holograms.remove(var1);
   }

   public boolean hasHologram(PacketHologram var1) {
      return this.holograms.contains(var1);
   }

   public boolean isEmpty() {
      return this.blocks.isEmpty() && this.holograms.isEmpty();
   }

   private static long packCoords(int var0, int var1, int var2) {
      return (var0 & 67108863L) << 38 | (var2 & 67108863L) << 12 | var1 & 4095L;
   }
}
