package de.marcely.bedwars.hook.aspect;

import java.util.List;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.CompatibilityAspect;
import de.marcely.bedwars.hook.misc.ItemJoin;

public final class ItemJoinAspect implements CompatibilityAspect {
   public void checkCompatibility(List<String> var1) {
      ItemJoin var2 = (ItemJoin)Service.hookManager.getHook(ItemJoin.class);
      if (var2 != null) {
         this.checkPreventSetting(var1, var2, "Chat", "players won't be able to chat");
         this.checkPreventSetting(var1, var2, "Pickups", "players won't be able to pick up items");
         this.checkPreventSetting(var1, var2, "itemMovement", "players won't be able to move items in their inventory");
         this.checkPreventSetting(var1, var2, "Self-Drops", "players won't be able to drop items");
         this.checkPreventSetting(var1, var2, "Death-Drops", "players won't drop items on death");
      }
   }

   private void checkPreventSetting(List<String> var1, ItemJoin var2, String var3, String var4) {
      if (var2.isPreventEnabled(var3)) {
         var1.add(
            "Detected interference with ItemJoin:\nOpen the config.yml file of ItemJoin and look for \"Prevent."
               + var3
               + "\" setting to fix it."
               + '\n'
               + "Set it to false or only enable it for worlds without arenas. Otherwise, "
               + var4
               + "."
         );
      }
   }
}
