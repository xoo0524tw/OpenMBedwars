package de.marcely.bedwars.hook.aspect;

import java.util.List;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.CompatibilityAspect;
import de.marcely.bedwars.hook.misc.EssentialsX;

public final class EssentialsXAspect implements CompatibilityAspect {
   public void checkCompatibility(List<String> var1) {
      EssentialsX var2 = (EssentialsX)Service.hookManager.getHook(EssentialsX.class);
      if (var2 != null) {
         if (var2.getTeleportInvulnerability() > 0) {
            var1.add("Detected interference with Essentials:\nOpen the config.yml file of EssentialsX and change \"teleport-invulnerability\" to 0 to fix it.");
         }
      }
   }
}
