package de.marcely.bedwars.arena.regen.block;

import org.bukkit.World;

@FunctionalInterface
public interface ChunkSectionPredicate {
   boolean test(World var1, int var2, int var3, int var4);

   static ChunkSectionPredicate alwaysTrue() {
      return (var0, var1, var2, var3) -> true;
   }
}
