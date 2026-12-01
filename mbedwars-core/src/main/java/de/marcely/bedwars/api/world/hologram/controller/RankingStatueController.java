package de.marcely.bedwars.api.world.hologram.controller;

import de.marcely.bedwars.api.world.hologram.HologramController;

public interface RankingStatueController extends HologramController {
   int getPlace();

   void setPlace(int var1);
}
