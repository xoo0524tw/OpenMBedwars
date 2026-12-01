package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Helper;
import org.bukkit.WeatherType;
import org.bukkit.inventory.ItemStack;

public enum ArenaWeatherType {
   UNTOUCHED,
   CLEAR,
   RAINING;

   @Nullable
   public WeatherType asBukkit() {
      switch (this) {
         case UNTOUCHED:
            return null;
         case CLEAR:
            return WeatherType.CLEAR;
         case RAINING:
            return WeatherType.DOWNFALL;
         default:
            throw new UnsupportedOperationException();
      }
   }

   public ItemStack getIcon() {
      switch (this) {
         case UNTOUCHED:
            return Helper.get().parseItemStack("PAINTING");
         case CLEAR:
            return Helper.get()
               .parseItemStack(
                  "PLAYER_HEAD:eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2Q2ZDEzM2UxZGZmMTQyMGY1ZWM4MGNkMWYzZTdiYTIyMmZjOGMzM2ZhMDQ0OTMxZjY1ZTNiYzY5NzNhNDgifX19"
               );
         case RAINING:
            return Helper.get()
               .parseItemStack(
                  "PLAYER_HEAD:eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGYwZDk2MzM2ZmZjYzdmMTJhOGE4ZjVlM2JkMjU4ZWMyZDgwMzdiYTI0YTQzNTkxN2MzZDUzMWIyMTZkZTZkNyJ9fX0="
               );
         default:
            throw new UnsupportedOperationException();
      }
   }
}
