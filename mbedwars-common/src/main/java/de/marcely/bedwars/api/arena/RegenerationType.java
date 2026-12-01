package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public enum RegenerationType {
   WORLD,
   REGION,
   VOTING;

   public String getId() {
      return this.name().toLowerCase();
   }

   public boolean isNormal() {
      switch (this) {
         case WORLD:
         case REGION:
            return true;
         default:
            return false;
      }
   }

   @Nullable
   public static RegenerationType fromId(String var0) {
      switch (var0.toLowerCase()) {
         case "world":
            return WORLD;
         case "region":
            return REGION;
         case "voting":
         case "map_vote":
         case "map_voting":
         case "mapvote":
            return VOTING;
         default:
            return null;
      }
   }
}
