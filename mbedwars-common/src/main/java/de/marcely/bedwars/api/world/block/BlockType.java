package de.marcely.bedwars.api.world.block;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public enum BlockType {
   RANKING_SIGN("ranking_sign"),
   RANKING_SKULL("ranking_skull"),
   JOIN_ARENA_SIGN("join_arena_sign"),
   CUSTOM("custom");

   private final String id;

   BlockType(String var3) {
      this.id = var3;
   }

   public String getId() {
      return this.id;
   }

   @Nullable
   public static BlockType fromId(String var0) {
      for (BlockType var4 : values()) {
         if (var4.id.equalsIgnoreCase(var0)) {
            return var4;
         }
      }

      return null;
   }
}
