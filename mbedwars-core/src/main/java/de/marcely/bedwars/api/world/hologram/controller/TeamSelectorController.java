package de.marcely.bedwars.api.world.hologram.controller;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.world.hologram.HologramController;

public interface TeamSelectorController extends HologramController {
   Team getTeam();

   void setTeam(Team var1);
}
