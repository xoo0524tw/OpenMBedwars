package de.marcely.bedwars.core.threading;

public enum RefreshTask {
   ALL_PLACEHOLDERS,
   FREQUENT_PLACEHOLDERS;

   public static final RefreshTask MOST_FREQUENT = FREQUENT_PLACEHOLDERS;

   public boolean isMoreFrequentThan(RefreshTask var1) {
      return this.ordinal() < var1.ordinal();
   }
}
