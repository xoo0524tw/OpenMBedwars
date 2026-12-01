package de.marcely.bedwars.compat.wrapper;

import org.bukkit.World;
import org.bukkit.command.CommandSender;

public interface WWorld {
   boolean isImmediateRespawn(World var1);

   boolean isLocatorBarEnabled(World var1);

   void setMobGriefing(World var1, boolean var2);

   void setTntExplodes(World var1, boolean var2);

   void sendMessage(CommandSender var1, String var2);
}
