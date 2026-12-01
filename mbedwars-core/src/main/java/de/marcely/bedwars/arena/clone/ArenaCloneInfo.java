package de.marcely.bedwars.arena.clone;

import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import lombok.Generated;
import de.marcely.bedwars.arena.regen.world.ChunkSet;
import de.marcely.bedwars.arena.Arena;

public abstract class ArenaCloneInfo {
   public abstract boolean isRoot();

   public abstract boolean isClone();

   @Nullable
   public abstract Arena getParentArena();

   public abstract Collection<Arena> getClones();

   public abstract HologramEntity[] getHolograms();

   public abstract void setHolograms(HologramEntity[] var1);

   @Nullable
   public abstract ChunkSet getChunks();

   public abstract void setChunks(ChunkSet var1);

   public static ArenaCloneInfo emptyRoot() {
      return ArenaCloneInfo.EmptyRootCloneInfo.INSTANCE;
   }

   public static void attachClone(Arena var0, Arena var1) {
      if (var0.getCloneInfo().isClone()) {
         throw new IllegalStateException("Arena " + var0.getName() + " is a clone, it can't have children");
      }

      if (var1.getCloneInfo() != ArenaCloneInfo.EmptyRootCloneInfo.INSTANCE) {
         throw new IllegalStateException("Arena " + var1.getName() + " is already a parent of cloned arenas");
      }

      ArenaCloneInfo.ParentCloneInfo var2;
      if (var0.getCloneInfo() == ArenaCloneInfo.EmptyRootCloneInfo.INSTANCE) {
         var0.setCloneInfo(var2 = new ArenaCloneInfo.ParentCloneInfo());
      } else {
         var2 = (ArenaCloneInfo.ParentCloneInfo)var0.getCloneInfo();
      }

      var2.clones.add(var1);
      var1.setCloneInfo(new ArenaCloneInfo.ChildCloneInfo(var0));
   }

   public static void detachClone(Arena var0) {
      if (!var0.getCloneInfo().isClone()) {
         throw new IllegalStateException("Arena " + var0.getName() + " is not a clone, it can't be removed from a parent");
      }

      Arena var1 = var0.getCloneInfo().getParentArena();
      ArenaCloneInfo.ParentCloneInfo var2 = (ArenaCloneInfo.ParentCloneInfo)var1.getCloneInfo();
      var2.clones.remove(var0);
      if (var2.clones.isEmpty()) {
         var1.setCloneInfo(ArenaCloneInfo.EmptyRootCloneInfo.INSTANCE);
      }
   }

   public abstract static class RootCloneInfo extends ArenaCloneInfo {
      private RootCloneInfo() {
      }

      @Override
      public boolean isRoot() {
         return true;
      }

      @Override
      public boolean isClone() {
         return false;
      }

      @Override
      public Arena getParentArena() {
         return null;
      }

      @Override
      public HologramEntity[] getHolograms() {
         throw new IllegalStateException("Not a child");
      }

      @Override
      public void setHolograms(HologramEntity[] var1) {
         throw new IllegalStateException("Not a child");
      }

      @Override
      public ChunkSet getChunks() {
         throw new IllegalStateException("Not a child");
      }

      @Override
      public void setChunks(ChunkSet var1) {
         throw new IllegalStateException("Not a child");
      }
   }

   public static final class ChildCloneInfo extends ArenaCloneInfo {
      private final Arena parentArena;
      private HologramEntity[] holograms = new HologramEntity[0];
      private ChunkSet chunks = null;

      public ChildCloneInfo(Arena var1) {
         this.parentArena = var1;
      }

      @Override
      public boolean isRoot() {
         return false;
      }

      @Override
      public boolean isClone() {
         return true;
      }

      @Override
      public Collection<Arena> getClones() {
         return Collections.emptyList();
      }

      @Generated
      @Override
      public Arena getParentArena() {
         return this.parentArena;
      }

      @Generated
      @Override
      public HologramEntity[] getHolograms() {
         return this.holograms;
      }

      @Generated
      @Override
      public void setHolograms(HologramEntity[] var1) {
         this.holograms = var1;
      }

      @Generated
      @Override
      public ChunkSet getChunks() {
         return this.chunks;
      }

      @Generated
      @Override
      public void setChunks(ChunkSet var1) {
         this.chunks = var1;
      }
   }

   public static final class ParentCloneInfo extends ArenaCloneInfo.RootCloneInfo {
      private final Collection<Arena> clones = new ArrayList<>();

      public ParentCloneInfo() {
      }

      @Generated
      @Override
      public Collection<Arena> getClones() {
         return this.clones;
      }
   }

   public static final class EmptyRootCloneInfo extends ArenaCloneInfo.RootCloneInfo {
      public static final ArenaCloneInfo INSTANCE = new ArenaCloneInfo.EmptyRootCloneInfo();

      private EmptyRootCloneInfo() {
      }

      @Override
      public Collection<Arena> getClones() {
         return Collections.emptyList();
      }
   }
}
