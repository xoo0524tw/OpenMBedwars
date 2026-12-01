package de.marcely.bedwars.hook.aspect;

import java.util.List;
import xyz.refinedev.spigot.config.impl.CarbonConfig;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.hook.CompatibilityAspect;

public class CarbonSpigotAspect implements CompatibilityAspect {
   public void checkCompatibility(List<String> var1) {
      if (ReflectionUtil.classExists("xyz.refinedev.spigot.config.impl.CarbonConfig")) {
         if (!CarbonConfig.IMP.SETTINGS.GAMEPLAY.FOOT_STEP_PARTICLES) {
            var1.add(
               "Detected interference with CarbonSpigot:\nSet \"FOOT-STEP-PARTICLES\" to true in carbon/settings.yml, otherwise enemies with invis potion won't have any particles."
            );
         }
      }
   }
}
