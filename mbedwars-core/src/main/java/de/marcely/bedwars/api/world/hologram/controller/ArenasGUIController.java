package de.marcely.bedwars.api.world.hologram.controller;

import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.world.hologram.HologramController;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.LazyReference;

public interface ArenasGUIController extends HologramController {
   String getLayoutId();

   void setLayoutId(String var1);

   String getName();

   void setName(String var1);

   @Nullable
   LazyReference<ArenaConditionGroup> getArenasCondition();

   void setArenasCondition(@Nullable ArenaConditionGroup var1);
}
