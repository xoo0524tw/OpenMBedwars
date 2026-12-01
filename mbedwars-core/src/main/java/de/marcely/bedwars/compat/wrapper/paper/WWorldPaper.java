package de.marcely.bedwars.compat.wrapper.paper;

import org.bukkit.GameRules;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.message.MiniComponentsUtil;
import de.marcely.bedwars.compat.wrapper.WWorld;

public final class WWorldPaper implements WWorld {
   public boolean isImmediateRespawn(World var1) {
      return Boolean.TRUE.equals(var1.getGameRuleValue(GameRules.IMMEDIATE_RESPAWN));
   }

   public boolean isLocatorBarEnabled(World var1) {
      return Boolean.TRUE.equals(var1.getGameRuleValue(GameRules.LOCATOR_BAR));
   }

   public void setMobGriefing(World var1, boolean var2) {
      var1.setGameRule(GameRules.MOB_GRIEFING, var2);
   }

   public void setTntExplodes(World var1, boolean var2) {
      var1.setGameRule(GameRules.TNT_EXPLODES, var2);
   }

   public void sendMessage(CommandSender var1, String var2) {
      var1.sendMessage(MiniComponentsUtil.deserialize(var2));
   }

   public static WWorld create() {
      return new WWorldPaper();
   }
}
