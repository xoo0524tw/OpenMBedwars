package de.marcely.bedwars.hologram.packet;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.CryptoUtil;
import de.marcely.bedwars.util.MathUtil;

public final class PacketHologramsContainer {
   private final Map<World, PacketHologramsContainer.WorldEntry> worlds = new IdentityHashMap<>();
   private final Queue<Runnable> taskQueue = new ConcurrentLinkedQueue<>();
   private volatile boolean isRunning = false;
   private Thread workerThread;

   public void addHologram(PacketHologramSkin<?> var1) {
      this.enqueue(() -> {
         Location var2 = var1.getLocation();
         long var3 = CryptoUtil.packInts(var2.getBlockX() >> 4, var2.getBlockZ() >> 4);
         PacketHologramsContainer.WorldEntry var5 = this.worlds.computeIfAbsent(var2.getWorld(), var0 -> new PacketHologramsContainer.WorldEntry());
         PacketHologramsContainer.ChunkEntry var6 = var5.chunks.computeIfAbsent(var3, var1xx -> new PacketHologramsContainer.ChunkEntry());
         var1.getHologramImpl().setChunkEntry(var6);
         if (!var6.holograms.contains(var1)) {
            var6.holograms.add(var1);

            for (Player var8 : var6.seeingPlayers) {
               this.spawnForPlayer(var8, var1);
            }
         }
      });
   }

   public void removeHologram(PacketHologramSkin<?> var1) {
      this.enqueue(() -> {
         Location var2 = var1.getLocation();
         PacketHologramsContainer.WorldEntry var3 = this.worlds.get(var2.getWorld());
         var1.getHologramImpl().setChunkEntry((PacketHologramsContainer.ChunkEntry)null);
         if (var3 != null) {
            long var4 = var3.chunkKey(var2.getBlockX() >> 4, var2.getBlockZ() >> 4);
            PacketHologramsContainer.ChunkEntry var6 = var3.chunks.get(var4);
            if (var6 != null) {
               var6.holograms.remove(var1);

               for (Player var8 : var6.seeingPlayers) {
                  this.despawnForPlayer(var8, var1);
               }
            }
         }
      });
   }

   public void despawnAll() {
      this.enqueue(() -> {
         for (PacketHologramsContainer.WorldEntry var2 : this.worlds.values()) {
            var2.despawnAll();
         }
      });
   }

   public void unloadWorld(World var1) {
      if (this.worlds.containsKey(var1)) {
         this.enqueue(() -> {
            PacketHologramsContainer.WorldEntry var2 = this.worlds.remove(var1);
            if (var2 != null) {
               var2.despawnAll();
            }
         });
      }
   }

   public void onPlayerQuit(Player var1) {
      this.enqueue(() -> {
         if (var1.isOnline()) {
            World var2 = var1.getWorld();
            PacketHologramsContainer.WorldEntry var3 = this.worlds.get(var2);
            if (var3 != null) {
               for (PacketHologramsContainer.ChunkEntry var5 : var3.chunks.values()) {
                  if (var5.seeingPlayers.remove(var1)) {
                     for (PacketHologramSkin var7 : var5.holograms) {
                        var7.despawnFor(var1);
                     }
                  }
               }

               this.clearPlayerStates(var1);
            }
         }
      });
   }

   public void onPlayerUnloadChunk(Player var1, int var2, int var3) {
      PacketHologramsContainer.WorldEntry var4 = this.worlds.get(var1.getWorld());
      if (var4 != null && var4.getChunk(var2, var3) != null) {
         this.enqueue(() -> {
            if (var1.isOnline()) {
               PacketHologramsContainer.WorldEntry var4x = this.worlds.get(var1.getWorld());
               if (var4x != null) {
                  PacketHologramsContainer.ChunkEntry var5 = var4x.getChunk(var2, var3);
                  if (var5 != null) {
                     if (var5.seeingPlayers.remove(var1)) {
                        for (PacketHologramSkin var7 : var5.holograms) {
                           this.despawnForPlayer(var1, var7);
                        }
                     }
                  }
               }
            }
         });
      }
   }

   public void updateHologramChunk(PacketHologramSkin<?> var1) {
      this.enqueue(() -> {
         if (var1.getHologramImpl().exists()) {
            Location var2 = var1.getLocation();
            PacketHologramsContainer.WorldEntry var3 = this.worlds.get(var2.getWorld());
            PacketHologramsContainer.ChunkEntry var4 = var1.getHologramImpl().getChunkEntry();
            long var5 = var3.chunkKey(var2.getBlockX() >> 4, var2.getBlockZ() >> 4);
            PacketHologramsContainer.ChunkEntry var7 = var3.chunks.get(var5);
            if (var7 == null) {
               var3.chunks.put(var5, var7 = new PacketHologramsContainer.ChunkEntry());
            } else if (var7 == var4) {
               return;
            }

            var1.getHologramImpl().setChunkEntry(var7);
            var7.holograms.add(var1);
            var4.holograms.remove(var1);
         }
      });
   }

   public void runOrEnqueue(Runnable var1) {
      if (this.workerThread != null && this.workerThread.equals(Thread.currentThread())) {
         try {
            var1.run();
         } catch (Throwable var3) {
            var3.printStackTrace();
         }
      } else {
         this.enqueue(var1);
      }
   }

   @Nullable
   public PacketHologramSkin<?> getByEntityId(World var1, int var2) {
      PacketHologramsContainer.WorldEntry var3 = this.worlds.get(var1);
      if (var3 == null) {
         return null;
      }

      for (PacketHologramsContainer.ChunkEntry var5 : var3.chunks.values()) {
         for (PacketHologramSkin var7 : var5.holograms) {
            if (var7.getEntityId() == var2) {
               return var7;
            }
         }
      }

      return null;
   }

   public Collection<PacketHologramSkin<?>> getHologramsInChunk(World var1, int var2, int var3) {
      PacketHologramsContainer.WorldEntry var4 = this.worlds.get(var1);
      if (var4 == null) {
         return Collections.emptyList();
      }

      PacketHologramsContainer.ChunkEntry var5 = var4.getChunk(var2, var3);
      return var5 == null ? Collections.emptyList() : Collections.unmodifiableList(var5.holograms);
   }

   private void enqueue(Runnable var1) {
      if (this.isRunning()) {
         this.taskQueue.add(var1);
      }
   }

   public synchronized boolean start(Thread var1) {
      if (this.isRunning()) {
         return false;
      }

      this.isRunning = true;
      this.workerThread = var1;
      return true;
   }

   public synchronized boolean stop() {
      if (!this.isRunning()) {
         return false;
      }

      this.isRunning = false;
      this.workerThread = null;

      for (Entry var2 : this.worlds.entrySet()) {
         for (Entry var4 : ((PacketHologramsContainer.WorldEntry)var2.getValue()).chunks.entrySet()) {
            PacketHologramsContainer.ChunkEntry var5 = (PacketHologramsContainer.ChunkEntry)var4.getValue();

            for (PacketHologramSkin var7 : var5.holograms) {
               for (Player var9 : var5.seeingPlayers) {
                  var7.despawnFor(var9);
               }
            }
         }
      }

      this.worlds.clear();
      return true;
   }

   public void tick() {
      if (this.isRunning()) {
         for (Entry var2 : this.worlds.entrySet()) {
            World var3 = (World)var2.getKey();
            Iterator var4 = ((PacketHologramsContainer.WorldEntry)var2.getValue()).chunks.entrySet().iterator();

            while (var4.hasNext()) {
               Entry var5 = (Entry)var4.next();
               PacketHologramsContainer.ChunkEntry var6 = (PacketHologramsContainer.ChunkEntry)var5.getValue();
               if (var6.isEmpty()) {
                  var4.remove();
               } else {
                  long var7 = (Long)var5.getKey();
                  int var9 = CryptoUtil.unpackLowInt(var7);
                  int var10 = CryptoUtil.unpackHighInt(var7);
                  Consumer<Collection<Player>> var11 = var2x -> {
                     Iterator<Player> var3x = var2x.iterator();

                     while (var3x.hasNext()) {
                        Location var4x = var3x.next().getLocation();
                        int var5x = (var4x.getBlockX() >> 4) - var9;
                        int var6x = (var4x.getBlockZ() >> 4) - var10;
                        if (Math.sqrt(MathUtil.square(var5x) + MathUtil.square(var6x)) >= 5.0) {
                           var3x.remove();
                        }
                     }
                  };
                  Iterator var12 = var6.holograms.iterator();
                  Collection<Player> var13 = Version.getHandler().getPlayersTrackingChunk(var3, var9, var10);
                  Collection<Player> var14 = null;
                  ArrayList<Player> var15 = null;
                  if (var13 != null && !var13.isEmpty()) {
                     if (var6.seeingPlayers.isEmpty()) {
                        var11.accept(var13);
                        var14 = var13;
                        var6.seeingPlayers.addAll(var13);
                     } else {
                        var11.accept(var13);
                        var14 = new ArrayList(var13);
                        var15 = new ArrayList<>(var6.seeingPlayers);
                        var14.removeAll(var6.seeingPlayers);
                        var15.removeAll(var13);
                        var6.seeingPlayers.clear();
                        var6.seeingPlayers.addAll(var13);
                     }
                  } else if (!var6.seeingPlayers.isEmpty()) {
                     var15 = new ArrayList<>(var6.seeingPlayers);
                     var6.seeingPlayers.clear();
                  }

                  while (var12.hasNext()) {
                     PacketHologramSkin var16 = (PacketHologramSkin)var12.next();
                     PacketHologram var17 = var16.getHologramImpl();
                     if (var16.getWorld() != var3) {
                        var12.remove();
                     } else {
                        if (var13 != null) {
                           if (this.hasVisibilityRules(var17)) {
                              for (Player var19 : var13) {
                                 if (var19.isOnline()) {
                                    this.getPlayerStates(var19).compute(var16, (var4x, var5x) -> {
                                       PacketHologramsContainer.VisibilityState var6x = this.computePlayerVisibility(var19, var17, var5x);
                                       boolean var7x = var5x == PacketHologramsContainer.VisibilityState.SPAWNED;
                                       boolean var8 = var6x == PacketHologramsContainer.VisibilityState.SPAWNED;
                                       if (var7x != var8) {
                                          if (var8) {
                                             var16.spawnFor(var19);
                                          } else {
                                             var16.despawnFor(var19);
                                          }
                                       }

                                       return var6x;
                                    });
                                 }
                              }

                              var17.setVisibilityDirty(false);
                           } else if (var14 != null) {
                              for (Player var27 : var14) {
                                 this.spawnForPlayer(var27, var16);
                              }
                           }
                        }

                        if (var15 != null) {
                           for (Player var28 : var15) {
                              this.despawnForPlayer(var28, var16);
                           }
                        }

                        Location var26 = var16.getLocation();
                        long var29 = CryptoUtil.packInts(var26.getBlockX() >> 4, var26.getBlockZ() >> 4);
                        if (var29 != var7) {
                           PacketHologramsContainer.ChunkEntry var21 = ((PacketHologramsContainer.WorldEntry)var2.getValue())
                              .chunks
                              .computeIfAbsent(var29, var1 -> new PacketHologramsContainer.ChunkEntry());
                           var12.remove();
                           var21.holograms.add(var16);
                           var17.setChunkEntry(var21);
                        }
                     }
                  }
               }
            }
         }

         Runnable var23;
         while ((var23 = this.taskQueue.poll()) != null) {
            try {
               var23.run();
            } catch (Exception var22) {
               var22.printStackTrace();
            }
         }
      }
   }

   @Nullable
   private PacketHologramsContainer.VisibilityState computePlayerVisibility(Player var1, PacketHologram var2, @Nullable PacketHologramsContainer.VisibilityState var3) {
      if (var2.getMinVisibilityRadius() >= 1) {
         long var4 = var2.getMinVisibilityRadius();
         if (var2.getLocation().distanceSquared(var1.getLocation()) < var4 * var4) {
            return null;
         }
      }

      if (var2.getPerPlayerVisibility() != null) {
         if (!var2.isVisibilityDirty() && var3 != null) {
            if (var3 == PacketHologramsContainer.VisibilityState.HIDDEN_PER_PLAYER) {
               return PacketHologramsContainer.VisibilityState.HIDDEN_PER_PLAYER;
            }
         } else if (!var2.getPerPlayerVisibility().test(var1)) {
            return PacketHologramsContainer.VisibilityState.HIDDEN_PER_PLAYER;
         }
      }

      return PacketHologramsContainer.VisibilityState.SPAWNED;
   }

   private boolean hasVisibilityRules(PacketHologram var1) {
      return var1.getMinVisibilityRadius() >= 1 || var1.getPerPlayerVisibility() != null;
   }

   private Map<PacketHologramSkin<?>, PacketHologramsContainer.VisibilityState> getPlayerStates(Player var1) {
      return (Map<PacketHologramSkin<?>, PacketHologramsContainer.VisibilityState>)Service.weakMetadataStore.computeIfAbsent(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Key.PACKET_HOLOGRAMS_STATE, HashMap<PacketHologramSkin<?>, PacketHologramsContainer.VisibilityState>::new);
   }

   private void clearPlayerStates(Player var1) {
      Service.weakMetadataStore.remove(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Key.PACKET_HOLOGRAMS_STATE);
   }

   private void spawnForPlayer(Player var1, PacketHologramSkin<?> var2) {
      if (var1.isOnline()) {
         this.getPlayerStates(var1).computeIfAbsent(var2, var2x -> {
            var2.spawnFor(var1);
            return PacketHologramsContainer.VisibilityState.SPAWNED;
         });
      }
   }

   private void despawnForPlayer(Player var1, PacketHologramSkin<?> var2) {
      if (var1.isOnline()) {
         if (this.getPlayerStates(var1).remove(var2) == PacketHologramsContainer.VisibilityState.SPAWNED) {
            var2.despawnFor(var1);
         }
      }
   }

   @Generated
   public boolean isRunning() {
      return this.isRunning;
   }

   public class ChunkEntry {
      public final List<PacketHologramSkin<?>> holograms = new ArrayList<>(4);
      public final List<Player> seeingPlayers = new CopyOnWriteArrayList<>();

      public void despawnAll() {
         for (Player var2 : this.seeingPlayers) {
            for (PacketHologramSkin var4 : this.holograms) {
               PacketHologramsContainer.this.despawnForPlayer(var2, var4);
            }
         }

         this.seeingPlayers.clear();
      }

      public boolean isEmpty() {
         return this.holograms.isEmpty();
      }
   }

   public enum VisibilityState {
      SPAWNED,
      HIDDEN_PER_PLAYER;
   }

   public static final class WorldEntry {
      public final Map<Long, PacketHologramsContainer.ChunkEntry> chunks = new ConcurrentHashMap<>(4);

      private WorldEntry() {
      }

      private long chunkKey(int var1, int var2) {
         return CryptoUtil.packInts(var1, var2);
      }

      @Nullable
      public PacketHologramsContainer.ChunkEntry getChunk(int var1, int var2) {
         return this.chunks.get(this.chunkKey(var1, var2));
      }

      public void despawnAll() {
         for (PacketHologramsContainer.ChunkEntry var2 : this.chunks.values()) {
            var2.despawnAll();
         }
      }
   }
}
