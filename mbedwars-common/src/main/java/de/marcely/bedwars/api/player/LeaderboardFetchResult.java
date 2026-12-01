package de.marcely.bedwars.api.player;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;

public final class LeaderboardFetchResult {
   private final PlayerStatSet statSet;
   private final int min;
   private final int max;
   private final PlayerStats[] stats;
   private final PlayerProperties[] properties;

   public LeaderboardFetchResult(PlayerStatSet var1, int var2, int var3, PlayerStats[] var4, PlayerProperties[] var5) {
      Validate.isTrue(var2 <= var3, "min is greater than max");
      Validate.isTrue(var3 - var2 + 1 == var4.length, "stats has an invalid length");
      Validate.isTrue(var3 - var2 + 1 == var5.length, "properties has an invalid length");
      Validate.notNull(var1, "statSet");
      this.statSet = var1;
      this.min = var2;
      this.max = var3;
      this.stats = var4;
      this.properties = var5;
   }

   public PlayerStatSet getStatSet() {
      return this.statSet;
   }

   public int getMinRank() {
      return this.min;
   }

   public int getMaxRank() {
      return this.max;
   }

   @Nullable
   public PlayerStats getStatsAtRank(int var1) {
      int var2 = this.getIndex(var1);
      if (var2 == -1) {
         throw new IllegalArgumentException("rank is out of bounds (must be between " + this.min + " and " + this.max + ")");
      } else {
         return this.stats[var2];
      }
   }

   @Nullable
   public PlayerProperties getPropertiesAtRank(int var1) {
      int var2 = this.getIndex(var1);
      if (var2 == -1) {
         throw new IllegalArgumentException("rank is out of bounds (must be between " + this.min + " and " + this.max + ")");
      } else {
         return this.properties[var2];
      }
   }

   private int getIndex(int var1) {
      return var1 >= this.min && var1 <= this.max ? var1 - this.min : -1;
   }
}
