package de.marcely.bedwars.api.player;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;

public interface PlayerAchievement {
   String getId();

   Plugin getPlugin();

   String getName(@Nullable CommandSender var1);

   default String getName() {
      return this.getName(null);
   }

   String getDescription(@Nullable CommandSender var1);

   default String getDescription() {
      return this.getDescription(null);
   }

   boolean isEnabled();

   void setEnabled(boolean var1);
}
